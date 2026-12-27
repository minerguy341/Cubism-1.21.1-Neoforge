# Cubism 1.21.1 porting inventory

Upstream `e76eeb9` (Minecraft 26.3) checked against NeoForge 21.1.268 (Minecraft 1.21.1).

## How the tags were made

- Every mixin target was looked up in both game jars, after normalizing renamed and moved classes.
- The upstream sources were compiled against 1.21.1. Error counts are a lower bound.
- Design notes for C rows are hand-written and are proposals, not tested.
- **A does not mean it works.** It compiles and its targets were found. Handler arguments, ordinals, slices, local captures and behavior were not checked.

| Tag | Meaning |
|---|---|
| A | No problem found |
| B | Needs edits or a new target |
| C | Needs a redesign or rewrite |
| D | Dropped |
| compat | Optional mod support, port in Phase 10 (its mod classes were not checked) |
| later | Optional mod support, not yet decided |

Status is `todo`, `partial`, `ported` or `dropped`. Tags record the state before porting. Files added by the backport
(such as the game tests) have no row.

## Totals

| Area | A | B | C | D | compat | later |
|---|--:|--:|--:|--:|--:|--:|
| build and docs | 6 | 12 | 0 | 0 | 0 | 0 |
| client: (root) | 6 | 3 | 1 | 0 | 0 | 0 |
| client: compat | 0 | 0 | 0 | 0 | 2 | 0 |
| client: compat/distanthorizons | 0 | 0 | 0 | 0 | 1 | 0 |
| client: compat/distanthorizons/mixin | 0 | 0 | 0 | 0 | 10 | 0 |
| client: compat/entityculling | 0 | 0 | 0 | 0 | 1 | 0 |
| client: compat/entityculling/mixin | 0 | 0 | 0 | 0 | 1 | 0 |
| client: compat/flashback | 0 | 0 | 0 | 1 | 0 | 0 |
| client: compat/flashback/mixin | 0 | 0 | 0 | 3 | 0 | 0 |
| client: compat/iris | 0 | 0 | 0 | 0 | 5 | 0 |
| client: compat/iris/mixin | 0 | 0 | 0 | 0 | 11 | 0 |
| client: compat/lambdabettergrass/mixin | 0 | 0 | 0 | 0 | 0 | 1 |
| client: compat/sodium | 0 | 0 | 0 | 0 | 6 | 0 |
| client: compat/sodium/mixin | 0 | 0 | 0 | 0 | 10 | 0 |
| client: compat/sound_physics_remastered | 0 | 0 | 0 | 0 | 1 | 0 |
| client: compat/sound_physics_remastered/mixin | 0 | 0 | 0 | 0 | 3 | 0 |
| client: compat/voicechat/mixin | 0 | 0 | 0 | 0 | 0 | 1 |
| client: compat/voxy | 0 | 0 | 0 | 1 | 0 | 0 |
| client: compat/voxy/mixin | 0 | 0 | 0 | 13 | 0 | 0 |
| client: compat/xaerominimap | 0 | 0 | 0 | 0 | 1 | 0 |
| client: compat/xaerominimap/mixin | 0 | 0 | 0 | 0 | 4 | 0 |
| client: compat/xaeroworldmap/mixin | 0 | 0 | 0 | 0 | 0 | 1 |
| client: debug | 0 | 3 | 0 | 0 | 0 | 0 |
| client: gui | 1 | 5 | 5 | 0 | 0 | 0 |
| client: mixin/border | 0 | 0 | 2 | 0 | 0 | 0 |
| client: mixin/debug | 0 | 0 | 1 | 0 | 0 | 0 |
| client: mixin/gui | 4 | 1 | 2 | 0 | 0 | 0 |
| client: mixin/navigation | 1 | 1 | 3 | 0 | 0 | 0 |
| client: mixin/player | 2 | 2 | 6 | 0 | 0 | 0 |
| client: mixin/render | 1 | 0 | 23 | 0 | 0 | 0 |
| client: mixin/sky | 1 | 0 | 10 | 0 | 0 | 0 |
| client: mixin/sound | 0 | 1 | 1 | 0 | 0 | 0 |
| client: mixin/world | 0 | 4 | 1 | 0 | 0 | 0 |
| client: platform | 1 | 0 | 0 | 0 | 0 | 0 |
| client: render | 0 | 0 | 7 | 0 | 0 | 0 |
| fabric | 0 | 0 | 0 | 13 | 0 | 0 |
| main: (root) | 0 | 0 | 1 | 0 | 0 | 0 |
| main: border | 1 | 0 | 0 | 0 | 0 | 0 |
| main: compat | 0 | 0 | 0 | 0 | 1 | 0 |
| main: compat/chunky | 0 | 0 | 0 | 0 | 1 | 0 |
| main: compat/chunky/mixin | 0 | 0 | 0 | 0 | 1 | 0 |
| main: compat/distanthorizons | 0 | 0 | 0 | 0 | 1 | 0 |
| main: compat/distanthorizons/mixin | 0 | 0 | 0 | 0 | 4 | 0 |
| main: compat/lithostitched/mixin | 0 | 0 | 0 | 0 | 1 | 0 |
| main: compat/server_replay/mixin | 0 | 0 | 0 | 0 | 0 | 1 |
| main: compat/voicechat/mixin | 0 | 0 | 0 | 0 | 0 | 1 |
| main: compat/voxyworldgenv3 | 0 | 0 | 0 | 0 | 0 | 2 |
| main: compat/voxyworldgenv3/mixin | 0 | 0 | 0 | 0 | 0 | 3 |
| main: core | 0 | 3 | 0 | 0 | 0 | 0 |
| main: cube | 3 | 1 | 0 | 0 | 0 | 0 |
| main: debug | 0 | 2 | 0 | 0 | 0 | 0 |
| main: gravity | 1 | 1 | 0 | 0 | 0 | 0 |
| main: loot | 0 | 1 | 0 | 0 | 0 | 0 |
| main: mixin/block | 4 | 9 | 6 | 0 | 0 | 0 |
| main: mixin/border | 1 | 1 | 2 | 0 | 0 | 0 |
| main: mixin/debug | 0 | 1 | 0 | 0 | 0 | 0 |
| main: mixin/entity | 4 | 4 | 6 | 1 | 0 | 0 |
| main: mixin/item | 3 | 3 | 0 | 0 | 0 | 0 |
| main: mixin/loot | 0 | 2 | 0 | 1 | 0 | 0 |
| main: mixin/mob | 11 | 3 | 0 | 0 | 0 | 0 |
| main: mixin/navigation | 5 | 7 | 2 | 0 | 0 | 0 |
| main: mixin/nether | 1 | 1 | 0 | 0 | 0 | 0 |
| main: mixin/network | 1 | 0 | 0 | 0 | 0 | 0 |
| main: mixin/structure | 5 | 6 | 1 | 0 | 0 | 0 |
| main: mixin/time | 0 | 3 | 1 | 2 | 0 | 0 |
| main: mixin/tracking | 3 | 2 | 0 | 0 | 0 | 0 |
| main: mixin/worldgen | 9 | 6 | 10 | 0 | 0 | 0 |
| main: network | 0 | 1 | 0 | 0 | 0 | 0 |
| main: platform | 1 | 0 | 0 | 0 | 0 | 0 |
| main: seam | 3 | 5 | 2 | 0 | 0 | 0 |
| main: time | 1 | 0 | 1 | 0 | 0 | 0 |
| main: worldgen | 3 | 4 | 4 | 0 | 0 | 0 |
| main: worldgen/structure | 5 | 4 | 3 | 0 | 0 | 0 |
| neoforge: (root) | 0 | 2 | 0 | 0 | 0 | 0 |
| neoforge: client | 1 | 1 | 0 | 0 | 0 | 0 |
| neoforge: compat/chunky/mixin | 0 | 0 | 0 | 0 | 1 | 0 |
| neoforge: mixin | 1 | 1 | 1 | 0 | 2 | 0 |
| resources | 0 | 38 | 96 | 6 | 10 | 6 |
| **Total** | **90** | **144** | **198** | **41** | **78** | **16** |

## Files

### build and docs

| File | Tag | Status | Note |
|---|---|---|---|
| `.github/ISSUE_TEMPLATE/bug.yml` | B | todo | Review. |
| `.github/ISSUE_TEMPLATE/config.yml` | B | todo | Review. |
| `.github/workflows/build.yml` | B | todo | Review. |
| `build.gradle` | B | todo | Review. |
| `common/build.gradle` | B | todo | Review. |
| `gradle.properties` | B | todo | Review. |
| `gradle/wrapper/gradle-wrapper.jar` | B | todo | Review. |
| `gradle/wrapper/gradle-wrapper.properties` | B | todo | Review. |
| `gradlew` | B | todo | Review. |
| `gradlew.bat` | B | todo | Review. |
| `neoforge/build.gradle` | B | todo | Review. |
| `settings.gradle` | B | todo | Review. |
| `.gitignore` | A | todo |  |
| `AGENTS.md` | A | todo |  |
| `CONTRIBUTING.md` | A | todo |  |
| `DESIGN.md` | A | todo |  |
| `LICENSE` | A | todo |  |
| `README.md` | A | todo |  |

### client: (root)

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/CrossingCarts.java` | C | ported | Track carts for old physics only; drop the new-behavior path. |
| `common/src/client/java/dev/cubism/client/CubeFlight.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/CubismClient.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/SeamClient.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/ClientConfig.java` | A | ported |  |
| `common/src/client/java/dev/cubism/client/SeamChunkCacheAccess.java` | A | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/SeamChunkStorageAccess.java` | A | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/SeamParticle.java` | A | ported |  |
| `common/src/client/java/dev/cubism/client/SectionLightAccess.java` | A | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/TurnableAvatarState.java` | A | ported |  |

### client: compat

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/BarrelRoll.java` | compat | ported |  |
| `common/src/client/java/dev/cubism/client/compat/XaeroSpace.java` | compat | todo |  |

### client: compat/distanthorizons

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/DhFaces.java` | compat | todo | (31 compile errors) |

### client: compat/distanthorizons/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/BlazeTerrainRendererMixin.java` | compat | todo | (10 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/BlazeVanillaFadeRendererMixin.java` | compat | todo | (4 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/CaveCullingMixin.java` | compat | todo | (4 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/CloudRenderHandlerMixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/DhShaderManagerMixin.java` | compat | todo | (target gone: ShaderManager; 2 compile errors; missing: loadShader, readAllAsString) |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/FrustumBoundsMixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/IrisDhCameraMixin.java` | compat | todo |  |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/LodQuadTreeMixin.java` | compat | todo | (15 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/LodRendererMixin.java` | compat | todo | (14 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/distanthorizons/mixin/RenderPassWrapperMixin.java` | compat | todo | (11 compile errors) |

### client: compat/entityculling

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/entityculling/EntityCullingLink.java` | compat | todo | (6 compile errors) |

### client: compat/entityculling/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/entityculling/mixin/CullTaskMixin.java` | compat | todo | (6 compile errors) |

### client: compat/flashback

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/flashback/ReplayCube.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |

### client: compat/flashback/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/flashback/mixin/ChunkMapInvoker.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/flashback/mixin/RecorderMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/flashback/mixin/ReplayServerMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |

### client: compat/iris

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/iris/CubeShaderPatch.java` | compat | todo | (33 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/FrameCrossing.java` | compat | todo | (1 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/IrisFaceUniforms.java` | compat | todo |  |
| `common/src/client/java/dev/cubism/client/compat/iris/IrisLink.java` | compat | todo | (13 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/IrisSkyColor.java` | compat | todo | (14 compile errors) |

### client: compat/iris/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisCelestialUniformsMixin.java` | compat | todo | (6 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisCrossingMatrixMixin.java` | compat | todo |  |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisCrossingPositionMixin.java` | compat | todo |  |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisDhRegionMixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisExtendedShaderMixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisIncludeGraphMixin.java` | compat | todo | (4 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisShaderBindingsMixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisShaderPackMixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisShadowMatricesMixin.java` | compat | todo | (4 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisShadowRenderer1117Mixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/iris/mixin/IrisShadowRendererMixin.java` | compat | todo | (2 compile errors) |

### client: compat/lambdabettergrass/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/lambdabettergrass/mixin/LBGBakedModelMixin.java` | later | todo |  |

### client: compat/sodium

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/sodium/FaceLightBlend.java` | compat | todo | (9 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/FoldedFrustum.java` | compat | todo | (8 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/SeamFaces.java` | compat | todo | (101 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/ShadeSlice.java` | compat | todo |  |
| `common/src/client/java/dev/cubism/client/compat/sodium/SodiumLink.java` | compat | todo | (4 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/TerrainShaderPatch.java` | compat | todo |  |

### client: compat/sodium/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/ChunkBuilderMeshingTaskMixin.java` | compat | todo | (4 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/ChunkTrackerMixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/DefaultChunkRendererMixin.java` | compat | todo | (11 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/LevelSliceMixin.java` | compat | todo | (6 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/RenderSectionManagerMixin.java` | compat | todo | (7 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/ShaderChunkRendererMixin.java` | compat | todo | (12 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/ShaderManagerMixin.java` | compat | todo | (target gone: ShaderManager; 2 compile errors; missing: loadShader, readAllAsString) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/SodiumWorldRendererMixin.java` | compat | todo | (52 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/ViewportAccessor.java` | compat | todo | (4 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sodium/mixin/VisibleChunkCollectorMixin.java` | compat | todo | (4 compile errors) |

### client: compat/sound_physics_remastered

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/sound_physics_remastered/SoundSeams.java` | compat | todo |  |

### client: compat/sound_physics_remastered/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/sound_physics_remastered/mixin/ClonedClientLevelMixin.java` | compat | todo | (12 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sound_physics_remastered/mixin/SoundPhysicsMixin.java` | compat | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/sound_physics_remastered/mixin/UnsafeClientLevelMixin.java` | compat | todo | (2 compile errors) |

### client: compat/voicechat/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/voicechat/mixin/AudioChannelMixin.java` | later | todo |  |

### client: compat/voxy

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/voxy/VoxyFaces.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |

### client: compat/voxy/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyBiomeGapMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyBoundStoreMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyIngestMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyLightMapHelperMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyPipelineMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyPreviousMatrixMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyReadyColumnsMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyRenderDistanceTrackerAccessor.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyRenderSystemMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxySectionManagerMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxySectionRendererMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyShaderLoaderMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/java/dev/cubism/client/compat/voxy/mixin/VoxyViewportSelectorMixin.java` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |

### client: compat/xaerominimap

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/xaerominimap/XaeroWaypoints.java` | compat | todo | (5 compile errors) |

### client: compat/xaerominimap/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/xaerominimap/mixin/EntityUtilsMixin.java` | compat | todo |  |
| `common/src/client/java/dev/cubism/client/compat/xaerominimap/mixin/WaypointTeleportMixin.java` | compat | todo | (7 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/xaerominimap/mixin/WaypointWorldRenderReaderMixin.java` | compat | todo | (10 compile errors) |
| `common/src/client/java/dev/cubism/client/compat/xaerominimap/mixin/WaypointWorldRendererMixin.java` | compat | todo | (7 compile errors) |

### client: compat/xaeroworldmap/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/compat/xaeroworldmap/mixin/EntityUtilMixin.java` | later | todo |  |

### client: debug

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/debug/DebugLight.java` | B | todo | (7 compile errors) |
| `common/src/client/java/dev/cubism/client/debug/DebugTrace.java` | B | todo | (2 compile errors) |
| `common/src/client/java/dev/cubism/client/debug/LoadTraceClient.java` | B | ported |  |

### client: gui

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/gui/BlockPickerScreen.java` | C | ported | Rewrite drawing with GuiGraphics render methods. |
| `common/src/client/java/dev/cubism/client/gui/CubePreviewWidget.java` | C | ported | Rewrite 3D preview draw with PoseStack and BufferBuilder. |
| `common/src/client/java/dev/cubism/client/gui/CustomizeCubismScreen.java` | C | ported | Rewrite drawing and widget callbacks for 1.21.1 Screen. |
| `common/src/client/java/dev/cubism/client/gui/FilterList.java` | C | ported | Rebuild on 1.21.1 ObjectSelectionList. |
| `common/src/client/java/dev/cubism/client/gui/PresetScreen.java` | C | ported | Rewrite drawing with GuiGraphics. |
| `common/src/client/java/dev/cubism/client/gui/BandButton.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/gui/BiomeColors.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/gui/CubeLoadingView.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/gui/CubeSettingsScreen.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/gui/IconToggle.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/gui/PresetStore.java` | A | ported |  |

### client: mixin/border

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/border/ClientLevelMixin.java` | C | dropped | mixin/border/LevelBorderMixin covers both sides. |
| `common/src/client/java/dev/cubism/client/mixin/border/WorldBorderRendererMixin.java` | C | replaced | neoforge/clientmixin/WorldBorderLevelRendererMixin draws it from LevelRenderer. |

### client: mixin/debug

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/debug/LevelLoadTrackerMixin.java` | C | todo | Debug timing only; drop, or hook LevelLoadingScreen. (target gone: LevelLoadTracker; 5 compile errors; missing: start, finish, startClientLoad, loadingPacketsReceived …) |

### client: mixin/gui

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/gui/EffectsInInventoryMixin.java` | C | ported | Hook EffectRenderingInventoryScreen.getEffectName. |
| `common/src/client/java/dev/cubism/client/mixin/gui/LevelLoadingScreenMixin.java` | C | ported | Hook LevelLoadingScreen.render and renderChunks. |
| `common/src/client/java/dev/cubism/client/mixin/gui/PresetEditorMixin.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/mixin/gui/AccessibilityOptionsScreenMixin.java` | A | ported |  |
| `common/src/client/java/dev/cubism/client/mixin/gui/CreateWorldScreenMixin.java` | A | ported | See the other `gui` files. |
| `common/src/client/java/dev/cubism/client/mixin/gui/LevelLoadingScreenAccessor.java` | A | ported |  |
| `common/src/client/java/dev/cubism/client/mixin/gui/WorldTabMixin.java` | A | ported |  |

### client: mixin/navigation

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/navigation/CompassAngleStateMixin.java` | C | ported | Hook the compass ItemProperties angle function. |
| `common/src/client/java/dev/cubism/client/mixin/navigation/DebugEntryLookingAtMixin.java` | C | ported | Edit F3 lines in DebugScreenOverlay. |
| `common/src/client/java/dev/cubism/client/mixin/navigation/DebugEntryPositionMixin.java` | C | ported | Edit F3 lines in DebugScreenOverlay. |
| `common/src/client/java/dev/cubism/client/mixin/navigation/KeyboardHandlerMixin.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/mixin/navigation/ClientSuggestionProviderMixin.java` | A | ported |  |

### client: mixin/player

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/player/AvatarRendererMixin.java` | C | ported | Hook PlayerRenderer.setupRotations. |
| `common/src/client/java/dev/cubism/client/mixin/player/CameraMixin.java` | C | ported | Hook Camera.setup; 1.21.1 has no camera render state. |
| `common/src/client/java/dev/cubism/client/mixin/player/ClientAvatarStateMixin.java` | C | ported | Cape motion fields live on Player; rotate them there. |
| `common/src/client/java/dev/cubism/client/mixin/player/ElytraAnimationStateMixin.java` | C | ported | Elytra pose is computed in the model; rotate velocity input there. |
| `common/src/client/java/dev/cubism/client/mixin/player/MinecraftMixin.java` | C | ported | See `ClientPacketListenerMixin`, `SeamClientEvents` and the picking mixins. |
| `common/src/client/java/dev/cubism/client/mixin/player/RiddenRotationMixin.java` | C | ported | Keep existing mounts; drop HappyGhast and Nautilus. |
| `common/src/client/java/dev/cubism/client/mixin/player/LocalPlayerMixin.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/mixin/player/MultiPlayerGameModeMixin.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/mixin/player/EntityPickMixin.java` | A | ported |  |
| `common/src/client/java/dev/cubism/client/mixin/player/PlayerFlightMixin.java` | A | ported |  |

### client: mixin/render

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/render/AbstractMinecartRendererMixin.java` | C | ported | Hook MinecartRenderer.render. |
| `common/src/client/java/dev/cubism/client/mixin/render/BlockEntityRenderDispatcherMixin.java` | C | ported | Hook BlockEntityRenderDispatcher.render. |
| `common/src/client/java/dev/cubism/client/mixin/render/BlockModelLighterMixin.java` | C | ported | Hook ModelBlockRenderer AO and flat paths; check NeoForge light pipeline. |
| `common/src/client/java/dev/cubism/client/mixin/render/CompileTaskMixin.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/render/EntityHitboxDebugRendererMixin.java` | C | ported | Not needed: `EntityRenderDispatcher` draws the hitbox with the turned entity. |
| `common/src/client/java/dev/cubism/client/mixin/render/EntityRenderDispatcherMixin.java` | C | ported | Shadows take the same distance as name tags. The trace of `DebugTrace` is left out. |
| `common/src/client/java/dev/cubism/client/mixin/render/EntityRendererMixin.java` | C | ported | Move state extraction logic into the render call. |
| `common/src/client/java/dev/cubism/client/mixin/render/FeatureRenderDispatcherMixin.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/render/GlCommandEncoderMixin.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/render/GlobalSettingsUniformMixin.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/render/ItemPickupParticleMixin.java` | C | ported | Hook ItemPickupParticle.render. |
| `common/src/client/java/dev/cubism/client/mixin/render/LevelExtractorAccessor.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/render/LevelExtractorMixin.java` | C | partial | The marks across the seam are in `neoforge` `LevelRendererMixin`, the crack distance in `LevelRendererMixin`, the rest in `TurnedFaces`. |
| `common/src/client/java/dev/cubism/client/mixin/render/LevelRendererMixin.java` | C | partial | The outline and the cracks of a block across a seam. The rest is in `TurnedFaces` and `CubeClouds`. |
| `common/src/client/java/dev/cubism/client/mixin/render/LivingEntityRendererMixin.java` | C | ported | Hooks the call of `setupRotations` in `LivingEntityRenderer.render`. |
| `common/src/client/java/dev/cubism/client/mixin/render/ParticleEngineMixin.java` | C | ported | Re-find in ParticleEngine.render and tick. |
| `common/src/client/java/dev/cubism/client/mixin/render/ParticleGroupAccessor.java` | C | dropped | No particle groups in 1.21.1. |
| `common/src/client/java/dev/cubism/client/mixin/render/ParticleMixin.java` | C | ported | Hook Particle light color lookup. |
| `common/src/client/java/dev/cubism/client/mixin/render/RenderSectionAccessor.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/render/RenderSectionMixin.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/render/RenderSectionRegionMixin.java` | C | ported | Hooks `RenderChunkRegion`. |
| `common/src/client/java/dev/cubism/client/mixin/render/SectionCompilerMixin.java` | C | ported | Hooks the overload of NeoForge. |
| `common/src/client/java/dev/cubism/client/mixin/render/TranslucencyPointOfViewMixin.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/render/BufferBuilderMixin.java` | A | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |

### client: mixin/sky

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/sky/AtmosphericFogEnvironmentMixin.java` | C | ported | `sky/FogRendererMixin`. |
| `common/src/client/java/dev/cubism/client/mixin/sky/CloudRendererAccessor.java` | C | ported | `CubeClouds` with the shader `cubism:clouds`. |
| `common/src/client/java/dev/cubism/client/mixin/sky/CloudRendererMixin.java` | C | ported | `CubeClouds` with the shader `cubism:clouds`. |
| `common/src/client/java/dev/cubism/client/mixin/sky/FogRendererMixin.java` | C | ported | Hook FogRenderer.setupColor and setupFog. |
| `common/src/client/java/dev/cubism/client/mixin/sky/GameRendererLightmapMixin.java` | C | ported | `sky/LightmapMixin` and `FaceLightmaps`. |
| `common/src/client/java/dev/cubism/client/mixin/sky/LightingMixin.java` | C | ported | Set 1.21.1 Lighting light directions. |
| `common/src/client/java/dev/cubism/client/mixin/sky/LightmapExtractorMixin.java` | C | ported | `sky/LightmapMixin` and `FaceLightmaps`. |
| `common/src/client/java/dev/cubism/client/mixin/sky/LightmapMixin.java` | C | ported | Replace with per-face LightTexture handling. |
| `common/src/client/java/dev/cubism/client/mixin/sky/SkyRendererMixin.java` | C | ported | Hook LevelRenderer.renderSky or DimensionSpecialEffects sky. |
| `common/src/client/java/dev/cubism/client/mixin/sky/WeatherEffectRendererMixin.java` | C | ported | Hook LevelRenderer.renderSnowAndRain. |
| `common/src/client/java/dev/cubism/client/mixin/sky/LevelRainMixin.java` | A | ported |  |

### client: mixin/sound

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/sound/RidingMinecartSoundInstanceMixin.java` | C | dropped | They serve carts of the experimental physics, which 1.21.1 does not have. |
| `common/src/client/java/dev/cubism/client/mixin/sound/MinecartSoundInstanceMixin.java` | B | dropped | They serve carts of the experimental physics, which 1.21.1 does not have. |

### client: mixin/world

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/mixin/world/ClientPacketListenerMixin.java` | C | ported | Rewrite for 1.21.1 teleport and move packets. |
| `common/src/client/java/dev/cubism/client/mixin/world/ClientChunkCacheMixin.java` | B | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/world/ClientChunkCacheStorageMixin.java` | B | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |
| `common/src/client/java/dev/cubism/client/mixin/world/ClientLevelMixin.java` | B | ported |  |
| `common/src/client/java/dev/cubism/client/mixin/world/SoundEngineMixin.java` | B | ported |  |

### client: platform

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/platform/ClientPlatform.java` | A | ported |  |

### client: render

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/client/java/dev/cubism/client/render/CubeClouds.java` | C | ported | Rewrite draw with BufferBuilder. |
| `common/src/client/java/dev/cubism/client/render/CubeShade.java` | C | ported | Recompute face shading against 1.21.1 shade values. |
| `common/src/client/java/dev/cubism/client/render/CubeSky.java` | C | ported | Rewrite on BufferBuilder and VertexBuffer. |
| `common/src/client/java/dev/cubism/client/render/CubeWeather.java` | C | ported | Rewrite inside renderSnowAndRain. |
| `common/src/client/java/dev/cubism/client/render/FaceLightmaps.java` | C | ported | One LightTexture per face. |
| `common/src/client/java/dev/cubism/client/render/PlanetView.java` | C | ported | Rewrite with VertexBuffer and a 1.21.1 ShaderInstance. |
| `common/src/client/java/dev/cubism/client/render/SeamRenderer.java` | C | partial | Replaced by new code: `TurnedFaces` and `ClientChunkCacheMixin` in `neoforge`. Not everything of upstream has a counterpart, see docs/phase7-9-progress.md. |

### fabric

| File | Tag | Status | Note |
|---|---|---|---|
| `fabric/build.gradle` | D | dropped | Fabric is removed. |
| `fabric/src/client/java/dev/cubism/client/compat/fabric_renderer_indigo/mixin/IndigoAoCalculatorMixin.java` | D | dropped | Fabric is removed. |
| `fabric/src/client/java/dev/cubism/client/compat/fabric_renderer_indigo/mixin/IndigoRendererMixin.java` | D | dropped | Fabric is removed. |
| `fabric/src/client/java/dev/cubism/fabric/client/CubismFabricClient.java` | D | dropped | Fabric is removed. |
| `fabric/src/client/java/dev/cubism/fabric/client/FabricClientPlatform.java` | D | dropped | Fabric is removed. |
| `fabric/src/client/resources/META-INF/services/dev.cubism.client.platform.ClientPlatform` | D | dropped | Fabric is removed. |
| `fabric/src/client/resources/cubism.compat.fabric_renderer_indigo.mixins.json` | D | dropped | Fabric is removed. |
| `fabric/src/main/java/dev/cubism/fabric/CubismFabric.java` | D | dropped | Fabric is removed. |
| `fabric/src/main/java/dev/cubism/fabric/FabricPlatform.java` | D | dropped | Fabric is removed. |
| `fabric/src/main/java/dev/cubism/fabric/compat/chunky/mixin/FabricWorldMixin.java` | D | dropped | Fabric is removed. |
| `fabric/src/main/resources/META-INF/services/dev.cubism.platform.Platform` | D | dropped | Fabric is removed. |
| `fabric/src/main/resources/cubism.compat.chunky.fabric.mixins.json` | D | dropped | Fabric is removed. |
| `fabric/src/main/resources/fabric.mod.json` | D | dropped | Fabric is removed. |

### main: (root)

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/CubismMod.java` | C | partial | Constants only. |

### main: border

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/border/SurfaceBorder.java` | A | done |  |

### main: compat

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/CompatMixinPlugin.java` | compat | todo |  |

### main: compat/chunky

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/chunky/CubeBorder.java` | compat | todo | (11 compile errors) |

### main: compat/chunky/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/chunky/mixin/SelectionBuilderMixin.java` | compat | todo | (19 compile errors) |

### main: compat/distanthorizons

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/distanthorizons/DhCube.java` | compat | todo |  |

### main: compat/distanthorizons/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/distanthorizons/mixin/LodDataBuilderMixin.java` | compat | todo | (28 compile errors) |
| `common/src/main/java/dev/cubism/compat/distanthorizons/mixin/RoughSurfaceDensitySamplerMixin.java` | compat | todo | (2 compile errors) |
| `common/src/main/java/dev/cubism/compat/distanthorizons/mixin/RoughSurfaceGeneratorMixin.java` | compat | todo | (17 compile errors) |
| `common/src/main/java/dev/cubism/compat/distanthorizons/mixin/WorldGenerationQueueMixin.java` | compat | todo | (11 compile errors) |

### main: compat/lithostitched/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/lithostitched/mixin/StructurePoolGeneratorMixin.java` | compat | todo | (2 compile errors) |

### main: compat/server_replay/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/server_replay/mixin/ReplayPlayerRecorderMixin.java` | later | todo |  |

### main: compat/voicechat/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/voicechat/mixin/ServerPlayerManagerMixin.java` | later | todo |  |

### main: compat/voxyworldgenv3

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/voxyworldgenv3/CubeScan.java` | later | todo |  |
| `common/src/main/java/dev/cubism/compat/voxyworldgenv3/CubeWalk.java` | later | todo | (1 compile errors) |

### main: compat/voxyworldgenv3/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/compat/voxyworldgenv3/mixin/EngineManagerMixin.java` | later | todo | (4 compile errors) |
| `common/src/main/java/dev/cubism/compat/voxyworldgenv3/mixin/TargetMixin.java` | later | todo |  |
| `common/src/main/java/dev/cubism/compat/voxyworldgenv3/mixin/TicketEngineMixin.java` | later | todo | (13 compile errors) |

### main: core

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/core/BuddingBedrockBlock.java` | B | ported |  |
| `common/src/main/java/dev/cubism/core/CoreBlocks.java` | B | ported |  |
| `common/src/main/java/dev/cubism/core/CoreCavern.java` | B | ported |  |

### main: cube

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/cube/SeamLayout.java` | B | partial | Math ported. The lookups by settings, generator and level, the land and flat fields, and the use of CubeTime.EDGE_BLEND return in Phases 5 and 9. |
| `common/src/main/java/dev/cubism/cube/CubeGravity.java` | A | ported |  |
| `common/src/main/java/dev/cubism/cube/CubePlanetMath.java` | A | ported |  |
| `common/src/main/java/dev/cubism/cube/SeamPaths.java` | A | ported |  |

### main: debug

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/debug/LoadTrace.java` | B | ported |  |
| `common/src/main/java/dev/cubism/debug/StructureAudit.java` | B | todo | Debug tool. |

### main: gravity

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/gravity/GravityLock.java` | B | ported | Effect, potions and Heavy Boots. |
| `common/src/main/java/dev/cubism/gravity/GravityEntityAccess.java` | A | ported |  |

### main: loot

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/loot/ExtraItemSources.java` | B | ported |  |

### main: mixin/block

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/block/ContainerOpenersMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/InstantNeighborUpdaterMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/RandomSpreadMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/RedstoneWireEvaluatorMixin.java` | C | dropped | No evaluator class in 1.21.1; RedstoneWireMixin does it. |
| `common/src/main/java/dev/cubism/mixin/block/RedstoneWireMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/ServerExplosionMixin.java` | C | dropped | Replaced by mixin/block/ExplosionMixin. |
| `common/src/main/java/dev/cubism/mixin/block/BlockUpdateHoldMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/CollectingNeighborUpdaterMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/CollectingShapeUpdateMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/ComparatorInputMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/FlowingFluidMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/LevelMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/LightEngineSeamMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/PistonStructureResolverMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/RailStateMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/DiodeInputMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/GameEventMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/HopperContainerMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/block/PoweredRailMixin.java` | A | ported |  |

### main: mixin/border

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/border/EntityMixin.java` | C | done |  |
| `common/src/main/java/dev/cubism/mixin/border/ServerLevelMixin.java` | C | replaced | LevelBorderMixin: 1.21.1 has one border accessor, on Level. |
| `common/src/main/java/dev/cubism/mixin/border/WorldBorderMixin.java` | B | done |  |
| `common/src/main/java/dev/cubism/mixin/border/CollisionGetterMixin.java` | A | done |  |

### main: mixin/debug

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/debug/ChunkStatusTasksMixin.java` | B | todo | (missing: buildTerrain) |

### main: mixin/entity

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/entity/AbstractBoatMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/EntityFluidInteractionMixin.java` | C | dropped | The class it hooks does not exist in 1.21.1. |
| `common/src/main/java/dev/cubism/mixin/entity/ExperienceOrbMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/LivingEntityMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/OldMinecartBehaviorMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/PlayerMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/AbstractMinecartMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/BlockCollisionsMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/EntityContactMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/EntityMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/EntityAccessor.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/EntityTickHoldMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/FallingBlockMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/ThrownTridentMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/entity/NewMinecartBehaviorMixin.java` | D | dropped | The class it hooks does not exist in 1.21.1. |

### main: mixin/item

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/item/BlockItemMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/item/BucketItemMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/item/UseOnContextMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/item/BlockPlaceContextMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/item/FireStarterItemMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/item/ItemMixin.java` | A | ported |  |

### main: mixin/loot

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/loot/VillagerMixin.java` | B | ported | (7 compile errors; signature changed: updateTrades) |
| `common/src/main/java/dev/cubism/mixin/loot/WanderingTraderMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/loot/AbstractVillagerInvoker.java` | D | dropped | DROP: replaced by NeoForge villager trade events. (2 compile errors; missing: addOffersFromTradeSet) |

### main: mixin/mob

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/mob/GroundPathNavigationMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/NaturalSpawnerMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/RangedAttackMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/BlazeAttackGoalMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/BreezeShootMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/GhastShootFireballGoalMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/LookControlMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/MobMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/MoveToTargetSinkMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/NearestLivingEntitySensorMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/PathNavigationAccessor.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/PathNavigationMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/PathNavigationRegionMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/mob/TargetSearchMixin.java` | A | ported |  |

### main: mixin/navigation

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/navigation/FillCommandMixin.java` | C | ported | Re-find FillCommand helpers; lambda names differ. |
| `common/src/main/java/dev/cubism/mixin/navigation/ForceLoadCommandMixin.java` | C | ported | Re-find ForceLoadCommand argument lambdas. |
| `common/src/main/java/dev/cubism/mixin/navigation/BlockPosArgumentMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/ChunkGeneratorDistanceMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/CloneCommandsMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/EyeOfEnderMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/FillBiomeCommandMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/LocateCommandMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/SpreadPlayersCommandMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/CloneTargetAccessor.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/CommandSourceStackMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/MapItemSavedDataMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/SpreadPlayersPositionMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/navigation/WorldCoordinatesMixin.java` | A | ported |  |

### main: mixin/nether

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/nether/NetherPortalBlockMixin.java` | B | ported | (signature changed: getPortalDestination) |
| `common/src/main/java/dev/cubism/mixin/nether/PortalForcerMixin.java` | A | ported |  |

### main: mixin/network

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/network/PlayerListMixin.java` | A | ported |  |

### main: mixin/structure

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/structure/SpreadingPlacementAccessor.java` | C | ported | Only for CubeStructureMap (Phase 9). |
| `common/src/main/java/dev/cubism/mixin/structure/ChunkGeneratorMixin.java` | B | partial | Margins and folded starts. Level setup is in mixin/worldgen/ChunkGeneratorMixin. |
| `common/src/main/java/dev/cubism/mixin/structure/ChunkGeneratorStructureStateMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/JigsawStructureMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/RandomSpreadStructurePlacementMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/StructureMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/StructureStartMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/ChunkGeneratorInvoker.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/JigsawPlacerMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/JigsawStructureAccessor.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/PoolElementStructurePieceAccessor.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/structure/StructurePieceMixin.java` | A | ported |  |

### main: mixin/time

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/time/ServerLevelMixin.java` | C | ported | Rework sleep and time on ServerLevel tickTime. |
| `common/src/main/java/dev/cubism/mixin/time/PhantomSpawnerMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/time/ServerChunkCacheMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/time/ServerPlayerMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/time/AttributeTrackSamplerAccessor.java` | D | dropped | DROP: no environment attributes; see CubeTime. (target gone: AttributeTrackSampler; 7 compile errors; missing: clock, modifier, argumentSampler) |
| `common/src/main/java/dev/cubism/mixin/time/EnvironmentAttributeSystemMixin.java` | D | dropped | DROP: apply local time through level time getters. (target gone: EnvironmentAttributeSystem; 3 compile errors; missing: addDynamicLayers) |

### main: mixin/tracking

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/tracking/ChunkMapMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/tracking/ServerGamePacketListenerImplMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/tracking/ChunkMapAccessor.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/tracking/ChunkMapTrackedEntityMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/tracking/PlayerListMixin.java` | A | ported |  |

### main: mixin/worldgen

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/mixin/worldgen/ChunkGeneratorBiomesMixin.java` | C | ported | Target ChunkGenerator.createBiomes. |
| `common/src/main/java/dev/cubism/mixin/worldgen/FeaturePlacerMixin.java` | C | dropped | Replaced by ConfiguredFeatureMixin. |
| `common/src/main/java/dev/cubism/mixin/worldgen/MaterialSystemMixin.java` | C | ported | Cosmetic: tapers hoodoos and icebergs at the wedge wall. Blocks outside the wedge are already cleared. |
| `common/src/main/java/dev/cubism/mixin/worldgen/MonsterRoomFeatureMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/MultiNoiseBiomeSourceMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/NoiseBasedChunkGeneratorMixin.java` | C | partial | Terrain and surface parts that the backport needs so far, and the ground past an edge for structures. |
| `common/src/main/java/dev/cubism/mixin/worldgen/NoiseBasedCountPlacementMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/NoiseThresholdCountPlacementMixin.java` | C | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/RandomStateMixin.java` | C | ported | Replaces the router once. |
| `common/src/main/java/dev/cubism/mixin/worldgen/StretchedAnchorMixin.java` | C | ported | No RelativeToSeaLevel anchor; adjust VerticalAnchor resolve. |
| `common/src/main/java/dev/cubism/mixin/worldgen/DedicatedServerPropertiesMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/HeightRangePlacementMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/MinecraftServerMixin.java` | B | partial | Spawn and pre-generation. Load tracing returns with the screens. |
| `common/src/main/java/dev/cubism/mixin/worldgen/NoiseStateProviderMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/RegionFileStorageMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/SpaceChunksMixin.java` | B | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/AboveBottomAnchorMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/BelowTopAnchorMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/ChunkGeneratorAccessor.java` | A | todo |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/RandomStateAccessor.java` | A | todo |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/TrapezoidHeightAccessor.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/UniformHeightAccessor.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/WorldGenRegionMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/WorldGenerationContextMixin.java` | A | ported |  |
| `common/src/main/java/dev/cubism/mixin/worldgen/WorldPresetsMixin.java` | A | ported |  |

### main: network

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/network/CubeNetworking.java` | B | partial | Seam and moving block payloads. The others return with Phases 7 to 9. |

### main: platform

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/platform/Platform.java` | A | ported |  |

### main: seam

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/seam/SeamCrossing.java` | C | ported |  |
| `common/src/main/java/dev/cubism/seam/SeamTrackingView.java` | C | ported |  |
| `common/src/main/java/dev/cubism/seam/SeamInteraction.java` | B | ported |  |
| `common/src/main/java/dev/cubism/seam/SeamLight.java` | B | ported |  |
| `common/src/main/java/dev/cubism/seam/SeamStates.java` | B | ported |  |
| `common/src/main/java/dev/cubism/seam/SeamUpdates.java` | B | ported |  |
| `common/src/main/java/dev/cubism/seam/TurnedContainer.java` | B | ported |  |
| `common/src/main/java/dev/cubism/seam/ItemAim.java` | A | ported |  |
| `common/src/main/java/dev/cubism/seam/SeamContact.java` | A | ported |  |
| `common/src/main/java/dev/cubism/seam/SpreadArea.java` | A | ported |  |

### main: time

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/time/CubeTime.java` | C | ported | Redesign: no world clocks; override day time per face. |
| `common/src/main/java/dev/cubism/time/CubeTimeLevel.java` | A | ported |  |

### main: worldgen

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/worldgen/CubeDensityFunctions.java` | C | partial | One router rewrite. Tectonic missing. |
| `common/src/main/java/dev/cubism/worldgen/CubePregen.java` | C | partial | Without the chunk states for the loading screen. |
| `common/src/main/java/dev/cubism/worldgen/FlatDensitySampler.java` | C | dropped | FlatGround node in CubeDensityFunctions. |
| `common/src/main/java/dev/cubism/worldgen/SeamDensity.java` | C | dropped | Merged into CubeDensityFunctions. |
| `common/src/main/java/dev/cubism/worldgen/CubeBiomeMap.java` | B | ported |  |
| `common/src/main/java/dev/cubism/worldgen/CubeClimate.java` | B | ported |  |
| `common/src/main/java/dev/cubism/worldgen/PlanetMap.java` | B | ported |  |
| `common/src/main/java/dev/cubism/worldgen/VanillaHeights.java` | B | ported |  |
| `common/src/main/java/dev/cubism/worldgen/CubeSettings.java` | A | ported |  |
| `common/src/main/java/dev/cubism/worldgen/FlatLayers.java` | A | ported |  |
| `common/src/main/java/dev/cubism/worldgen/SeamRandomState.java` | A | partial | Enables seams; the flat terrain is in CubeDensityFunctions. |

### main: worldgen/structure

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/java/dev/cubism/worldgen/structure/FoldedStarts.java` | C | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/LegLanding.java` | C | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/NetherComplexes.java` | C | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/CubeStructureMap.java` | B | ported | Map screens (Phase 9). |
| `common/src/main/java/dev/cubism/worldgen/structure/StructureMargins.java` | B | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/StructureVerifier.java` | B | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/WholeRooms.java` | B | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/CubeStructureSearch.java` | A | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/FeatureTransaction.java` | A | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/SeamFold.java` | A | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/StartClip.java` | A | ported |  |
| `common/src/main/java/dev/cubism/worldgen/structure/StrongholdPositions.java` | A | ported |  |

### neoforge: (root)

| File | Tag | Status | Note |
|---|---|---|---|
| `neoforge/src/main/java/dev/cubism/neoforge/CubismNeoForge.java` | B | partial | Skeleton entry point only; upstream event wiring still to port. |
| `neoforge/src/main/java/dev/cubism/neoforge/NeoForgePlatform.java` | B | ported |  |

### neoforge: client

| File | Tag | Status | Note |
|---|---|---|---|
| `neoforge/src/main/java/dev/cubism/neoforge/client/CubismNeoForgeClient.java` | B | ported | See `SeamClientEvents` and `ShaderEvents` too. |
| `neoforge/src/main/java/dev/cubism/neoforge/client/NeoForgeClientPlatform.java` | A | ported |  |

### neoforge: compat/chunky/mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `neoforge/src/main/java/dev/cubism/neoforge/compat/chunky/mixin/NeoForgeWorldMixin.java` | compat | todo | (3 compile errors) |

### neoforge: mixin

| File | Tag | Status | Note |
|---|---|---|---|
| `neoforge/src/main/java/dev/cubism/neoforge/mixin/MinecraftMixin.java` | C | ported | `SeamClientEvents` uses the login and clone events. |
| `neoforge/src/main/java/dev/cubism/neoforge/mixin/EntityMixin.java` | B | dropped | 1.21.1 has no `restituteMovementAfterCollisions`; `EntityContactMixin` covers the bounce on landing. |
| `neoforge/src/main/java/dev/cubism/neoforge/mixin/ClientPacketListenerMixin.java` | A | todo |  |
| `neoforge/src/main/java/dev/cubism/neoforge/mixin/EnhancedBlockModelLighterMixin.java` | compat | todo | (5 compile errors) |
| `neoforge/src/main/java/dev/cubism/neoforge/mixin/FullFaceCalculatorMixin.java` | compat | todo | (3 compile errors) |

### resources

| File | Tag | Status | Note |
|---|---|---|---|
| `common/src/main/resources/assets/cubism/equipment/heavy_boots.json` | C | ported | Replaced by an `ArmorMaterial` and `models/item`. |
| `common/src/main/resources/assets/cubism/items/budding_bedrock.json` | C | ported | Replaced by an `ArmorMaterial` and `models/item`. |
| `common/src/main/resources/assets/cubism/items/heavy_boots.json` | C | ported | Replaced by an `ArmorMaterial` and `models/item`. |
| `common/src/main/resources/assets/cubism/items/heavy_upgrade_smithing_template.json` | C | ported | Replaced by an `ArmorMaterial` and `models/item`. |
| `common/src/main/resources/assets/cubism/shaders/core/air.fsh` | C | ported | Rewrite as a 1.21.1 shader program. |
| `common/src/main/resources/assets/cubism/shaders/core/air.vsh` | C | ported | Rewrite as a 1.21.1 shader program. |
| `common/src/main/resources/assets/cubism/shaders/core/air_blit.fsh` | C | ported | Rewrite as a 1.21.1 shader program. |
| `common/src/main/resources/assets/cubism/shaders/core/planet.fsh` | C | ported | Rewrite as a 1.21.1 shader program. |
| `common/src/main/resources/assets/cubism/shaders/core/planet.vsh` | C | ported | Rewrite as a 1.21.1 shader program. |
| `common/src/main/resources/assets/cubism/textures/entity/equipment/humanoid/heavy_boots.png` | C | ported | Replaced by an `ArmorMaterial` and `models/item`. |
| `common/src/main/resources/assets/cubism/textures/entity/equipment/humanoid_baby/heavy_boots.png` | C | ported | Replaced by an `ArmorMaterial` and `models/item`. |
| `common/src/main/resources/assets/minecraft/shaders/core/clouds.fsh` | C | ported | `CubeClouds` with the shader `cubism:clouds`. |
| `common/src/main/resources/assets/minecraft/shaders/core/clouds.vsh` | C | ported | `CubeClouds` with the shader `cubism:clouds`. |
| `common/src/main/resources/assets/minecraft/shaders/include/sample_lightmap.glsl` | C | ported | `shaders/include/light.glsl` and `FaceLightmaps`. |
| `common/src/main/resources/data/cubism/dimension_type/cube_overworld.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/dimension_type/cube_overworld_128.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/dimension_type/cube_overworld_192.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/dimension_type/cube_overworld_256.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/dimension_type/cube_overworld_320.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/dimension_type/cube_overworld_384.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/dimension_type/cube_overworld_448.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/dimension_type/cube_overworld_512.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/recipe/brewing/lingering_potion_awkward_shulker_shell.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/lingering_potion_steadfast_redstone.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/potion_awkward_shulker_shell.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/potion_long_steadfast_gunpowder.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/potion_steadfast_gunpowder.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/potion_steadfast_redstone.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/splash_potion_awkward_shulker_shell.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/splash_potion_long_steadfast_dragon_breath.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/splash_potion_steadfast_dragon_breath.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/recipe/brewing/splash_potion_steadfast_redstone.json` | C | ported | Registered through `RegisterBrewingRecipesEvent`. |
| `common/src/main/resources/data/cubism/trade_set/armorer/heavy_upgrade_smithing_template.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/armorer/level_2.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/armorer/level_3.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/armorer/level_4.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/armorer/level_5.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/cartographer/level_3.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/cartographer/level_4.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/fisherman/level_2.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/fisherman/level_3.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/fisherman/level_5.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/librarian/level_3.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/librarian/level_4.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/wandering_trader/common.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/wandering_trader/echo_shard.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/wandering_trader/uncommon.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/trade_set/weaponsmith/level_5.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/bolt_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/coast_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/dune_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/flow_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/heavy_upgrade_smithing_template.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/host_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/raiser_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/sentry_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/shaper_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/silence_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/tide_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/vex_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/ward_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/wayfinder_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/armorer/wild_trim.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/cartographer/flow_banner_pattern.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/cartographer/guster_banner_pattern.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/fisherman/heart_of_the_sea.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/fisherman/prismarine_crystals.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/fisherman/prismarine_shard.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/fisherman/sponge.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/librarian/swift_sneak_book.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/librarian/wind_burst_book.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/angler_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/archer_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/arms_up_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/blade_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/brewer_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/burn_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/danger_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/echo_shard.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/explorer_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/friend_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/heart_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/heartbreak_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/howl_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/miner_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/mourner_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/plenty_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/prize_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/sheaf_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/shelter_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/skull_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/sniffer_egg.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/snort_pottery_sherd.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/villager_trade/weaponsmith/wind_charge.json` | C | ported | A table in `ExtraItemSources`; 1.21.1 has no trade registries. The nautilus trims do not exist there. |
| `common/src/main/resources/data/cubism/worldgen/noise_settings/seam.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/main/resources/data/cubism/worldgen/noise_settings/seam_nether.json` | C | ported | Rewrite in the 1.21.1 format. |
| `common/src/client/resources/cubism.client.mixins.json` | B | ported | Review. |
| `common/src/main/resources/META-INF/accesstransformer.cfg` | B | ported | Emptied; restore entries as code needs them. |
| `common/src/main/resources/assets/cubism/blockstates/budding_bedrock.json` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/icon.png` | B | ported |  |
| `common/src/main/resources/assets/cubism/lang/en_us.json` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/lang/fr_fr.json` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/lang/pt_br.json` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/lang/ru_ru.json` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/models/block/budding_bedrock.json` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/models/item/heavy_boots.json` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/models/item/heavy_upgrade_smithing_template.json` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/textures/block/budding_bedrock.png` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/textures/item/heavy_boots.png` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/textures/item/heavy_upgrade_smithing_template.png` | B | ported | Review. |
| `common/src/main/resources/assets/cubism/textures/mob_effect/steadfast.png` | B | ported | Review. |
| `common/src/main/resources/cubism.mixins.json` | B | partial | Lists the ported mixins. |
| `common/src/main/resources/data/cubism/recipe/heavy_boots.json` | B | ported | Review. |
| `common/src/main/resources/data/cubism/recipe/heavy_upgrade_smithing_template.json` | B | ported | Review. |
| `common/src/main/resources/data/cubism/tags/block/acts_on_any_face.json` | B | ported | Review. |
| `common/src/main/resources/data/cubism/tags/item/repairs_heavy_boots.json` | B | ported | Review. |
| `common/src/main/resources/data/cubism/worldgen/feature/core_cavern.json` | B | ported |  |
| `common/src/main/resources/data/cubism/worldgen/placed_feature/core_cavern.json` | B | ported | Review. |
| `common/src/main/resources/data/cubism/worldgen/world_preset/cube.json` | B | partial | No pre-generation or extra item sources. |
| `common/src/main/resources/data/minecraft/loot_table/entities/creeper.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/loot_table/gameplay/hero_of_the_village/mason_gift.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/loot_table/gameplay/hero_of_the_village/weaponsmith_gift.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/tags/block/blocks_wind_charge_explosions.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/tags/block/dragon_immune.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/tags/block/features_cannot_replace.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/tags/block/geode_invalid_blocks.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/tags/block/uncarvable.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/tags/block/wither_immune.json` | B | ported | Review. |
| `common/src/main/resources/data/minecraft/tags/worldgen/world_preset/normal.json` | B | ported | Review. |
| `neoforge/src/main/resources/META-INF/neoforge.mods.toml` | B | partial | Rewritten for 1.21.1; mixin configs to add back. |
| `neoforge/src/main/resources/META-INF/services/dev.cubism.client.platform.ClientPlatform` | B | ported | Review. |
| `neoforge/src/main/resources/META-INF/services/dev.cubism.platform.Platform` | B | ported |  |
| `neoforge/src/main/resources/cubism.neoforge.mixins.json` | B | todo | Review. |
| `neoforge/src/main/resources/data/cubism/neoforge/biome_modifier/core_cavern.json` | B | ported | Review. |
| `common/src/client/resources/cubism.client.compat.voicechat.mixins.json` | later | todo |  |
| `common/src/client/resources/cubism.compat.distanthorizons.client.mixins.json` | compat | todo |  |
| `common/src/client/resources/cubism.compat.entityculling.mixins.json` | compat | todo |  |
| `common/src/client/resources/cubism.compat.flashback.mixins.json` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/resources/cubism.compat.iris.mixins.json` | compat | todo |  |
| `common/src/client/resources/cubism.compat.lambdabettergrass.mixins.json` | later | todo |  |
| `common/src/client/resources/cubism.compat.sodium.mixins.json` | compat | todo |  |
| `common/src/client/resources/cubism.compat.sound_physics_remastered.mixins.json` | compat | todo |  |
| `common/src/client/resources/cubism.compat.voxy.mixins.json` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/client/resources/cubism.compat.xaerominimap.mixins.json` | compat | todo |  |
| `common/src/client/resources/cubism.compat.xaeroworldmap.mixins.json` | later | todo |  |
| `common/src/main/resources/cubism.compat.chunky.mixins.json` | compat | todo |  |
| `common/src/main/resources/cubism.compat.distanthorizons.mixins.json` | compat | todo |  |
| `common/src/main/resources/cubism.compat.lithostitched.mixins.json` | compat | todo |  |
| `common/src/main/resources/cubism.compat.server_replay.mixins.json` | later | todo |  |
| `common/src/main/resources/cubism.compat.voicechat.mixins.json` | later | todo |  |
| `common/src/main/resources/cubism.compat.voxyworldgenv3.mixins.json` | later | todo |  |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/copper_nautilus_armor.json` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/diamond_nautilus_armor.json` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/golden_nautilus_armor.json` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `common/src/main/resources/data/cubism/villager_trade/wandering_trader/iron_nautilus_armor.json` | D | dropped | Not available for NeoForge 1.21.1, or item does not exist. |
| `neoforge/src/main/resources/cubism.compat.chunky.neoforge.mixins.json` | compat | todo |  |
