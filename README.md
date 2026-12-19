# HealVisuals (Fabric, Minecraft 1.21.11)

Right Shift in game (singleplayer or server) opens the menu.
LMB on a feature = on/off, RMB = its settings. Settings are saved in .minecraft/config/healvisuals.json

## Features
Visuals: Full Bright, Jump Circles, Trail, Hit Particles, Kill Effect (burn to ash)
HUD: Keystrokes, Potions
Performance: FPS Boost

## Build without installing anything (GitHub)
1. Create a GitHub repo, upload all files of this folder (keep the .github folder).
2. Actions tab -> build -> Artifacts -> healvisuals-jar.

## Build locally
Install JDK 21 and Gradle 9.x, then in this folder:  gradle build
Jar: build/libs/healvisuals-1.0.0.jar

## Install
Fabric Loader 0.18.x + Fabric API for 1.21.11, put the jar into .minecraft/mods.
For a profile named "healvisuals": Minecraft Launcher -> Installations -> New -> Version: fabric-loader-1.21.11.

If gradle.properties versions are reported as missing, take the current ones from https://fabricmc.net/develop
