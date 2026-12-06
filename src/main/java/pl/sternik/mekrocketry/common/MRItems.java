package pl.sternik.mekrocketry.common;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import pl.sternik.mekrocketry.MekRocketry;

public class MRItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MekRocketry.MODID);

    /** pyly / brudne pyly / grudki / odlamki desh, ostrum i calorite do przerobu rud Ad Astra w maszynach Mekanism (x2/x3/x4) */
    public static final List<RegistryObject<Item>> ORE_PROCESSING = new ArrayList<>();

    static {
        for (String metal : new String[]{"desh", "ostrum", "calorite"}) {
            for (String kind : new String[]{"dust", "dirty_dust", "clump", "shard"}) {
                ORE_PROCESSING.add(ITEMS.register(metal + "_" + kind, () -> new Item(new Item.Properties())));
            }
        }
    }
}
