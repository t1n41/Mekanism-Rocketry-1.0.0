package pl.sternik.mekrocketry;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import pl.sternik.mekrocketry.common.MRBlocks;
import pl.sternik.mekrocketry.common.MRContainers;
import pl.sternik.mekrocketry.common.MRTiles;

@Mod(MekRocketry.MODID)
public class MekRocketry {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    public static final String MODID = "mekanism_rocketry";

    public MekRocketry() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        pl.sternik.mekrocketry.common.MRGases.GASES.register(modBus);
        pl.sternik.mekrocketry.common.tank.ExtraTanks.init();
        MRBlocks.BLOCKS.register(modBus);
        pl.sternik.mekrocketry.common.launchpad.LaunchPadRegistry.register(modBus);
        MRTiles.TILES.register(modBus);
        MRContainers.CONTAINERS.register(modBus);
        pl.sternik.mekrocketry.common.MRItems.ITEMS.register(modBus);
        TABS.register(modBus);
        MinecraftForge.EVENT_BUS.register(new pl.sternik.mekrocketry.common.oil.RefineryEvents());
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, (net.minecraftforge.event.server.ServerAboutToStartEvent e) -> {
            if (net.minecraftforge.fml.ModList.get().isLoaded("mekanism_extras")) {
                glacioOnlyNaquadah();
            }
        });
    }

    public static final net.minecraftforge.registries.DeferredRegister<net.minecraft.world.item.CreativeModeTab> TABS =
          net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, MODID);

    public static final net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.CreativeModeTab> TAB = TABS.register("main",
          () -> net.minecraft.world.item.CreativeModeTab.builder()
                .title(net.minecraft.network.chat.Component.translatable("itemGroup.mekanism_rocketry"))
                .icon(() -> new net.minecraft.world.item.ItemStack(MRBlocks.REFINERY_CONTROLLER))
                .displayItems((params, out) -> {
                    out.accept(MRBlocks.OIL_RIG);
                    out.accept(MRBlocks.REFINERY_CONTROLLER);
                    out.accept(MRBlocks.SEPARATION_CONTROLLER);
                    out.accept(MRBlocks.REFINERY_PIPE);
                    out.accept(pl.sternik.mekrocketry.common.launchpad.LaunchPadRegistry.PAD_ITEM.get());
                    pl.sternik.mekrocketry.common.tank.ExtraTanks.BLOCKS.values().forEach(b -> out.accept(b));
                    for (var item : pl.sternik.mekrocketry.common.MRItems.ORE_PROCESSING) {
                        out.accept(item.get());
                    }
                }).build());

    public static net.minecraft.resources.ResourceLocation rl(String path) {
        return new net.minecraft.resources.ResourceLocation(MODID, path);
    }

    /** Naquadah z Mekanism Extras ma byc tylko na Glacio: wylaczamy jej generowanie na Ziemi i w Endzie (config Mekanism Extras, w locie). */
    private static void glacioOnlyNaquadah() {
        try {
            Object world = Class.forName("com.jerry.mekanism_extras.common.config.LoadConfig").getField("worldConfig").get(null);
            var oresF = world.getClass().getDeclaredField("ores");
            oresF.setAccessible(true);
            for (Object ore : ((java.util.Map<?, ?>) oresF.get(world)).values()) {
                var f = ore.getClass().getDeclaredField("shouldGenerate");
                f.setAccessible(true);
                ((mekanism.common.config.value.CachedBooleanValue) f.get(ore)).set(false);
            }
            LOGGER.info("Mekanism Extras naquadah: overworld/end generation disabled, Glacio only");
        } catch (Throwable t) {
            LOGGER.warn("Could not disable Mekanism Extras naquadah generation", t);
        }
    }
}
