package pl.sternik.mekrocketry.common.planet;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mekanism.common.content.entangloporter.InventoryFrequency;
import mekanism.common.lib.frequency.Frequency;
import mekanism.common.lib.frequency.FrequencyManager;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.tile.TileEntityQuantumEntangloporter;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import pl.sternik.mekrocketry.MekRocketry;

/**
 * Mekanism teleporters and Quantum Entangloporters do not work between planets.
 * Every Ad Astra dimension is its own planet; all other dimensions count as Earth.
 */
@Mod.EventBusSubscriber(modid = MekRocketry.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlanetLock {

    private static final String AD_ASTRA = "ad_astra";
    /** Frequency key -> planet where it was first used (kept while the server runs). */
    private static final Map<Object, String> HOME = new HashMap<>();
    private static Field managersField, frequenciesField, activeField;
    private static boolean failed;

    public static String planet(ResourceKey<Level> dim) {
        return AD_ASTRA.equals(dim.location().getNamespace()) ? dim.location().toString() : "earth";
    }

    @SubscribeEvent
    public static void onTravel(EntityTravelToDimensionEvent event) {
        ResourceKey<Level> from = event.getEntity().level().dimension();
        if (planet(from).equals(planet(event.getDimension())) || !fromMekanismTeleporter()) {
            return;
        }
        event.setCanceled(true);
        if (event.getEntity() instanceof Player player) {
            player.displayClientMessage(Component.literal("Teleporters do not work between planets.").withStyle(ChatFormatting.RED), true);
        }
    }

    private static boolean fromMekanismTeleporter() {
        return StackWalker.getInstance().walk(s -> s.anyMatch(f -> {
            String c = f.getClassName();
            return c.startsWith("mekanism.common.tile.TileEntityTeleporter") || c.startsWith("mekanism.common.network.to_server.PacketPortableTeleporter")
                   || c.startsWith("mekanism.common.item.ItemPortableTeleporter");
        }));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || failed || event.getServer().getTickCount() % 20 != 0) {
            return;
        }
        try {
            checkEntangloporters();
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
            com.mojang.logging.LogUtils.getLogger().warn("Could not check Quantum Entangloporters for cross-planet links", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static void checkEntangloporters() throws ReflectiveOperationException {
        if (managersField == null) {
            managersField = FrequencyManager.class.getDeclaredField("managers");
            managersField.setAccessible(true);
            frequenciesField = FrequencyManager.class.getDeclaredField("frequencies");
            frequenciesField.setAccessible(true);
            activeField = InventoryFrequency.class.getDeclaredField("activeQEs");
            activeField.setAccessible(true);
        }
        for (FrequencyManager<?> manager : new ArrayList<>((Set<FrequencyManager<?>>) managersField.get(null))) {
            if (manager.getType() != FrequencyType.INVENTORY) {
                continue;
            }
            for (Frequency freq : new ArrayList<>(((Map<Object, Frequency>) frequenciesField.get(manager)).values())) {
                if (!(freq instanceof InventoryFrequency inv)) {
                    continue;
                }
                Collection<TileEntityQuantumEntangloporter> qes = new ArrayList<>(((Map<?, TileEntityQuantumEntangloporter>) activeField.get(inv)).values());
                if (qes.size() < 2) {
                    continue;
                }
                Map<String, List<TileEntityQuantumEntangloporter>> byPlanet = new HashMap<>();
                for (TileEntityQuantumEntangloporter qe : qes) {
                    if (qe.getLevel() != null && !qe.isRemoved()) {
                        byPlanet.computeIfAbsent(planet(qe.getLevel().dimension()), k -> new ArrayList<>()).add(qe);
                    }
                }
                if (byPlanet.size() < 2) {
                    continue;
                }
                Object key = List.of(manager.getName(), String.valueOf(freq.getKey()));
                String home = HOME.get(key);
                if (home == null || !byPlanet.containsKey(home)) {
                    home = byPlanet.containsKey("earth") ? "earth" : byPlanet.entrySet().stream().max(Map.Entry.comparingByValue((a, b) -> a.size() - b.size())).get().getKey();
                    HOME.put(key, home);
                }
                for (Map.Entry<String, List<TileEntityQuantumEntangloporter>> e : byPlanet.entrySet()) {
                    if (e.getKey().equals(home)) {
                        continue;
                    }
                    for (TileEntityQuantumEntangloporter qe : e.getValue()) {
                        qe.getFrequencyComponent().unsetFrequency(FrequencyType.INVENTORY);
                        for (ServerPlayer p : qe.getLevel().getServer().getPlayerList().getPlayers()) {
                            if (p.level() == qe.getLevel() && p.blockPosition().closerThan(qe.getBlockPos(), 16)) {
                                p.displayClientMessage(Component.literal("Quantum Entangloporters do not work between planets.")
                                      .withStyle(ChatFormatting.RED), true);
                            }
                        }
                    }
                }
            }
        }
    }
}
