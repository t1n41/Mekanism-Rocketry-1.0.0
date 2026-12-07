package pl.sternik.mekrocketry.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import pl.sternik.mekrocketry.MekRocketry;

/**
 * Mekanism-style look for the Ad Astra Compressor screen: Mekanism slots, centred title,
 * Mekanism progress arrow and green energy bar. The background comes from resources.
 */
@Mod.EventBusSubscriber(modid = MekRocketry.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CompressorGuiStyle {

    private static final String SCREEN = "earth.terrarium.adastra.client.screens.machines.CompressorScreen";
    private static final ResourceLocation SLOT = new ResourceLocation("mekanism", "gui/slot/normal.png");
    private static final ResourceLocation POWER = new ResourceLocation("mekanism", "gui/bar/vertical_power.png");
    private static final ResourceLocation PROGRESS = new ResourceLocation(MekRocketry.MODID, "textures/gui/compressor_progress.png");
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

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!isCompressor(screen)) {
            return;
        }
        try {
            field(screen.getClass(), "slotTexture").set(screen, SLOT);
            AbstractContainerScreen<?> s = (AbstractContainerScreen<?>) screen;
            int width = s.getXSize();
            int titleX = (width - screen.getMinecraft().font.width(screen.getTitle())) / 2;
            ObfuscationReflectionHelper.setPrivateValue(AbstractContainerScreen.class, s, titleX, "f_97728_");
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
            Object entity = field(screen.getClass(), "entity").get(screen);
            int cook = ((Number) call(entity, "cookTime")).intValue();
            int total = ((Number) call(entity, "cookTimeTotal")).intValue();
            if (total > 0 && cook > 0) {
                int w = Math.min(28, cook * 28 / total);
                g.blit(PROGRESS, x + 66, y + 62, 0, 0, w, 8, 28, 8);
            }
            Object storage = call(entity, "getEnergyStorage");
            long stored = ((Number) call(storage, "getStoredEnergy")).longValue();
            long max = ((Number) call(storage, "getMaxCapacity")).longValue();
            // cover the Ad Astra bar, then draw the Mekanism one
            g.fill(x + 150, y + 42, x + 164, y + 88, 0xFF404040);
            if (max > 0 && stored > 0) {
                int h = (int) Math.max(1, Math.min(46, stored * 46 / max));
                g.blit(POWER, x + 150, y + 88 - h, 14, h, 0, 52 - h, 4, h, 4, 52);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
        }
    }
}
