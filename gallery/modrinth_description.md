# Mekanism: Rocketry

**Ad Astra integration for Mekanism.** Space travel now runs on a real Mekanism industry: drill crude oil, refine it, separate it and only then fuel your rocket.

## Rocket fuel from crude oil only

There are no shortcuts. The Ad Astra Fuel Refinery and Cryo Freezer are disabled, and so are their recipes. Fuel comes from a full chemical chain:

1. **Oil Drilling Rig** (3x3x6 multiblock) pumps oil from reservoirs under the chunk. About 1 in 5 chunks has oil. Oceans, deserts, badlands and swamps have more.
2. **Rotary Condensentrator**: oil → *Crude Oil* (gas).
3. **Isotopic Centrifuge**: 2 Crude Oil → 1 *Naphtha*.
4. **Chemical Infuser**: Naphtha + Hydrogen → *Hydrotreated Naphtha*.
5. **Oil Refinery** (5x3x3 multiblock): Hydrotreated Naphtha + Bio Fuel → *Rocket Fuel Blend*.
6. **Separation Tower** (4x4x10 multiblock): 5 mB Blend → **4 mB Rocket Fuel** + 1 mB Ethene. Mekanism turns the ethene into HDPE for your space suit.

**Cryo Fuel** comes from Hydrotreated Naphtha + 2 Oxygen in a Chemical Infuser, which gives *Oxygenated Propellant*. The Oil Refinery then adds Ice Shards to make Cryo Fuel. **Tier 3 and Tier 4 rockets fly only on Cryo Fuel.**

## Mekanism-style multiblocks

The Oil Drilling Rig, Oil Refinery and Separation Tower are built from Mekanism textures and use Mekanism's port colours:

- green: energy
- gold: gas
- orange: fluid
- large port: items

**Building the Oil Refinery and Separation Tower:** place their blocks (Steel Casing, Refinery Pipe Block and the controller), then right-click the controller with a Mekanism **Configurator**. If a block is in the wrong place, it is marked with red particles. Breaking the machine gives every block back.

In game, press **U** on a controller in JEI and open the **Multiblock** tab. It shows a rotating 3D preview that builds up one layer at a time, plus the full list of blocks you need.

**Oil Refinery (5 x 3 x 3):** 1 Refinery Controller, 16 Steel Casing, 16 Refinery Pipe Block.
- Layer 1: a 5 x 3 floor of casing, with the controller in the middle of the front edge, facing you.
- Layers 2-3: two 2 x 2 pipe tanks at the back, one on each side. On layer 2, add one casing between the tanks (the heater) and one casing at the front-right corner (the control cabinet).

**Separation Tower (4 wide, 4 deep, 10 high):** 1 Separation Tower Controller, 17 Steel Casing, 36 Refinery Pipe Block.
- Layer 1: a 4 x 4 floor of casing, with the controller on the front edge, 2nd block from the right.
- Layers 2-10: a 2 x 2 pipe column, 9 blocks high, directly behind the controller and the block to its left.
- Layer 2: two casings on the right side of the column, at the front (the machine room).

The gallery has a picture guide for each machine, with every layer shown.

**Oil Drilling Rig:** place it like any other block.

## Ad Astra crafting reworked

Ad Astra machines, rocket parts and space suits now need Mekanism components:

- **Machines:** NASA Workbench (Ultimate Control Circuit), Compressor, Oxygen Loader, Oxygen Distributor, Water Pump, Gravity Normalizer, Energizer, Oxygen Sensor, Etrionic Capacitor, Ti-69 and Launch Pad, all built around Steel Casings.
- **Engines** follow the circuit and alloy tiers: Steel (Ultimate, Atomic Alloy) → Desh (Absolute, Radiance Alloy) → Ostrum (Supreme, Thermonuclear Alloy) → Calorite (Cosmic, Shining Alloy). Each one is built from the previous engine.
- **Rocket tanks** need Max Chemical Tanks: Steel (Ultimate Max, from More Machine) → Desh (Absolute Max) → Ostrum (Supreme Max) → Calorite (Cosmic Max).
- **Space suits** use HDPE instead of wool. The Jet Suit needs a Mekanism Jetpack.

## Beyond Ultimate: explore space (Mekanism Extras)

To push your factories past Ultimate with Mekanism Extras, you have to visit the planets:

- **Absolute (Moon):** Radiance Dust is made from **Desh Dust** + Uranium Oxide in the Osmium Compressor. Glowstone no longer works.
- **Supreme (Mars):** the Supreme Control Circuit needs 2 **Ostrum Plates**.
- **Cosmic (Venus):** the Cosmic Control Circuit needs 2 **Calorite Plates**.
- **Infinite (Glacio):** the Infinite Control Circuit needs 2 **Naquadah Ingots**. Naquadah ore no longer spawns in the Overworld or the End. It spawns only on Glacio, about as often as iron does on Earth.

Each tier's Tier Installer needs that tier's circuit, so you can't upgrade your factories without the planet material.

## More Machine tanks in Mekanism Extras tiers

Mekanism: More Machine adds Mid and Max Chemical Tanks only up to Ultimate. This mod adds them in all four Mekanism Extras tiers:

| Tier | Mid Chemical Tank | Max Chemical Tank |
|---|---|---|
| Absolute | 16x Ultimate Mid | 16x Ultimate Max (524,288,000 mB) |
| Supreme | 128x | 128x (4,194,304,000 mB) |
| Cosmic | 1,024x | 1,024x |
| Infinite | 8,192x | 8,192x |

Output rate grows by the same factor. Each tank is upgraded from the tier below with that tier's Extras alloy and osmium, and keeps its contents. Like in More Machine, two Mid tanks and Dynamic Tanks also make a Max tank. Each tier has its own valve color: yellow, red, purple and an animated rainbow for Infinite.

## Space ores in Mekanism

Desh, Ostrum and Calorite go through Mekanism ore processing: ×2 in the Enrichment Chamber, ×3 in the Purification Chamber, ×4 in the Chemical Injection Chamber. The mod adds its own dusts, dirty dusts, clumps and shards for all three metals.

## Requirements

- Minecraft 1.20.1, Forge 47+
- Mekanism 10.4.x
- Ad Astra 1.15.x
- Mekanism Extras 1.5+ (required)
- Mekanism: More Machine 1.2+ (required)
- Mekanism: Ad Astra Ores (optional, adds Mekanism ores to the planets)
- JEI (optional, recommended)

## Credits

Multiblock and item textures are built from **Mekanism** assets by aidancbrady and the Mekanism team (MIT License). This mod includes no Ad Astra assets; it only integrates with Ad Astra.
