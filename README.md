# SmoothForge

A lightweight, client-side performance mod for **Minecraft 1.8.9 + Forge 11.15.1.2318**.

The project targets Windows Minecraft and Android through PojavLauncher using the same Java-only mod JAR. It does not use native libraries, JNI, Java agents, or Mixin.

> **Status:** 0.1.0 source project. The code is committed, but the JAR has not yet been built or tested on Windows or PojavLauncher. Treat compatibility as a target until both tests pass.

## Version 0.1.0

The first optimization adds a configurable maximum render distance for non-player living entities.

- Default maximum distance: 48 blocks.
- Low-end preset: 32 blocks.
- Player entities are never hidden by this feature.
- Disabling entity culling restores normal vanilla rendering.
- Distant entities are still loaded, ticked, and simulated. This only cancels their living-entity render event.

This may help in crowded areas with many distant mobs. It is not expected to improve every scene, and it does not directly reduce entity AI, chunk rebuild work, or RAM usage. Minecraft already performs its own visibility and distance checks, so measure the difference before keeping the setting enabled.

## Requirements

- JDK 8 (not only a JRE).
- Windows, Linux, or macOS development computer.
- Internet access for the first Gradle/Forge setup.
- Minecraft 1.8.9.
- Forge 1.8.9-11.15.1.2318.
- Java 8 runtime in PojavLauncher for Minecraft 1.8.9.

The Gradle wrapper pins Gradle 4.10.3. This is an old Forge toolchain; use JDK 8 for setup, compilation, and the development client.

## Build on Windows

1. Install a JDK 8 distribution, such as Eclipse Temurin 8.
2. Open PowerShell in the repository folder.
3. Confirm both Java commands report version 1.8:

   \`\`\`powershell
   java -version
   javac -version
   \`\`\`

4. Prepare the Forge workspace:

   \`\`\`powershell
   .\gradlew.bat setupDecompWorkspace
   \`\`\`

5. Compile the mod:

   \`\`\`powershell
   .\gradlew.bat build
   \`\`\`

6. The mod JAR should be created at:

   \`\`\`text
   build\libs\SmoothForge-0.1.0.jar
   \`\`\`

7. Optional: launch the development client:

   \`\`\`powershell
   .\gradlew.bat runClient
   \`\`\`

The first setup downloads Minecraft/Forge dependencies and can take a while. On a 4 GB RAM computer, close browsers and other heavy applications first. If Gradle fails, save the complete error output; do not randomly change Gradle or Java versions.

## Install on Windows Minecraft

1. Install and launch the Forge 1.8.9 profile once.
2. Close Minecraft.
3. Copy SmoothForge-0.1.0.jar into %appdata%\\.minecraft\\mods.
4. Start the Forge profile and check the Mods menu for SmoothForge.

## Install on PojavLauncher

1. Install the matching Forge 1.8.9 profile in PojavLauncher.
2. Select a Java 8 runtime for Minecraft 1.8.9.
3. Launch Forge once without SmoothForge to make sure the base profile works.
4. Close the game.
5. Copy the same SmoothForge-0.1.0.jar into the mods folder belonging to that Pojav game directory.
6. Launch the Forge profile and check the Mods menu.

Pojav's game directory can vary by launcher version and configuration. Use the active game directory shown by Pojav rather than assuming a fixed Android path.

**Compatibility warning:** the mod is deliberately Java-only and avoids direct OpenGL calls and native dependencies. That reduces platform-specific risk but does not prove compatibility with every Pojav renderer, Android device, or other mod. Test first with Forge plus SmoothForge only. If it crashes, try the same Forge profile without the mod and keep the crash log.

## Configuration

Forge creates config/smoothforge.cfg after the first launch.

Example settings:

\`\`\`properties
general {
    B:enableEntityCulling=true
    B:lowEndPreset=false
    I:maxEntityRenderDistance=48
}
\`\`\`

- enableEntityCulling: enable or disable this optimization.
- lowEndPreset: when true, uses 32 blocks regardless of maxEntityRenderDistance.
- maxEntityRenderDistance: normal limit, allowed range 8–256 blocks.

Close Minecraft before editing the file, then restart the game.

## How to measure performance

Compare vanilla Forge against Forge + SmoothForge in the same world and location.

1. Use the same render distance, graphics, particles, FPS cap, VSync, FOV, renderer, and camera position.
2. Test an entity-heavy area, such as a pen containing many animals. An empty landscape is not a useful test for this optimization.
3. Warm up for one minute.
4. Record FPS every five seconds for one minute.
5. Repeat with SmoothForge enabled and then with lowEndPreset=true.
6. Run each condition more than once and compare the average and lowest observed FPS.

On Windows, use F3 for FPS and Task Manager for the javaw.exe CPU and memory readings. On Android, use the Minecraft F3 display or a Pojav-supported overlay. Keep the renderer identical between runs.

Do not expect a meaningful RAM reduction from 0.1.0: it does not unload entities or stop their ticking. Do not claim an FPS gain until measurements show one.

## Project layout

\`\`\`text
SmoothForge/
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
└── src/
    └── main/
        ├── java/com/smoothforge/
        │   ├── SmoothForge.java
        │   ├── client/EntityCullingHandler.java
        │   └── config/SmoothForgeConfig.java
        └── resources/mcmod.info
\`\`\`

## Roadmap

1. 0.1.0 — living-entity render-distance culling.
2. 0.2.0 — particle budget/limiter, with careful tests for gameplay effects.
3. 0.3.0 — tile-entity render culling, without disabling tile-entity logic.
4. 0.4.0 — chunk rebuild scheduling/budgeting.
5. 0.5.0 — profile and reduce avoidable allocations.
6. 0.6.0 — tune low-end presets from measurements on actual devices.

Add one optimization at a time. A release is not considered verified until it builds and passes basic tests on both Windows Forge and PojavLauncher.
