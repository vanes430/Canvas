# Backports from Magnolia (`MagnoliaLLC/Canvas`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-LOPHINE.md](BACKPORTS-LOPHINE.md)  
> **Source:** [`MagnoliaLLC/Canvas`](https://github.com/MagnoliaLLC/Canvas) (`main` @ `8ae7b5e4`, GPL-3.0) · **Base:** `40dccea0` (build 957) · **Status:** IN PROGRESS (Batch 01 complete: 10 triaged)

This log tracks selective backports from `MagnoliaLLC/Canvas` executed in themed batches, starting with **Batch 01 — API Threading Guards, Diagnostics & Block Entity Sleep**.

| Outcome | Count |
|---|---:|
| Backported fixes & optimizations | 9 (builds 958–966) |
| Skipped (not applicable) | 1 (`f2f6965c`) |

---

## Batch 01 — API Threading Guards, Diagnostics & Block Entity Sleep

### Backported (9)

| Build | Magnolia | Fork | Status | Summary |
|---:|---|---|---|---|
| **958** | `6bcfb68c` | `7024df01` | `DONE` | Guard `CraftInventoryPlayer` writes by region (`TickGuard.guard`) |
| **959** | `23bb4149` | `f1d4120e` | `DONE` | Guard `CraftChunk#getHandle(ChunkStatus)` by region (`TickGuard.guard`) |
| **960** | `b1f286ce` | `d696fdb2` | `DONE` (partial) | Replace `AsyncCatcher.catchOp` with `TickGuard.guard` on `CraftPlayer` sent-chunk API (EVD hunks skipped) |
| **961** | `4a6841dc` | `0fa0c84f` | `DONE` | Remove conversation chat UOE and schedule `acceptConversationInput` onto player's region |
| **962** | `c78f1ae6` | `07a6d551` | `DONE` (adapted) | Restrict `BrewingStandBlockEntity` sleep (`canSleep()`, adapted to `ItemTags.BREWING_FUEL`) + wake hooks in `CraftBrewingStand` |
| **963** | `7f0be458` | `6b25f59b` | `DONE` | Tighten `AbstractFurnaceBlockEntity.checkSleep` to empty input/fuel + wake hooks in `CraftFurnace` |
| **964** | `4511ff5d` | `60db66d7` | `DONE` | Wake sleeping campfire via `wakeUpNow()` in `CraftCampfire.setItem` / `setCookTime` |
| **965** | `381233a4` | `d66ddec7` | `DONE` | Add `ThreadDumps` lock/plugin diagnostics to watchdog & stuck-region crash reports + `disablePlugins` hang watcher |
| **966** | `0761ee9b` | `5483655d` | `DONE` (adapted) | Reject management RPC submissions once `!this.server.isRunning()` (`MinecraftExecutorServiceImpl`) |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

### Skipped — not applicable to 26.1.2 (1)

| Magnolia | Policy | Reason |
|---|---|---|
| `f2f6965c` | Policy-a | `MapItemSavedData#tickOnCursor` / Paper#14534 absent in 26.1.2 (`tickCarriedBy` already `synchronized` + `ensureTickThread` guarded). |

<details>
<summary>Verification evidence for skipped items</summary>

- `f2f6965c`: `MapItemSavedData#tickOnCursor` and Paper#14534 map-holder rework fields (`subscribedMaps`, `inventoryMaps`, `inInventory`, `inventoryTicked`, `viewedFrames`) do not exist in 26.1.2 (grep-verified). The existing `MapItemSavedData#tickCarriedBy` at `MapItemSavedData.java:203-204` is already `synchronized` and guarded by `TickThread.ensureTickThread`.

</details>

---

## License & Attribution

All items in this log are ported under **GNU General Public License v3.0 (GPL-3.0)** from [`MagnoliaLLC/Canvas`](https://github.com/MagnoliaLLC/Canvas) (`main` @ `8ae7b5e4`).
