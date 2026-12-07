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
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
        }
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
            if (!battery && !under) {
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
