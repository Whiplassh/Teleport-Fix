# Teleport FIX - Fabric 26.2

Port of Teleport FIX 4.0 (Frolov Maxim), preserving the local Fabric 1.21.11 implementation.

## Installation

Requires Minecraft **26.2**, **Java 25**, Fabric Loader **0.20.1+**, and Fabric API **0.161.0+26.2**.
Install `teleport-fix-1.0.0+26.2.jar` and Fabric API on the server and clients.
The `-sources.jar` is for developers.

## Preserved behavior

- Rebindable U key and the original 3 by 3 theme menu.
- Red, Blue, Green, Purple, None, Orange, Cyan, Pink, Black, in the original order, with original colors, particles and sounds. None still uses yellow particles and thunder.
- Five rings at both teleport endpoints, with original radii, heights, particle counts, Gaussian distribution, velocities, dust sizes, volume and pitch.
- Movement detection strictly above five blocks per tick (squared distance > 25), including fast flight. Dimension changes trigger independently of distance.
- Nearby living entities, including players, are transported from the original +/-0.5-block cube, preserving relative positions and rotation, including across dimensions.
- Position snapshots and a transported-entity set prevent repeated group transport within one tick. History is cleared on disconnect and server stop.
- Default Red theme; persistent Fabric attachment `teleportfx:theme`, copied on death. The server validates theme indices.
- Legacy `ForgeData.TeleportFXTheme` import only when no new attachment exists. This migrates the setting, not an entire old Forge world.
- One complete effect packet per endpoint to observers within 128 blocks. The client waits for the correct dimension, all ring chunks, the loading screen to close, and three ready ticks.
- Forced particles preserve complete rings with minimal particle settings. The queue is limited to 128 effects and 600 ticks and clears on disconnect.
- Dedicated-server-safe initialization, original mod/network identifiers, translations and icon.

## Build and verification

Use JDK 25:

```powershell
.\gradlew.bat build
.\gradlew.bat runGameTest
.\gradlew.bat runClientGameTest
```

Output: `build/libs/teleport-fix-1.0.0+26.2.jar`.
Test sources in `src/gametest` are excluded from the gameplay JAR.

Server tests cover all nine themes and three dimensions (54 effect packet round trips), selected-theme packets, attachment save/load, legacy import, invalid indices, the strict five-block threshold, nearby mob/player offsets, the selection cube, repeated group transport, history cleanup, and dimension changes. Cross-dimension tests verify removal for dimension transfer and the accompanying player's destination; they do not assert the replacement mob's position before its destination chunk starts tracking it.

The client test exercises U, all nine buttons, server receipt of each selection, real S2C effect packets and particle creation, and saves a menu screenshot. Compilation, initial server checks and an earlier client run passed during porting; the final revised tests should be run using the commands above.

The restricted local environment uses `.gradle-user` and `build-fabric` with cached dependencies. Gameplay JARs are also copied to `build/libs`.

## Migration

Reference projects: local Spider-Overhaul and twilightforest in `fabric 26.2`.
Loom **1.19.3**, Gradle **9.8.2**, Java **25**, unobfuscated game names without Yarn mappings.
Adapted payload codecs/registration, key mappings, GUI extraction, dimensions, particles, sounds, and legacy `ValueInput` loading.

References: [Fabric Loom](https://docs.fabricmc.net/develop/loom/) and [Fabric 26.2 changes](https://fabricmc.net/2026/06/15/262.html).
