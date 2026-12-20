# Quartz

**English** | [日本語](README.ja.md)

Quartz is an unofficial fork of [Canvas](https://github.com/CraftCanvasMC/Canvas) (itself based on
[Folia](https://github.com/PaperMC/Folia) and [Paper](https://github.com/PaperMC/Paper)) for Minecraft Java Edition 26.2.
It makes lookups that run many times per tick cheaper, and it can tick the entities of **one crowded region** on several
threads.

> **Used in production** on the Japanese server K-Craft (an earlier build; this release has changes that have not run
> there yet). **There are probably still bugs.** Back up your world and try a copy first. Report problems
> [here](../../issues), not to Canvas, Folia or Paper.

## Why

Folia and Canvas run one region on one thread. When players and mobs gather in one place, that region is limited to one
core. Quartz splits the entity ticking of such a region by chunk and works on chunks that do not touch each other at the
same time.

Extra threads are only used when they are needed. A tick has 50 ms, and a region stays on one thread unless its entities
would take more than about 10 ms. Light regions therefore cost almost no extra processor time.

## Measurements

### Compared with Folia and Canvas

Same machine and settings for all three: Ryzen 7 5800X, Windows 11, Java 25, 4 GB heap with ZGC, the server limited to
12 logical processors, activation range off, simulation distance 10. Folia 26.2 build 7, the Canvas 26.2 commit Quartz is
based on, and this release with default settings. Median of 3 runs each, in alternating order. Time of one tick per
region, in milliseconds (lower is better).

| Scene (one region each) | Folia | Canvas | Quartz |
|---|---|---|---|
| 2500 farm animals and husks, spread out | 17.5 | 16.7 | **7.7** |
| 500 cows in a 15×15 box | 5.6 | 5.6 | **3.6** |
| 600 villagers in 16 houses with job sites | 28.6 | 22.2 | **6.2** |
| 300 shulkers in a 15×15 box | 2.0 | 1.9 | **1.2** |
| 16 players and 700 mobs | 10.4 | 10.3 | **9.1** |
| Nothing but loaded chunks | **0.08** | 0.12 | 0.12 |

| Whole server, all scenes at once | Folia | Canvas | Quartz |
|---|---|---|---|
| Processor use (100% is one core) | 117% | 131% | **102%** |
| Memory of the process | **4.3 GB** | 4.4 GB | 4.4 GB |
| Start-up time | **7.2 s** | 7.5 s | 7.5 s |

These are artificial scenes built to be heavy: many mobs in little space. A real server does many other things, and
**expect a much smaller gain there**. The players in this test are simple bots, without plugins.


### Parallel ticking on and off

Ryzen 7 5800X (8 cores), Windows 11, Java 25, 4 GB heap with ZGC. Time of one tick, and processor use of the server
(100% is one core). Mobs are cows, sheep, pigs, husks and chickens on flat ground, no players and no plugins.

| Scene | Off | On |
|---|---|---|
| 8 regions with 3000 mobs each | 17.7 ms, 109% | 9.8 ms, 205% |
| 1 region with 8000 mobs | 40.4 ms, 87% | 12.7 ms, 110% |
| 16 regions with 350 mobs each | 2.4 ms, 80% | 2.3 ms, 83% |

Your numbers will differ. Plugins that listen to frequent events reduce the gain, because events are still called one at
a time.

## Running

1. Install Java 25 and put the jar from [Releases](../../releases) into a new folder.
2. `java -Xms4G -Xmx4G --add-modules=jdk.incubator.vector -jar quartz-26.2.jar --nogui`
3. Accept the EULA in `eula.txt` and start again. Use plugins that support Folia.

## Settings

Operators (permission `quartz.command`):

| Command | Effect |
|---|---|
| `/quartz` | Lists which features are on and off |
| `/quartz toggle <feature> <true\|false>` | Switches a feature |
| `/quartz save` / `/quartz reload` | Writes or reads `config/quartz.properties` |

| Feature | What it affects |
|---|---|
| `chunk`, `anychunk` | Looking up loaded chunks (`anychunk` needs `chunk`) |
| `packetcache`, `lookahead` | Reusing chunk packet data, loading order in the direction of movement |
| `tracker`, `slices` | Entity tracking, skipping empty entity sections |
| `spatial`, `nearest` | Searching entities, finding the nearest player |
| `spawn`, `spawnermobs` | Natural spawning |
| `poi`, `goal` | Villager job sites and similar, mobs searching for blocks |
| `shulker`, `bullet`, `blockcol`, `hardcol` | Shulkers and hard collisions |
| `push`, `collide`, `inside`, `climb`, `fluid`, `biome` | Entity movement and surroundings |
| `parallel` | Ticking one region on several threads |

| Java option | Effect |
|---|---|
| `-Dquartz.parallel=false` | Turns parallel ticking off completely |
| `-Dquartz.parallel.threads=N` | Helper threads. Default: half of the logical processors, at most 7 |
| `-Dquartz.parallel.targetMs=10` | Entity time per region above which helpers are used. `0` always uses them |

## Differences to know about

- Entities of a region are ticked in a different order. None are skipped or ticked less often.
- While something reaches far (changing blocks, adding or removing mobs, teleporting, hurting players, calling plugin
  events) the other threads wait.
- Players, the ender dragon, the wither, TNT and entities with custom AI from plugins are ticked on one thread.
- Mobs packed into one or two chunks cannot be split, so they get no faster.
- Quartz does not send statistics to bStats.

## Building

JDK 25 and Git (with a name and email configured) are needed. On Windows use `.\gradlew.bat`.

```sh
./gradlew applyAllPatches
./gradlew createPaperclipJar
```

The jar is written to `canvas-server/build/libs/`. The Quartz changes are in
`canvas-server/minecraft-patches/features/0004-*.patch`.

## License and credits

GPL-3.0, like Canvas. See [LICENSE](LICENSE) and the licenses in `canvas-server/src/main/resources/META-INF/licenses/`.
Quartz stands on the work of the Canvas, Folia, Paper, Purpur and Leaf projects. It is not affiliated with any of them,
nor with Mojang or Microsoft.
