# DespairMod

**A Minecraft survival mod where the world gradually falls into despair.**

DespairMod is a Minecraft Forge mod in which the world's Stage increases over time, making targeted mobs stronger.

Players must face increasingly powerful enemies and overcome the world's growing despair.

## Features

- **Stage System:** Tracks the world's despair level from Stage 0 to Stage 10.
- **Mob Enhancement:** Targeted mobs gain increased attack damage, health, movement speed, and other attributes as the Stage increases.
- **Elite Mobs:** From Stage 5 onward, targeted mobs have a chance to spawn as glowing elite variants.
- **Visual Changes:** Targeted mobs gradually appear darker as the Stage increases.
- **Player Enhancement:** Use Hope Fragments to improve your character's abilities.
- **Weather Changes:** Thunderstorms are maintained at Stage 10.

## Stage System

The world's Stage ranges from 0 to 10.

Using a **Despair Remnant** increases the Stage by 1. Natural Stage progression begins after the first use.

The first natural increase, from Stage 1 to Stage 2, takes one in-game day. After that, the intervals become 5, 7, 9 days, and so on, depending on the Stage. Natural progression stops at Stage 10.

## Mob Enhancement

Targeted regular mobs and boss mobs become stronger as the Stage increases.

Only specifically registered regular mobs are affected; not every mob in the game is a target.

From Stage 5 onward, regular targeted mobs have a Stage-dependent chance to spawn as glowing elite variants.

## Player Enhancement

Defeating targeted mobs may reward **Hope Fragments**.

Using a Hope Fragment randomly selects one of the following enhancement sets:

- Attack and Mining
- Defense
- Movement and Jump
- Health and Regeneration

Each enhancement set has a maximum of 1,000 upgrades.

By default, press **P** to open the player enhancement screen. The key binding can be changed in the in-game Controls settings.

## Items

| Item | Purpose |
|---|---|
| Despair Remnant | Increases the world's Stage by 1 |
| Hope Fragment | Enhances the player |
| Hope Cluster | Resets the world's Stage to 0 |

### Recipes

**Despair Remnant**
- 4 Ghast Tears
- 2 Nether Bricks
- 2 Soul Sand
- 1 Crying Obsidian

**Hope Cluster**
- 8 Hope Fragments
- 1 Enchanted Golden Apple
- 1 Nether Star
- 1 Dragon Head

## Player Death

- **Stage 1–9:** The Stage and player enhancements are reset.
- **Stage 10:** The Stage is preserved, but player enhancements are reset.

## Requirements

| Component | Version |
|---|---|
| Minecraft | 1.20.1 |
| Minecraft Forge | 47.4.28 |
| Java | 17 |

These are the project's build target versions. Compatibility with other versions has not been verified.

## Installation

1. Install Minecraft 1.20.1 and Minecraft Forge 47.4.28.
2. Obtain the DespairMod JAR file from its distribution source.
3. Place the JAR file in your Minecraft `mods` folder.
4. Launch Minecraft using your Forge profile.

## Languages

- Japanese
- English

Both languages have been tested in-game.

## License

Original DespairMod code and assets are **All Rights Reserved**.

See [`DESPAIRMOD-LICENSE.txt`](DESPAIRMOD-LICENSE.txt) for details.

Minecraft Forge and other third-party software or assets remain subject to their respective licenses and notices.

## Credits

For Minecraft Forge and related credits, see the included `LICENSE.txt` and `CREDITS.txt` files.