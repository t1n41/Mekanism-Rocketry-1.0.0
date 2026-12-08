package pl.sternik.mekrocketry.common.launchpad;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import pl.sternik.mekrocketry.MekRocketry;

public final class LaunchPadRegistry {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MekRocketry.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MekRocketry.MODID);
    public static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MekRocketry.MODID);

    public static final RegistryObject<MekLaunchPadBlock> PAD = BLOCKS.register("launch_pad", () -> new MekLaunchPadBlock(
          BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5F, 6F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistryObject<Item> PAD_ITEM = ITEMS.register("launch_pad", () -> new BlockItem(PAD.get(), new Item.Properties()));
    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<BlockEntityType<LaunchPadBlockEntity>> PAD_TILE = TILES.register("launch_pad",
          () -> BlockEntityType.Builder.of(LaunchPadBlockEntity::new, PAD.get()).build(null));

    private LaunchPadRegistry() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
    }
}
