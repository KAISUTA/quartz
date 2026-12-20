# Quartz

**English** | [日本語](README.ja.md)

**Server software for Minecraft Java Edition 26.2 that copes better when players and mobs crowd together.**
Built on [Canvas](https://github.com/CraftCanvasMC/Canvas), a Folia fork.

[**Download**](../../releases/latest) | [Report a problem](../../issues)

## What it does

**Uses several processor cores for a crowded spot**
Folia runs places far apart on separate cores, but one crowded place gets one core.
Quartz also splits that place across cores when it gets heavy.

**Makes busy work cheaper**
This helps on a single core too.

- Villagers looking for job sites, mobs searching for blocks
- Finding nearby entities and players
- Collisions of shulkers and similar, checks while moving
- Sending entity updates to players
- Looking up and sending chunks
- Natural mob spawning

It does not remove mobs or tick them less often.

## Performance

Time of one tick in milliseconds (lower is better).

| Scene | Folia | Canvas | Quartz |
|---|---|---|---|
| 2500 farm animals and husks | 17.5 | 16.7 | **7.7** |
| 600 villagers | 28.6 | 22.2 | **6.2** |
| 500 cows packed together | 5.6 | 5.6 | **3.6** |
| 300 shulkers packed together | 2.0 | 1.9 | **1.2** |
| 16 players and 700 mobs | 10.4 | 10.3 | **9.1** |

These scenes are built to be heavy, so expect a smaller difference on a real server.
Folia is slightly faster with nothing going on, and starts slightly sooner.

<details>
<summary>Test conditions and breakdown</summary>

Ryzen 7 5800X, Windows 11, Java 25, 4 GB heap (ZGC), 12 logical processors, activation range off, simulation
distance 10. Folia 26.2 build 7, the Canvas 26.2 base and Quartz with default settings; median of 3 runs each.
Players are test bots, no plugins.

On a development build, the cheaper work and the extra cores contributed like this (ms).

| Scene | Canvas | Cheaper work only | Several cores too |
|---|---|---|---|
| 1500 villagers | 45.2 | 19.6 | 3.7 |
| 1500 shulkers packed together | 16.0 | 7.9 | 5.3 |
| 4000 mobs spread out | 23.4 | 18.8 | 4.8 |
| 900 mobs packed together | 5.8 | 4.9 | 4.3 |

</details>

## Running

1. Install Java 25 and put the [downloaded](../../releases/latest) jar into a new folder.
2. Start it:
   ```sh
   java -Xms4G -Xmx4G --add-modules=jdk.incubator.vector -jar quartz-26.2.jar --nogui
   ```
3. Accept `eula.txt` and start again.

Use plugins that support Folia.

## Settings

Nothing needs to be set.

- `/quartz` (permission `quartz.command`): switch single features on and off
- Java option `-Dquartz.parallel=false`: turn multi-core ticking off

## Before you use it

It runs the Japanese server K-Craft, but is still in development. **Back up your world first.**

- Entities in one place are ticked in a different order than usual.
- Mobs packed into one or two chunks cannot be split across cores.
- Many plugins listening to frequent events reduce the gain.

## Building

JDK 25 and Git are needed (on Windows use `.\gradlew.bat`). The jar is written to `canvas-server/build/libs/`.

```sh
./gradlew applyAllPatches
./gradlew createPaperclipJar
```

## License

GPL-3.0 ([LICENSE](LICENSE)). An unofficial fork building on Canvas, Folia, Paper, Purpur and Leaf, not affiliated
with them or with Mojang or Microsoft.
