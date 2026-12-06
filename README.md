# Mekanism: Rocketry

Ad Astra integration for Mekanism (Minecraft 1.20.1, Forge).

Rocket fuel comes only from crude oil, processed through a Mekanism chemical chain and three Mekanism-style multiblocks: the Oil Drilling Rig, the Oil Refinery and the Separation Tower. Ad Astra machines, rockets and space suits are crafted from Mekanism parts, and Mekanism Extras tiers past Ultimate need materials from the Moon, Mars, Venus and Glacio.

Download: [Modrinth](https://modrinth.com/mod/mekanism-rocketry-ad-astra-integration)

## Requirements

- Minecraft 1.20.1, Forge 47+
- Mekanism 10.4.16+
- Ad Astra 1.15+
- Mekanism Extras 1.5+
- Mekanism: More Machine 1.2+
- Optional: Mekanism: Ad Astra Ores, JEI

## Building

1. Put `mekmm-1.20.1-1.2.1.jar` (Mekanism: More Machine) into `libs/` as `mekmm-1.2.1.jar`.
2. Run `gradle build` with Gradle 8.8 and Java 17.
3. The jar is in `build/libs/`.

The scripts in `tools/` regenerate models, textures and data files. Some of them need an unpacked Mekanism jar; set its path in the `MEKJAR` environment variable.

## License

MIT. Multiblock and item textures are built from Mekanism assets by aidancbrady and the Mekanism team (MIT License, see `src/main/resources/LICENSE_MEKANISM`). This mod includes no Ad Astra assets.
