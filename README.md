# SmoothForge 0.3.0-beta1

A client-side performance mod for **Minecraft 1.8.9 + Forge 11.15.1.2318**, intended for desktop Forge and Android through PojavLauncher.

The mod uses Java/Forge rendering hooks and vanilla client settings. It does not use native libraries, JNI, Java agents, Mixin, or bytecode transformers.

> **Release status:** beta source. A successful cloud build and automated tests do not prove runtime compatibility with every modpack, renderer, or Android device. This version requires a PojavLauncher smoke test.

## Features

### Existing 0.2.0 features
- Living-entity render-distance culling; player entities are never culled.
- Adaptive entity distance with small reductions and slower recovery.
- Reversible `UNCHANGED`, `BALANCED`, and `LOW_END` graphics profiles.
- Client-only `/smoothforge status` command.

### 0.3.0 visual entity clustering

Nearby entities are grouped for rendering only. The original entities remain loaded and separate.

**Experience orbs**
- Nearby orbs are represented by one larger visual orb.
- The representative is selected from the nearest orb in each cluster.
- Non-representative orb render calls are skipped.
- Orb collection, values, movement, and server updates are not modified.
- A separate render-distance setting can hide distant orb visuals on this client.

This reduces individual orb drawing work. It does **not** make the server award XP sooner or increase the server's pickup rate.

**Dropped items**
- Nearby dropped stacks are grouped only when item, damage value, and NBT tags match.
- One representative item is rendered as a larger stack visual.
- The displayed stack visual is capped at the vanilla 64-item rendering threshold.
- Individual dropped item entities, counts, pickup behavior, and server merging remain unchanged.
- Distant dropped-item visuals can be hidden client-side.

The visual group is not a real merged inventory stack. Other players and the server continue to see the actual entities.

### Item-frame contents
- Distant item-frame contents can be hidden to reduce item-model rendering.
- The item frame itself remains visible.
- Near item-frame contents render normally.
- This is a distance-based visual detail reduction, not a merge of item frames.

### Chest lid animation
- Chest lids are kept visually closed on the client.
- Chests remain usable; inventory contents and interaction are unchanged.
- This does not make a chest open through a solid block above it. That restriction is controlled by block interaction logic on the server. A client-only mod cannot override the rules of a remote server.

## Configuration

After first launch, edit `config/smoothforge.cfg` with Minecraft closed, then restart.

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

entities {
    B:enableXPOrbClustering=true
    I:xpOrbClusterRadius=2
    I:xpOrbRenderDistance=48
    B:enableDroppedItemClustering=true
    I:droppedItemClusterRadius=2
    I:droppedItemRenderDistance=48
}

tileEntities {
    B:enableItemFrameContentCulling=true
    I:itemFrameContentRenderDistance=32
    B:disableChestLidAnimation=true
}
```

All render-distance values are local client settings. Setting a distance to a small value hides visuals beyond that distance but does not unload or remove entities.

## Multiplayer behavior and limitations

SmoothForge is client-side only. It can be used on a client's Forge 1.8.9 installation when joining a multiplayer server, without installing it on the server.

It does not:
- Merge XP or dropped item entities on the server.
- Change XP pickup delays, player cooldowns, or server-side XP awards.
- Change entity movement, AI, collisions, item pickup, or inventory state.
- Allow chests to open through blocks above them on a remote server.
- Reduce server TPS or server memory usage.

The renderer substitutions are installed only when the existing renderer is vanilla `RenderXPOrb` or `RenderEntityItem`. If another mod already supplies a custom renderer for either entity type, SmoothForge leaves that renderer untouched to reduce compatibility conflicts.

## Requirements and installation

- Minecraft 1.8.9
- Forge 1.8.9-11.15.1.2318
- Java 8 runtime
- For PojavLauncher, use a Java 8 runtime for this legacy Minecraft version

Install the JAR in the active Forge profile's `mods` folder. The same Java-only JAR is intended for desktop and PojavLauncher. On PojavLauncher, use the active game directory configured by the launcher.

## Build and automated checks

The project uses ForgeGradle 2.1, the Gradle wrapper, and JDK 8. GitHub Actions runs `setupDecompWorkspace` and `build`, including unit tests for spatial clustering math and visual aggregation limits.

Output: `build/libs/SmoothForge-0.3.0-beta1.jar`.

## Known limitations

- No guaranteed FPS increase. The result depends on entity count, scene, renderer, and hardware.
- The cluster manager rebuilds small local groups every five client ticks; entity updates and collision work remain vanilla.
- XP attraction and actual pickup speed are server-authoritative and are not changed.
- Dropped item visual clusters do not change stack merging rules.
- Item-frame culling hides only the frame's displayed item at the configured distance.
- Chest lid animation is disabled visually; chest TESR draw calls remain.
- Opening a chest with a block above it requires a server-side implementation and is intentionally not changed by this client-only build.
- A successful cloud build and unit tests are not a substitute for launching the beta on PojavLauncher.

## Release checklist

1. Confirm the mod appears in the Forge Mods list.
2. Test a dense XP-orb pile and confirm all XP is still collectible.
3. Test several nearby identical dropped stacks and confirm item pickup and counts are unchanged.
4. Test different NBT-tagged items together and confirm they are not visually grouped.
5. Test item frames nearby and at a distance.
6. Open and close single and double chests and confirm inventories work with the lid animation disabled.
7. Test with the usual client modpack only after the Forge + SmoothForge baseline launch is stable.
