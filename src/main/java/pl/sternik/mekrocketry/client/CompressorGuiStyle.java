package pl.sternik.mekrocketry.client;

import java.lang.reflect.Field;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import pl.sternik.mekrocketry.MekRocketry;

/**
 * Gives the Ad Astra Compressor screen Mekanism-style inventory slots.
 * The background and progress sprite are replaced through resources.
 */
@Mod.EventBusSubscriber(modid = MekRocketry.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CompressorGuiStyle {

    private static final String SCREEN = "earth.terrarium.adastra.client.screens.machines.CompressorScreen";
    private static final ResourceLocation SLOT = new ResourceLocation("mekanism", "gui/slot/normal.png");
    private static Field slotField;
    private static boolean failed;

    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (failed || !SCREEN.equals(screen.getClass().getName())) {
            return;
        }
        try {
            if (slotField == null) {
                Class<?> c = screen.getClass();
                while (c != null && slotField == null) {
                    try {
                        slotField = c.getDeclaredField("slotTexture");
                    } catch (NoSuchFieldException e) {
                        c = c.getSuperclass();
                    }
                }
                if (slotField == null) {
                    failed = true;
                    return;
                }
                slotField.setAccessible(true);
            }
            slotField.set(screen, SLOT);
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
        }
    }
}
