package pl.sternik.mekrocketry.common.oil;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import pl.sternik.mekrocketry.common.MRBlocks;

/** Klikniecie kontrolera rafinerii Configuratorem z Mekanism sklada strukture (jak mlotek w Immersive Engineering). */
public class RefineryEvents {

    private static final ResourceLocation CONFIGURATOR = new ResourceLocation("mekanism", "configurator");

    @SubscribeEvent
    public void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (!CONFIGURATOR.equals(ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem()))) {
            return;
        }
        var state = event.getLevel().getBlockState(event.getPos());
        boolean refinery = state.is(MRBlocks.REFINERY_CONTROLLER.getBlock());
        if (!refinery && !state.is(MRBlocks.SEPARATION_CONTROLLER.getBlock())) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof ServerPlayer player) {
            if (refinery) {
                RefineryStructure.tryForm(level, event.getPos(), player);
            } else {
                TowerStructure.tryForm(level, event.getPos(), player);
            }
        }
    }
}
