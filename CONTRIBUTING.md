# Contributing

Bug reports with steps to reproduce help the most. Please check first whether the problem is still there on
[Canvas](https://github.com/CraftCanvasMC/Canvas) of the same Minecraft version, or with the Quartz feature in question
switched off (`/quartz toggle <feature> false`). If it happens there too, it is not a Quartz bug.

## Changing the code

You need JDK 25 and Git with a name and email configured.

```sh
./gradlew applyAllPatches      # creates the sources
# edit canvas-server/src/minecraft/java and commit there
./gradlew rebuildAllServerPatches
./gradlew createPaperclipJar
```

Code outside the Minecraft sources lives in `canvas-server/src/main/java`. Mark changes in Minecraft classes with a
`// Quartz` comment, so they can be told apart from the changes of Canvas, Folia and Paper.

An optimization must give the same result as the code it replaces. Please include how you measured it, with the server,
the hardware and the numbers with and without the change.
