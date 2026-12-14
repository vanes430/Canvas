# Backports from DivineMC (`BX-Team/DivineMC`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-MAGNOLIA.md](BACKPORTS-MAGNOLIA.md)  
> **Source:** [`BX-Team/DivineMC`](https://github.com/BX-Team/DivineMC) (`ver/26.3` @ `b747337`, Batch 08B) · **Base:** `e23bb404` (build 1044) · **Status:** COMPLETE (6/6 triaged: 5 backported, 1 skipped)

| Outcome | Count |
|---|---:|
| Triaged | 6 |
| Backported fixes & optimizations | 5 (builds 1045–1049) |
| Skipped (not applicable) | 1 (`0044`, policy-a) |

---

## Backported (5)

| Build | DivineMC Patch | Fork | Status | Summary |
|---:|---|---|---|---|
| **1045** | `0073` | `010ffc90` | `DONE` | Skip `AcquirePoi` scan for `PoiType.NONE` (nitwits) |
| **1046** | `0074` | `0d2af5dd` | `DONE` | Skip `AdultSensor` and `VillagerBabiesSensor` for non-babies |
| **1047** | `0056` | `a7b5020a` | `DONE` (adapted) | Align combined heightmap update call site & add `Heightmap.isOpaque()` |
| **1048** | `0019` | `3d20c8dc` | `DONE` (adapted) | Compact all-zero `PalettedContainer` storage on `read()` |
| **1049** | `0066` | `195c7768` | `DONE` (adapted) | Fix MC-73719 NoAI EnderDragon part positioning & snap packet |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

### Adaptation notes (summary)

- **1045 (`0073`):** No functional adaptation; the `poiType == PoiType.NONE` check applies verbatim after the vanilla reschedule.
- **1046 (`0074`):** No functional adaptation; both `doTick` guards apply verbatim (`!body.isBaby()` erases the respective memory and returns).
- **1047 (`0056`):** Keeps Canvas's vendored `io.canvasmc.canvas.world.chunk.CombinedHeightmapUpdate` helper instead of DivineMC's Lithium helper FQCN, which does not exist in Canvas; `Heightmap.isOpaque()` is additive.
- **1048 (`0019`):** Upstream `DivineConfig` gate dropped (class absent in Canvas; compaction is semantics-preserving and runs unconditionally). Insertion sits before `addPresetValues()`/`updateData(this.data)` so Anti-Xray presets and the Moonrise fast-palette cache stay correct.
- **1049 (`0066`):** Upstream `DivineConfig` gate dropped; 26.3 `MovementPacket`/`PositionPath` APIs mapped to 26.1.2 equivalents in `ServerEntity` (`positionPartsWithoutAi()` in `EnderDragon`, ±128-block detour snap packet for NoAI dragons).

---

## Skipped — not applicable to 26.1.2 (1)

| DivineMC Patch | Policy | Reason |
|---|---|---|
| `0044-C2ME-Limit-NBT-cache.patch` | `SKIP` policy-(a) | Limit `IOWorker.pendingWrites` NBT cache (C2ME, MIT): Moonrise I/O (`MoonriseRegionFileIO`, `ChunkMap`, `SimpleRegionStorage`, `SectionStorage`) bypasses `IOWorker.pendingWrites` at runtime, so capping that queue cannot bound the runtime chunk/entity/POI write path in 26.1.2. No code ported. |

<details>
<summary>Verification evidence for skipped items</summary>

- `0044`: In 26.1.2 the runtime chunk, entity and POI saves go through Moonrise — `MoonriseRegionFileIO.scheduleSave` / `loadDataAsync` (used from `ChunkMap`, `NewChunkHolder`/`ChunkHolderManager`) with `RegionFileStorage`/`SimpleRegionStorage`/`SectionStorage` behind `RegionDataController` — not through `IOWorker.store` / `IOWorker.pendingWrites` (`net/minecraft/world/level/chunk/storage/IOWorker.java`, an unbounded `LinkedHashMap`). Limiting `pendingWrites` would therefore be inert for the actual write path and cannot reproduce the upstream memory-spike bound. (grep-verified across `canvas-server/src/minecraft/java`.)

</details>

---

## License & Attribution

| License | Origin (via `BX-Team/DivineMC`) | Items |
|---|---|---|
| **LGPL-3.0** | Lithium (`CaffeineMC/lithium`) | `0073-lithium-nitwit_job_search.patch` (build 1045, `010ffc90`); `0074-lithium-baby_specific_sensors.patch` (build 1046, `0d2af5dd`); `0056-lithium-combined_heightmap_update.patch` (build 1047, `a7b5020a`) |
| **MIT** | C2ME (`RelativityMC/C2ME-fabric`) | `0044-C2ME-Limit-NBT-cache.patch` — **skipped** (policy-a), no code ported |
| **GPL-3.0** | ModernFix (`embeddedt/ModernFix`) | `0019-ModernFix-compact_bit_storage.patch` (build 1048, `3d20c8dc`) |
| **GPL-3.0** | BX-Team/DivineMC | `0066-Fix-MC-73719.patch` (build 1049, `195c7768`), and DivineMC (`ver/26.3` @ `b747337`) as the distribution source for all items above |

Original patch by **NONPLAYT (BX-Team)** for the five backported items; Lithium-derived optimizations additionally credit Lithium's authors (incl. `2No2Name` for the heightmap mixin behind `0056`), and `0019` is based on ModernFix's `PalettedContainerMixin` by `embeddedt`. Attribution is preserved per commit (`git show <fork-hash>`) under each item's license (LGPL-3.0 / MIT / GPL-3.0).
