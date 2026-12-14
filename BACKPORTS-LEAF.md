# Backports from Leaf (`Winds-Studio/Leaf`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-MAGNOLIA.md](BACKPORTS-MAGNOLIA.md)  
> **Source:** [`Winds-Studio/Leaf`](https://github.com/Winds-Studio/Leaf) (`ver/26.2` @ `644546ba`, PR [#1002](https://github.com/Winds-Studio/Leaf/pull/1002), GPL-3.0) · **Base:** `fbdbc4d4` (build 1032) · **Status:** COMPLETE (1/1 triaged)

| Outcome | Count |
|---|---:|
| Triaged | 1 |
| Backported fixes | 1 (build 1033) |
| Skipped / deferred | — |

---

## Backported (1)

| Build | Leaf PR | Upstream | Fork | Status | Summary |
|---:|---|---|---|---|---|
| **1033** | [#1002](https://github.com/Winds-Studio/Leaf/pull/1002) | `644546ba` | `6727a037` | `DONE` (adapted) | Propagate block destruction cancellation through `LevelWriter.DestroyBlockResult`; skip `setBlock` after a cancelled destruction in end portal creation, the end platform and the end podium (Paper [#13586](https://github.com/PaperMC/Paper/issues/13586) item dupe fix) |

The patch distinguishes `CANCELLED` from `CHANGED`/`UNCHANGED` so callers no longer replace a container whose destruction was vetoed by `BlockDestroyEvent`, preventing `BlockEntity.preRemoveSideEffects`/`Containers.dropContents` from duplicating its contents when the captured-block revert restores the block data. `ItemStack` also stops enabling block-state capture for `ENDER_EYE` and `END_CRYSTAL`, avoiding a spurious `BlockMultiPlaceEvent` and its revert.

**26.1.2 adaptation:** `ItemStack` keeps the capture flags on the region's `RegionizedWorldData` (`worldData.captureBlockStates`/`captureTreeGeneration`) instead of on `Level`, preserving Folia/Canvas region-threading semantics.

> Full per-commit rationale and adaptation notes are in the git commit message (`git show 6727a037`).

---

## License & Attribution

All items in this log are ported under **GNU General Public License v3.0 (GPL-3.0)** from [`Winds-Studio/Leaf`](https://github.com/Winds-Studio/Leaf).

**Original patch by HaHaWTH <102713261+HaHaWTH@users.noreply.github.com> (Winds-Studio/Leaf, GPL-3.0).** Attribution is preserved under GPL-3.0 §7(b). Leaf PR #1002 is a `ver/26.2` backport of Leaf PR [#965](https://github.com/Winds-Studio/Leaf/pull/965), which is a workaround for Paper [#13586](https://github.com/PaperMC/Paper/issues/13586).
