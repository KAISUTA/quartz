# Quartz

**English** | [日本語](README.ja.md)

Server software for Minecraft Java Edition 26.2. Built on [Canvas](https://github.com/CraftCanvasMC/Canvas), a Folia
fork, it makes common work cheaper and **lets a crowded spot use several processor cores**.

It runs the Japanese server K-Craft (which is on a slightly earlier build).
It is still in development and may have bugs, so back up your world before using it.
Please report problems in [Issues](../../issues).

## Features

- Folia and Canvas run one region on one core. Quartz splits a region across cores when it gets heavy.
- Light regions stay on one core, so almost no extra processor time is used.
- Searches done by villagers, farm animals, shulkers and others are cheaper.
- It does not work by removing mobs or ticking them less often.

## Performance

Time of one tick in milliseconds (lower is better)

| Scene | Folia | Canvas | Quartz |
|---|---|---|---|
| 2500 farm animals and husks | 17.5 | 16.7 | **7.7** |
| 600 villagers | 28.6 | 22.2 | **6.2** |
| 500 cows packed together | 5.6 | 5.6 | **3.6** |
| 300 shulkers packed together | 2.0 | 1.9 | **1.2** |
| 16 players and 700 mobs | 10.4 | 10.3 | **9.1** |

These scenes are built to be heavy. Expect a smaller difference on a real server.
Folia is slightly faster with nothing going on, and starts slightly sooner.

<details>
<summary>Test conditions</summary>

Ryzen 7 5800X, Windows 11, Java 25, 4 GB heap (ZGC), 12 logical processors, activation range off, simulation
distance 10. Folia 26.2 build 7, the Canvas 26.2 base and Quartz with default settings; median of 3 runs each.
Players are test bots, no plugins.

</details>

## What got cheaper

These are cheaper even on a single core.

- Villagers looking for job sites, mobs searching for blocks
- Finding nearby entities and players
- Collisions of shulkers and similar, checking the surroundings while moving
- Sending entity updates to players
- Looking up loaded chunks, reusing the chunk data sent to players
- Natural mob spawning

Measured on a development build, with the optimizations alone and with several cores (time of one tick, ms).

| Scene | Canvas | Optimizations only | Several cores too |
|---|---|---|---|
| 1500 villagers | 45.2 | 19.6 | 3.7 |
| 1500 shulkers packed together | 16.0 | 7.9 | 5.3 |
| 4000 mobs spread out | 23.4 | 18.8 | 4.8 |
| 900 mobs packed together | 5.8 | 4.9 | 4.3 |

This release keeps light regions on one core, so the figures with several cores differ somewhat.

## Running

1. Install Java 25 and put the jar from [Releases](../../releases) into a new folder.
2. `java -Xms4G -Xmx4G --add-modules=jdk.incubator.vector -jar quartz-26.2.jar --nogui`
3. Accept `eula.txt` and start again.

Use plugins that support Folia.

## Settings

The defaults work as they are. `/quartz` (permission `quartz.command`) switches single features on and off.
The option `-Dquartz.parallel=false` turns multi-core ticking off.

## Notes

- Entities within a region are ticked in a different order than usual.
- Mobs packed into one or two chunks cannot be split across cores.
- Many plugins listening to frequent events reduce the gain.

## Building

JDK 25 and Git are needed (on Windows use `.\gradlew.bat`).

```sh
./gradlew applyAllPatches
./gradlew createPaperclipJar
```

The jar is written to `canvas-server/build/libs/`.

## License

GPL-3.0 ([LICENSE](LICENSE)). An unofficial fork building on Canvas, Folia, Paper, Purpur and Leaf, not affiliated
with them or with Mojang or Microsoft.
