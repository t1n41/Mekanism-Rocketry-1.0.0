package pl.sternik.mekrocketry.common;

import mekanism.api.text.ILangEntry;
import net.minecraft.Util;
import pl.sternik.mekrocketry.MekRocketry;

public enum MRLang implements ILangEntry {
    DESCRIPTION("description", "chunk_loader"),
    STATUS("gui", "status"),
    STATUS_ACTIVE("gui", "status.active"),
    STATUS_NO_POWER("gui", "status.no_power"),
    STATUS_REDSTONE("gui", "status.redstone"),
    STATUS_OFF("gui", "status.off"),
    STATUS_DISABLED_CONFIG("gui", "status.disabled_config"),
    CHUNKS("gui", "chunks"),
    LOADERS("gui", "loaders"),
    USAGE("gui", "usage"),
    OWNER("gui", "owner"),
    UPTIME("gui", "uptime"),
    COVERAGE("gui", "coverage"),
    COVERAGE_LABEL("gui", "coverage_label"),
    USAGE_GRAPH("gui", "usage_graph"),
    MAP_BUTTON("gui", "map_button"),
    MAP_TITLE("gui", "map_title"),
    MAP_ALL("gui", "map_all"),
    MAP_NONE("gui", "map_none"),
    MAP_CHUNK("gui", "map_chunk"),
    MAP_LOADED("gui", "map_loaded"),
    MAP_NOT_LOADED("gui", "map_not_loaded"),
    MAP_CENTER("gui", "map_center"),
    MAP_OUT_OF_RANGE("gui", "map_out_of_range"),
    MAP_HINT("gui", "map_hint"),
    SWITCH_ON("gui", "switch_on"),
    SWITCH_OFF("gui", "switch_off"),
    SWITCH_HINT("gui", "switch_hint"),
    UNKNOWN("gui", "unknown"),
    DESCRIPTION_REFINERY("description", "oil_refinery"),
    DESCRIPTION_TOWER("description", "separation_tower"),
    TOWER_STATUS("gui", "tower.status"),
    TOWER_IDLE("gui", "tower.idle"),
    TOWER_SPLIT("gui", "tower.split"),
    DESCRIPTION_RIG("description", "oil_rig"),
    REFINERY_MODE("gui", "refinery.mode"),
    REFINERY_MODE_NONE("gui", "refinery.mode_none"),
    REFINERY_ADDITIVE("gui", "refinery.additive"),
    REFINERY_RATE("gui", "refinery.rate"),
    REFINERY_NEEDS("gui", "refinery.needs"),
    RIG_RESERVOIR("gui", "rig.reservoir"),
    RIG_NO_OIL("gui", "rig.no_oil"),
    RIG_DEPLETED("gui", "rig.depleted"),
    RIG_RATE("gui", "rig.rate"),
    RIG_PUMPED("gui", "rig.pumped"),
    RIG_CHUNK("gui", "rig.chunk"),
    STATUS_FULL("gui", "status.full"),
    RIG_NONE("gui", "rig.none");

    private final String key;

    MRLang(String type, String path) {
        this.key = Util.makeDescriptionId(type, MekRocketry.rl(path));
    }

    @Override
    public String getTranslationKey() {
        return key;
    }
}
