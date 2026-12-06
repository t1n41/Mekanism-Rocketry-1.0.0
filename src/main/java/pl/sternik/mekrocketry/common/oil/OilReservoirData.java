package pl.sternik.mekrocketry.common.oil;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.Tags;

/**
 * Zloza ropy pod chunkami (tylko Overworld). Kazdy chunk ma deterministycznie wylosowane zloze
 * (z seeda swiata), wyczerpane ilosci sa zapisywane w swiecie.
 */
public class OilReservoirData extends SavedData {

    private static final String NAME = "spore_oil_reservoirs";
    private final Long2LongOpenHashMap remaining = new Long2LongOpenHashMap();

    public static OilReservoirData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(OilReservoirData::load, OilReservoirData::new, NAME);
    }

    private static OilReservoirData load(CompoundTag tag) {
        OilReservoirData d = new OilReservoirData();
        ListTag list = tag.getList("r", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag e = list.getCompound(i);
            d.remaining.put(e.getLong("c"), e.getLong("a"));
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        remaining.long2LongEntrySet().forEach(e -> {
            CompoundTag t = new CompoundTag();
            t.putLong("c", e.getLongKey());
            t.putLong("a", e.getLongValue());
            list.add(t);
        });
        tag.put("r", list);
        return tag;
    }

    /** poczatkowa wielkosc zloza w mB (0 = brak ropy) */
    public static long capacity(ServerLevel level, BlockPos pos) {
        if (level.dimension() != Level.OVERWORLD) {
            return 0;
        }
        ChunkPos cp = new ChunkPos(pos);
        RandomSource rand = RandomSource.create(level.getSeed() ^ (cp.x * 341873128712L + cp.z * 132897987541L) ^ 0x5F0E1L);
        var biome = level.getBiome(pos);
        double chance = 0.2;
        double mult = 1.0;
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)) {
            chance = 0.55;
            mult = 1.5;
        } else if (biome.is(Tags.Biomes.IS_DESERT) || biome.is(BiomeTags.IS_BADLANDS) || biome.is(Tags.Biomes.IS_SWAMP)) {
            chance = 0.45;
        }
        if (rand.nextDouble() >= chance) {
            return 0;
        }
        long buckets = 40 + rand.nextInt(361); // 40..400 wiader
        return (long) (buckets * mult) * 1000L;
    }

    public long getRemaining(ServerLevel level, BlockPos pos) {
        long key = new ChunkPos(pos).toLong();
        if (remaining.containsKey(key)) {
            return remaining.get(key);
        }
        return capacity(level, pos);
    }

    public void setRemaining(BlockPos pos, long amount) {
        remaining.put(new ChunkPos(pos).toLong(), amount);
        setDirty();
    }
}
