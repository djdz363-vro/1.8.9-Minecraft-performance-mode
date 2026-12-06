# SmoothForge 0.2.0-beta1

A configurable, client-side performance mod for **Minecraft 1.8.9 + Forge 11.15.1.2318**.

The same Java-only JAR is intended for desktop Forge and Android through PojavLauncher. The project does not use native libraries, JNI, Java agents, Mixin, or bytecode transformers.

> **Release status:** beta source. GitHub Actions must compile this exact branch successfully before the JAR is considered build-ready. PojavLauncher compatibility still requires a device run of this beta.

## Features

### 1. Living-entity render culling

- Cancels rendering of non-player living entities outside the selected distance.
- Never culls player entities.
- Leaves entity ticking, AI, collisions, and server simulation untouched.
- Default maximum distance: 48 blocks.
- Optional fixed low-end distance: 32 blocks.
- Configurable distance: 8–256 blocks.

This is a render-only optimization. It can help in scenes containing many distant mobs, but it does not unload entities or reduce server TPS.

### 2. Adaptive entity distance

Adaptive mode checks the client's reported FPS at a configurable interval.

- If FPS is below the target threshold, render distance is reduced by four blocks.
- If FPS remains comfortably above target, distance recovers more slowly, by two blocks.
- It never exceeds the configured base distance or drops below the configured minimum.
- Hysteresis and slow recovery reduce rapid distance oscillation.

Default target: 30 FPS. Default minimum distance: 16 blocks. Default check interval: 60 client ticks (approximately three seconds).

Adaptive culling is not a universal FPS booster. It only reduces rendering work associated with distant non-player living entities.

### 3. Reversible graphics profiles

The profile is applied when a world is entered. Previous values are restored when leaving that world, unless the player changed an individual setting in the meantime.

- `UNCHANGED`: do not modify vanilla video settings.
- `BALANCED`: use at least Decreased particles and disable entity shadows.
- `LOW_END`: use Minimal particles, disable entity shadows, switch to Fast graphics, disable ambient occlusion, and disable clouds.

The default is `BALANCED`. These are ordinary Minecraft client settings, not a custom particle engine or server-side change.

### 4. Client status command

Run `/smoothforge` or `/smoothforge status` in chat to display current FPS, entity culling state, entity render distance, adaptive mode, graphics profile, and target FPS.

The command is client-side. It does not send a command to a multiplayer server.

## Configuration

After first launch, edit `config/smoothforge.cfg`. Close Minecraft before editing and restart the game to load changes.

Example:

```properties
general {
    B:enableEntityCulling=true
    B:lowEndPreset=false
    I:maxEntityRenderDistance=48
}

adaptive {
    B:adaptiveEntityCulling=true
    I:adjustmentIntervalTicks=60
    I:minimumAdaptiveEntityDistance=16
    I:targetFPS=30
}

graphics {
    S:graphicsProfile=BALANCED
}
```

Supported graphics profile values are `UNCHANGED`, `BALANCED`, and `LOW_END`. An unknown value falls back to `BALANCED`.

## Multiplayer behavior

SmoothForge is client-side only. It can be installed on the player's client when joining a Forge 1.8.9 server; the server does not need SmoothForge.

The mod only changes what this client renders and selected local video settings. It does not hide entities from other players, change hitboxes, change entity logic, or improve server performance.

## Requirements

- Minecraft 1.8.9
- Forge 1.8.9-11.15.1.2318
- Java 8 runtime
- PojavLauncher users: select a Java 8 runtime for this legacy Minecraft version

## Install

1. Launch the Forge 1.8.9 profile once.
2. Close Minecraft.
3. Copy `SmoothForge-0.2.0-beta1.jar` into that profile's `mods` folder.
4. Start Forge and confirm SmoothForge appears in the Mods list.
5. Open a world and use `/smoothforge status` to inspect the active settings.

On PojavLauncher, use the active game directory configured in the launcher. Do not assume every Pojav installation uses the same Android folder path.

## Build

The project uses the Gradle wrapper and ForgeGradle 2.1 with JDK 8. GitHub Actions builds the JAR in the cloud. The output is `build/libs/SmoothForge-0.2.0-beta1.jar`.

## Known limitations

- No guaranteed FPS increase. Results depend on the scene and bottleneck.
- Entity culling does not reduce entity updates, AI, collisions, or network traffic.
- The graphics profile only changes local Minecraft video settings while a world is active.
- No particle interception, tile-entity culling, chunk scheduler, or ASM patch is included. Those need separate compatibility and correctness work.
- A successful cloud build proves compilation, not runtime stability on every Forge modpack, renderer, or Android device.

## Release checks

A beta is not considered device-verified until it has been launched on Forge 1.8.9 and PojavLauncher. Keep the first device launch with SmoothForge and Forge only, then add other client mods after confirming the baseline launch works.
