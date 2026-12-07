package pl.sternik.mekrocketry.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import pl.sternik.mekrocketry.MekRocketry;

/**
 * Gives the Ad Astra Compressor the layout and look of a Mekanism electric machine
 * (Enrichment Chamber layout: input, energy slot, progress bar, output, vertical power bar).
 */
@Mod.EventBusSubscriber(modid = MekRocketry.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CompressorGuiStyle {

    private static final String SCREEN = "earth.terrarium.adastra.client.screens.machines.CompressorScreen";
    private static final ResourceLocation BG = new ResourceLocation(MekRocketry.MODID, "textures/gui/compressor.png");
    private static final ResourceLocation SLOT = new ResourceLocation("mekanism", "gui/slot/normal.png");
    private static final ResourceLocation POWER = new ResourceLocation("mekanism", "gui/bar/vertical_power.png");
    private static final ResourceLocation PROGRESS = new ResourceLocation(MekRocketry.MODID, "textures/gui/compressor_progress.png");
    private static final int W = 176, H = 166;
    private static boolean failed;

    private static boolean isCompressor(Screen screen) {
        return !failed && SCREEN.equals(screen.getClass().getName());
    }

    private static Field field(Class<?> c, String name) throws NoSuchFieldException {
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object call(Object o, String name) throws ReflectiveOperationException {
        Method m = o.getClass().getMethod(name);
        m.setAccessible(true);
        return m.invoke(o);
    }

    private static void set(Class<?> owner, Object o, String srg, int v) {
        ObfuscationReflectionHelper.setPrivateValue((Class) owner, o, v, srg);
    }

    private static void moveSlots(AbstractContainerScreen<?> s) {
        for (Slot slot : s.getMenu().slots) {
            int x, y;
            if (slot.container instanceof Inventory) {
                int i = slot.getContainerSlot();
                if (i < 9) {
                    x = 8 + i * 18;
                    y = 142;
                } else if (i < 36) {
                    x = 8 + (i % 9) * 18;
                    y = 84 + (i / 9 - 1) * 18;
                } else {
                    continue;
                }
            } else {
                String n = slot.getClass().getName();
                if (n.contains("Battery")) {
                    x = 64;
                    y = 53;
                } else if (n.endsWith("CustomSlot")) {
                    x = 116;
                    y = 35;
                } else {
                    x = 64;
                    y = 17;
                }
            }
            set(Slot.class, slot, "f_40220_", x);
            set(Slot.class, slot, "f_40221_", y);
        }
    }

    @SubscribeEvent
    public static void onInitPre(ScreenEvent.Init.Pre event) {
        if (!isCompressor(event.getScreen())) {
            return;
        }
        try {
            set(AbstractContainerScreen.class, event.getScreen(), "f_97726_", W);
            set(AbstractContainerScreen.class, event.getScreen(), "f_97727_", H);
        } catch (RuntimeException e) {
            failed = true;
        }
    }

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!isCompressor(screen)) {
            return;
        }
        try {
            AbstractContainerScreen<?> s = (AbstractContainerScreen<?>) screen;
            field(screen.getClass(), "slotTexture").set(screen, SLOT);
            field(screen.getClass(), "texture").set(screen, BG);
            int titleX = (W - screen.getMinecraft().font.width(screen.getTitle())) / 2;
            set(AbstractContainerScreen.class, s, "f_97728_", titleX);
            set(AbstractContainerScreen.class, s, "f_97729_", 6);
            set(AbstractContainerScreen.class, s, "f_97730_", 8);
            set(AbstractContainerScreen.class, s, "f_97731_", H - 94);
            moveSlots(s);
            addTabs(event, s);
            fixConfigWidgets(s, s.getGuiLeft(), s.getGuiTop());
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
        }
    }

    private static final float[] ORANGE = {1.0F, 0.55F, 0.2F};
    private static final float[] RED = {0.85F, 0.1F, 0.1F};

    private static ResourceLocation mek(String path) {
        return new ResourceLocation("mekanism", "gui/" + path + ".png");
    }

    @SuppressWarnings("unchecked")
    private static void addTabs(ScreenEvent.Init.Post event, AbstractContainerScreen<?> s) throws ReflectiveOperationException {
        Object bar = field(s.getClass(), "optionsBarWidget").get(s);
        java.util.List<?> buttons = java.util.List.of();
        if (bar != null) {
            buttons = new java.util.ArrayList<>((java.util.List<?>) field(bar.getClass(), "children").get(bar));
            event.removeListener((net.minecraft.client.gui.components.events.GuiEventListener) bar);
            ObfuscationReflectionHelper.<java.util.List<Object>, Screen>getPrivateValue(Screen.class, s, "f_169369_").remove(bar);
        }
        Object settings = buttons.size() > 0 ? buttons.get(0) : null;
        Object redstone = buttons.size() > 1 ? buttons.get(1) : null;
        Object entity = field(s.getClass(), "entity").get(s);
        int x = s.getGuiLeft();
        int y = s.getGuiTop();
        Component na = Component.literal("Not available for this machine");
        // left side
        event.addListener(new MekTab(x - 26, y + 6, () -> mek("configuration"), false, null, () -> press(settings),
              () -> Component.literal("Side Configuration")));
        event.addListener(new MekTab(x - 26, y + 34, () -> mek("transporter_config"), false, null, null,
              () -> Component.literal("Transporter Configuration: ").append(na)));
        event.addListener(new MekTab(x - 26, y + 138, () -> mek("tabs/energy_info_fe"), true, null, null, () -> {
            try {
                long[] e = energy(entity);
                return Component.literal(String.format("Energy: %,d / %,d FE", e[0], e[1]));
            } catch (ReflectiveOperationException | RuntimeException ex) {
                return null;
            }
        }));
        // right side
        event.addListener(new MekTab(x + W, y + 6, () -> mek("upgrade"), false, null, null,
              () -> Component.literal("Upgrades: ").append(na)));
        event.addListener(new MekTab(x + W, y + 34, () -> mek("public"), false, ORANGE, null,
              () -> Component.literal("Security: ").append(na)));
        event.addListener(new MekTab(x + W, y + 137, () -> mek(redstoneIcon(entity)), false, RED, () -> press(redstone),
              () -> Component.literal("Redstone Control: " + redstoneName(entity))));
    }

    /** Areas of the side tabs, so JEI does not draw over them. */
    public static java.util.Collection<net.minecraft.client.renderer.Rect2i> extraAreas() {
        Screen screen = net.minecraft.client.Minecraft.getInstance().screen;
        if (screen instanceof AbstractContainerScreen<?> s && isCompressor(s)) {
            return java.util.List.of(new net.minecraft.client.renderer.Rect2i(s.getGuiLeft() - 26, s.getGuiTop(), 26, H),
                  new net.minecraft.client.renderer.Rect2i(s.getGuiLeft() + W, s.getGuiTop(), 26, H));
        }
        return java.util.List.of();
    }

    private static void fixConfigWidgets(Screen s, int left, int top) {
        for (Object r : ObfuscationReflectionHelper.<java.util.List<Object>, Screen>getPrivateValue(Screen.class, s, "f_169369_")) {
            if (!(r instanceof net.minecraft.client.gui.components.AbstractWidget w)) {
                continue;
            }
            String n = r.getClass().getName();
            if (n.endsWith("EnergyBarWidget")) {
                w.visible = false;
                w.active = false;
            } else if (n.endsWith("SlotWidget")) {
                int rx = w.getX() - left;
                if (rx < 70) {
                    w.setPosition(w.getX() + 17, w.getY() - 41);
                } else {
                    w.setPosition(w.getX() + 21, w.getY() - 23);
                }
            }
        }
    }

    private static void press(Object button) {
        if (button instanceof net.minecraft.client.gui.components.AbstractButton b) {
            b.onPress();
        }
    }

    private static String redstoneMode(Object entity) {
        try {
            return String.valueOf(call(entity, "getRedstoneControl"));
        } catch (ReflectiveOperationException | RuntimeException e) {
            return "ALWAYS_ON";
        }
    }

    private static String redstoneIcon(Object entity) {
        return switch (redstoneMode(entity)) {
            case "ON_WHEN_POWERED" -> "redstone_control_high";
            case "ON_WHEN_NOT_POWERED" -> "redstone_control_low";
            default -> "redstone_control_disabled";
        };
    }

    private static String redstoneName(Object entity) {
        return switch (redstoneMode(entity)) {
            case "ON_WHEN_POWERED" -> "High";
            case "ON_WHEN_NOT_POWERED" -> "Low";
            case "NEVER_ON" -> "Never";
            default -> "Ignored";
        };
    }

    @SubscribeEvent
    public static void onBackground(ContainerScreenEvent.Render.Background event) {
        AbstractContainerScreen<?> screen = event.getContainerScreen();
        if (!isCompressor(screen)) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int x = screen.getGuiLeft();
        int y = screen.getGuiTop();
        try {
            moveSlots(screen);
            g.blit(BG, x + 72, y + 59, 72, 59, 15, 16, W, H);
            Object entity = field(screen.getClass(), "entity").get(screen);
            int cook = ((Number) call(entity, "cookTime")).intValue();
            int total = ((Number) call(entity, "cookTimeTotal")).intValue();
            if (total > 0 && cook > 0) {
                int w = Math.min(23, cook * 23 / total);
                g.blit(PROGRESS, x + 87, y + 39, 0, 0, w, 7, 23, 7);
            }
            long[] e = energy(entity);
            if (e[1] > 0 && e[0] > 0) {
                int h = (int) Math.max(1, Math.min(52, e[0] * 52 / e[1]));
                g.blit(POWER, x + 165, y + 16 + 52 - h, 0, 52 - h, 4, h, 4, 52);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
        }
    }

    private static long[] energy(Object entity) throws ReflectiveOperationException {
        Object storage = call(entity, "getEnergyStorage");
        return new long[]{((Number) call(storage, "getStoredEnergy")).longValue(), ((Number) call(storage, "getMaxCapacity")).longValue()};
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        if (!isCompressor(event.getScreen())) {
            return;
        }
        AbstractContainerScreen<?> s = (AbstractContainerScreen<?>) event.getScreen();
        GuiGraphics g = event.getGuiGraphics();
        int x = s.getGuiLeft();
        int y = s.getGuiTop();
        // Ad Astra draws its own energy bar and battery slot after the background: cover them
        g.blit(BG, x + 150, y + 42, 150, 42, 14, 41, W, H);
        Object batterySlot = null;
        try {
            batterySlot = call(s.getMenu(), "getBatterySlot");
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        for (Slot slot : s.getMenu().slots) {
            boolean battery = slot == batterySlot || slot.getClass().getName().contains("Battery");
            boolean under = slot.container instanceof Inventory && slot.x == 152 && slot.y == 84;
            if ((!battery && !under) || !slot.isActive()) {
                continue;
            }
            if (battery) {
                g.blit(BG, x + slot.x - 1, y + slot.y - 1, slot.x - 1, slot.y - 1, 18, 18, W, H);
            } else {
                g.blit(SLOT, x + slot.x - 1, y + slot.y - 1, 0, 0, 18, 18, 18, 18);
            }
            if (slot.hasItem()) {
                g.renderItem(slot.getItem(), x + slot.x, y + slot.y);
                g.renderItemDecorations(s.getMinecraft().font, slot.getItem(), x + slot.x, y + slot.y);
            }
        }
        g.pose().popPose();
        int mx = event.getMouseX() - x;
        int my = event.getMouseY() - y;
        if (mx >= 164 && mx < 170 && my >= 15 && my < 69) {
            try {
                long[] e = energy(field(s.getClass(), "entity").get(s));
                g.renderTooltip(s.getMinecraft().font, Component.literal(String.format("%,d / %,d FE", e[0], e[1])),
                      event.getMouseX(), event.getMouseY());
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
    }
}
