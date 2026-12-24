# Season Cycle Mod — Fabric source project

Target: Minecraft Java 26.3, Fabric, intended for MojoLauncher.

## Features in this version
- Four-season calendar: Spring, Summer, Autumn, Winter
- Seven Minecraft days per season (28-day cycle)
- `/season` reports the current season
- `/season next` previews the next season
- Server announcement when the season changes

## Honest feature status
This is a functional calendar prototype/source project. It does not yet recolor vanilla leaves, spawn persistent falling-leaf effects, accumulate snow on roofs/terrain, or melt snow automatically. Those require client rendering and world-block hooks and must be implemented and tested against the exact 26.3 Fabric API. This project does not claim those video visuals are finished.

## Build
Requires the Minecraft 26.3-compatible JDK/Gradle/Fabric toolchain and network access to Fabric/Minecraft repositories. Run `gradle build` from this folder. The resulting JAR should appear under `build/libs/`.

I could not compile or test the JAR in this environment because Gradle is not installed and only JDK 21 is available (the project config requests JDK 25). This ZIP is source code, not an installable mod JAR.

## Install after building
1. Make a backup copy of your world.
2. In MojoLauncher, use a Minecraft 26.3 Fabric profile.
3. Put the built JAR in that profile's `mods` folder.
4. Launch and run `/season` in chat.
