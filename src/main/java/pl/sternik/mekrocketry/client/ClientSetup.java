package pl.sternik.mekrocketry.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import pl.sternik.mekrocketry.MekRocketry;
import pl.sternik.mekrocketry.common.MRContainers;
import pl.sternik.mekrocketry.common.MRTiles;

@Mod.EventBusSubscriber(modid = MekRocketry.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(MRContainers.OIL_REFINERY.get(), GuiOilRefinery::new);
            MenuScreens.register(MRContainers.OIL_RIG.get(), GuiOilRig::new);
            MenuScreens.register(MRContainers.SEPARATION_TOWER.get(), GuiSeparationTower::new);
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MRTiles.OIL_RIG.get(), RenderOilRig::new);
        event.registerBlockEntityRenderer(MRTiles.OIL_REFINERY.get(), RenderOilRefinery::new);
        event.registerBlockEntityRenderer(MRTiles.SEPARATION_TOWER.get(), RenderSeparationTower::new);
    }

    @SubscribeEvent
    public static void registerModels(net.minecraftforge.client.event.ModelEvent.RegisterAdditional event) {
        event.register(RenderOilRig.UPPER1);
        event.register(RenderOilRig.UPPER2);
        event.register(RenderOilRig.HOOK);
        event.register(RenderOilRig.CABLE);
        for (RefineryParts.Part p : TowerParts.PARTS) {
            event.register(RenderOilRefinery.model(p, false));
            if (p.hasActive()) {
                event.register(RenderOilRefinery.model(p, true));
            }
        }
        for (RefineryParts.Part p : RefineryParts.PARTS) {
            event.register(RenderOilRefinery.model(p, false));
            if (p.hasActive()) {
                event.register(RenderOilRefinery.model(p, true));
            }
        }
    }
}
