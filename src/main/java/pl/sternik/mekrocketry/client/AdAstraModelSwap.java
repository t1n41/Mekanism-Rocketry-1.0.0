package pl.sternik.mekrocketry.client;

import java.util.Map;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import pl.sternik.mekrocketry.MekRocketry;

/**
 * Swaps in Mekanism-style models for the Ad Astra Compressor and the steel plate icon.
 * Done in code so it does not depend on resource pack order.
 */
@Mod.EventBusSubscriber(modid = MekRocketry.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class AdAstraModelSwap {

    private static final String[] DIRS = {"north", "east", "south", "west"};

    private static ResourceLocation compressor(String dir, boolean on) {
        return new ResourceLocation(MekRocketry.MODID, "block/compressor/" + dir + (on ? "_on" : ""));
    }

    private static final ResourceLocation PLATE = new ResourceLocation(MekRocketry.MODID, "item/steel_plate_mek");

    @SubscribeEvent
    public static void register(ModelEvent.RegisterAdditional event) {
        for (String d : DIRS) {
            event.register(compressor(d, false));
            event.register(compressor(d, true));
        }
        event.register(PLATE);
    }

    @SubscribeEvent
    public static void modify(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("ad_astra", "compressor"));
        if (block != null && block != net.minecraft.world.level.block.Blocks.AIR) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                String dir = "north";
                boolean lit = false;
                for (Property<?> p : state.getProperties()) {
                    Object v = state.getValue(p);
                    if (p.getName().equals("facing") && v instanceof Direction d && d.getAxis().isHorizontal()) {
                        dir = d.getSerializedName();
                    } else if (p.getName().equals("lit") && v instanceof Boolean b) {
                        lit = b;
                    }
                }
                BakedModel m = models.get(compressor(dir, lit));
                if (m != null) {
                    models.put(BlockModelShaper.stateToModelLocation(state), m);
                }
            }
            BakedModel item = models.get(compressor("north", true));
            if (item != null) {
                models.put(new ModelResourceLocation("ad_astra", "compressor", "inventory"), item);
            }
        }
        BakedModel plate = models.get(PLATE);
        if (plate != null) {
            models.put(new ModelResourceLocation("ad_astra", "steel_plate", "inventory"), plate);
        }
    }
}
