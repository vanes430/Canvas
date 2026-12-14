# Backports from Leaf (`Winds-Studio/Leaf`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-MAGNOLIA.md](BACKPORTS-MAGNOLIA.md)  
> **Source:** [`Winds-Studio/Leaf`](https://github.com/Winds-Studio/Leaf) (`ver/26.2` @ `644546ba`, PR [#1002](https://github.com/Winds-Studio/Leaf/pull/1002), GPL-3.0; Batch 08C: `ver/26.3` patches `0231`, `0176`, `0278`, `0140`, `0142`, `0205`, `0197`, `0102`) · **Base:** `fbdbc4d4` (build 1032; Batch 08C base `e372f957`, build 1049) · **Status:** COMPLETE (9/9 triaged: 1 + Batch 08C 8 backported)

| Outcome | Count |
|---|---:|
| Triaged | 9 (1 + 8 Batch 08C) |
| Backported fixes | 9 (build 1033, builds 1050–1057) |
| Skipped / deferred | — |

---

## Backported (9)

| Build | Leaf PR / Patch | Upstream | Fork | Status | Summary |
|---:|---|---|---|---|---|
| **1033** | [#1002](https://github.com/Winds-Studio/Leaf/pull/1002) | `644546ba` | `6727a037` | `DONE` (adapted) | Propagate block destruction cancellation through `LevelWriter.DestroyBlockResult`; skip `setBlock` after a cancelled destruction in end portal creation, the end platform and the end podium (Paper [#13586](https://github.com/PaperMC/Paper/issues/13586) item dupe fix) |
| **1050** | `0231` (Leaf `ver/26.3`) | Paper#13536 / Paper PR [#13537](https://github.com/PaperMC/Paper/pull/13537) | `d0c39444` | `DONE` (adapted) | Fix cancelled rooted-dirt drop dupe (Paper#13536): capture drops and only re-spawn them when the placement/fertilize event is not cancelled |
| **1051** | `0176` (Leaf `ver/26.3`) | Paper#12123 / Paper PR [#12124](https://github.com/PaperMC/Paper/pull/12124) | `8b9c4b2f` | `DONE` (adapted) | Fix cancelled projectile events consuming arrows/ammo (Paper#12123) for bows and crossbows |
| **1052** | `0278` (Leaf `ver/26.3`) | Leaf `0278-fix-skeleton-horse-trap-NPE.patch` | `3024df98` | `DONE` | Fix skeleton horse trap NPE/CME: stop mutating the goal selector during `SkeletonTrapGoal.tick` iteration |
| **1053** | `0140` (Leaf `ver/26.3`) | MC-270656 | `8ffe3316` | `DONE` (adapted) | Fix MC-270656 wind-charge fall distance: reset stale wind-charge impulse impact before fall tracking/teleports |
| **1054** | `0142` (Leaf `ver/26.3`) | MC-152094 | `395316df` | `DONE` (adapted) | Fix MC-152094 End City ship generation: place the ship at a reference-bounds-checked position toward the tower bridge origin |
| **1055** | `0205` (Leaf `ver/26.3`) | FxMorin/RailOptimization via Leaf | `72868d47` | `DONE` (adapted) | Optimized `PoweredRailBlock` logic: walk straight rail lanes once via `OptimizedPoweredRails` instead of per-rail recursive signal searches |
| **1056** | `0197` (Leaf `ver/26.3`) | Yive/Pluto via Leaf | `e5535de4` | `DONE` (adapted) | Cactus growth pre-check: test `canSurvive` for the block above before firing the grow event / placing, avoiding place-then-destroy churn in dense farms |
| **1057** | `0102` (Leaf `ver/26.3`) | MrPowerGamerBR/SparklyPaper via Leaf | `242f3189` | `DONE` (adapted) | Skip `MapItem#update()` when the held map has no `CraftMapRenderer` (custom image-map renderers), avoiding per-tick terrain sampling |

The patch distinguishes `CANCELLED` from `CHANGED`/`UNCHANGED` so callers no longer replace a container whose destruction was vetoed by `BlockDestroyEvent`, preventing `BlockEntity.preRemoveSideEffects`/`Containers.dropContents` from duplicating its contents when the captured-block revert restores the block data. `ItemStack` also stops enabling block-state capture for `ENDER_EYE` and `END_CRYSTAL`, avoiding a spurious `BlockMultiPlaceEvent` and its revert.

**26.1.2 adaptation:** `ItemStack` keeps the capture flags on the region's `RegionizedWorldData` (`worldData.captureBlockStates`/`captureTreeGeneration`) instead of on `Level`, preserving Folia/Canvas region-threading semantics.

> Full per-commit rationale and adaptation notes are in the git commit message (`git show 6727a037`).

### Batch 08C adaptation notes (summary)

- **1050 (`0231`, `d0c39444`):** Drops captured via `RegionizedWorldData` (`worldData.captureDrops`) instead of `level.captureDrops` to preserve Folia/Canvas region threading; gated on `HoeItem` only (the sole 26.1.2 block-transforming item dropping an item) because `DataComponents.BLOCK_TRANSFORMER` does not exist on 26.1.2. Captured drops are cleared in `finally` and re-spawned only when `BlockPlaceEvent`/`BlockFertilizeEvent` is not cancelled.
- **1051 (`0176`, `8b9c4b2f`):** Keeps the 1.0F uncertainty argument (no Purpur `bowProjectileOffset` on 26.1.2); `ChargedProjectiles.itemCopies()` returns `List<ItemStack>` on 26.1.2 (Stream on 26.3), so the crossbow paths use the `List` directly / an `ArrayList` copy.
- **1052 (`0278`, `3024df98`):** Applied verbatim apart from line offsets. `SkeletonHorse.setTrap` toggles `SkeletonTrapGoal.doTrap` instead of calling `goalSelector.removeGoal` mid-iteration; `canUse` short-circuits on `doTrap` and `SkeletonTrapGoal.stop()` clears `eligiblePlayers`.
- **1053 (`0140`, `8ffe3316`):** Adds `ServerPlayer.resetImpulseImpactIfNeeded` (clears the impact only for a `WIND_CHARGE` cause; unforced only while flying/fall-flying/climbing/passenger/levitating), called at the start of `trackStartFallingPosition` and after teleports. Keeps the 26.1.2 field name `currentImpulseImpactPos` and `EntityType.WIND_CHARGE`; the Leaf `MCBugFix` opt-in gate is dropped (unconditional).
- **1054 (`0142`, `395316df`):** `TOWER_BRIDGE_GENERATOR` places the ship via `addShipWithinReferenceBounds` (first position fully within `ReferenceBounds.around(origin)`, ±8 chunks, not colliding with current branch pieces; warns and falls back to the requested position otherwise); `startHouseTower` scopes `TOWER_BOUNDS` in `try`/`finally`. `org.dreeam.leaf.util.ReferenceBounds` is inlined as a private nested record in `EndCityPieces`; the Leaf `MCBugFix.mc152094` gate is dropped (unconditional).
- **1055 (`0205`, `72868d47`):** `PoweredRailBlock.updateState` delegates unconditionally to the new `io.canvasmc.canvas.world.level.block.OptimizedPoweredRails` helper; straight lanes are walked once in lane order (slope rails keep the vanilla single-rail path) and neighbour/shape updates replay far-end-first. The Leaf config gate is dropped and Purpur's `railActivationRange` is replaced with the vanilla range 8; lane reads use `TickThread.isTickThreadFor(level, pos, 25)` + `getBlockStateIfLoaded`, replayed `neighbourChanged` calls are tick-thread-checked, and Paper's `BlockRedstoneEvent` veto is preserved per flipping rail.
- **1056 (`0197`, `e5535de4`):** `CactusBlock.randomTick` unconditionally checks `canSurvive(level, pos.above())` before the grow event/placement at AGE 15; if it cannot survive it fakes vanilla breaking instead (destroy particles, drops popped at `pos.above()`, source AGE reset to 0). The Leaf `CheckSurvivalBeforeGrowth` gate (and the previous Canvas gate) is dropped; the already-present 26.1.2 chunk-lookup optimisation and the 26.1.2 `canSurvive` body are retained.
- **1057 (`0102`, `242f3189`):** `MapItem.inventoryTick` calls `update(...)` only when some renderer is exactly `org.bukkit.craftbukkit.map.CraftMapRenderer`; the Leaf `SkipMapItemDataUpdates` gate is dropped (unconditional). Keeps the 26.1.2 `inventoryTick` signature and its `synchronized(data)` Folia block.

> Full per-commit rationale and adaptation notes for Batch 08C are likewise in the git commit messages (`git show <fork-hash>`).

---

## License & Attribution

All items in this log are ported under **GNU General Public License v3.0 (GPL-3.0)** from [`Winds-Studio/Leaf`](https://github.com/Winds-Studio/Leaf). Author attribution is preserved under GPL-3.0 §7(b), per commit (`git show <fork-hash>`):

| Author (GPL-3.0 §7(b)) | Origin | Items |
|---|---|---|
| **HaHaWTH** `<102713261+HaHaWTH@users.noreply.github.com>` | Winds-Studio/Leaf (build 1033 via PR [#1002](https://github.com/Winds-Studio/Leaf/pull/1002)); Paper origin for build 1050 | Build 1033 (`6727a037`, Leaf PR #1002, a `ver/26.2` backport of Leaf PR [#965](https://github.com/Winds-Studio/Leaf/pull/965), workaround for Paper [#13586](https://github.com/PaperMC/Paper/issues/13586)); `0231` build 1050 (`d0c39444`, Paper PR [#13537](https://github.com/PaperMC/Paper/pull/13537) fixing Paper#13536); `0140` build 1053 (`8ffe3316`, MC-270656); `0142` build 1054 (`395316df`, MC-152094) |
| **Tamion** `<70228790+notTamion@users.noreply.github.com>` | Paper via Winds-Studio/Leaf | `0176` build 1051 (`8b9c4b2f`, Paper PR [#12124](https://github.com/PaperMC/Paper/pull/12124) fixing Paper#12123) |
| **hayanesuru** `<hayanesuru@outlook.jp>` | Winds-Studio/Leaf | `0278` build 1052 (`3024df98`) |
| **Dreeam** `<61569423+Dreeam-qwq@users.noreply.github.com>` / **FxMorin** (RailOptimization) | Winds-Studio/Leaf, based on `FxMorin/RailOptimization` | `0205` build 1055 (`72868d47`) |
| **Yive** `<6853318+Yive@users.noreply.github.com>` / Pluto | `Yive/Pluto` via Winds-Studio/Leaf | `0197` build 1056 (`e5535de4`) |
| **MrPowerGamerBR** `<git@mrpowergamerbr.com>` / SparklyPaper | `SparklyPower/SparklyPaper` via Winds-Studio/Leaf | `0102` build 1057 (`242f3189`) |

Winds-Studio/Leaf (`ver/26.2` @ `644546ba` for build 1033; `ver/26.3` patches for Batch 08C builds 1050–1057) is the distribution source for all items above.
