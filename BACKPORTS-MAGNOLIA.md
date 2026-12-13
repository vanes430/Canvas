# Backports from Magnolia (`MagnoliaLLC/Canvas`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-LOPHINE.md](BACKPORTS-LOPHINE.md)  
> **Source:** [`MagnoliaLLC/Canvas`](https://github.com/MagnoliaLLC/Canvas) (`main` @ `8ae7b5e4`, GPL-3.0) · **Base:** `40dccea0` (build 957) · **Status:** In progress — Batches 01-03 complete (28 triaged: 24 backported [builds 958-976, 978-979, 981-983], 3 skipped, 1 deferred)

This log tracks selective backports from `MagnoliaLLC/Canvas` executed in themed batches, starting with **Batch 01 — API Threading Guards, Diagnostics & Block Entity Sleep** and continuing with **Batch 02 — Experience Orb Merging, Hopper & Item-Entity Performance, and Container Broadcast Fixes** and **Batch 03 — POI Access, Village Distance & Region World Data Reuse**.

| Outcome | Count |
|---|---:|
| Triaged | 28 |
| Backported fixes & optimizations | 24 (builds 958–976, 978–979, 981–983) |
| Skipped (not applicable) | 3 (`f2f6965c`, `438c056c`, `7e1a1e69`) |
| Deferred | 1 (`d8df6dc7`) |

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

## Batch 02 — Experience Orb Merging, Hopper & Item-Entity Performance, and Container Broadcast Fixes

### Backported (19 cumulative — 10 in Batch 02)

| Build | Magnolia | Fork | Status | Summary |
|---:|---|---|---|---|
| **967** | `d0e788bb` | `982fd9d8` | `DONE` | Fix fast orbs never merging and losing experience in `ExperienceOrb` |
| **968** | `6022b64a` | `044d7cbc` | `DONE` (adapted) | Fixup fast-orb merge scan tick gate in `ExperienceOrb.tick()` (upstream dev/26.4) |
| **969** | `65457cc0` | `5663fed3` | `DONE` | Cache and reuse hopper `suckInAction` `BooleanSupplier` in `HopperBlockEntity` |
| **970** | `a92d55bc` | `b3a15a70` | `DONE` | Cache attached/source block containers in `HopperBlockEntity` (`CanvasContainerCache`) |
| **971** | `0be8550e` | `3029b320` | `DONE` (adapted) | Skip empty hopper item-entity searches section by section (`ChunkEntitySlices`/`EntityLookup`/`HopperBlockEntity`) |
| **972** | `0b507447` | `90b5db61` | `DONE` (adapted) | Filter by Item kind inside entity walk during `ItemEntity` merging and pre-check before wall raycast |
| **973** | `6a7ea067` | `efd73430` | `DONE` (adapted) | Skip `HopperBlockEntity.getEntityContainer` search via section-aware `canvas$noneOfClass(Container.class, box)` |
| **974** | `de4be2c9` | `345daaa3` | `DONE` | Skip unchanged slots early in `AbstractContainerMenu.broadcastChanges()` |
| **975** | `f5be3ae1` | `595944e8` | `DONE` | Reuse one lazy `CanvasSlotCopy` per `AbstractContainerMenu.broadcastChanges()` |
| **976** | `6e1d28a7` | `108e4547` | `DONE` | Guard `RandomizableContainerBlockEntity.getItem(0)` `unpackLootTable(null)` with `lootTable != null` |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

### Deferred (1)

| Magnolia | Status | Reason |
|---|---|---|
| `d8df6dc7` | `DEFERRED` | Remember failed hopper transfers until either side changes — depends on `StackHolder`/`StackHolders` + `ItemStack` in-place mutation tracking from `14633a23` (Batch 11); without it, in-place `ItemStack.shrink`/`grow` mutations would leave `TrackedStackList.version` stale. |

---

## Batch 03 — POI Access, Village Distance & Region World Data Reuse

> Note: The 4 upstream 26.3 items in Batch 03 (builds 977, 980, 984, 985) are logged in [BACKPORTS-26.3.md](BACKPORTS-26.3.md#optimizations).

### Backported (24 cumulative — 5 in Batch 03)

| Build | Magnolia | Fork | Status | Summary |
|---:|---|---|---|---|
| **978** | `46547e9c` | `1aee7054` | `DONE` | Read PoiManager village distances under StampedLock read lock without world-wide monitor (stacks on 458a3a18) |
| **979** | `3975b2f5` | `714e40c3` | `DONE` | Optimize PoiAccess.findNearestPoiRecords with BitSet + per-column PoiChunk cache (PoiManager.canvas$getPoiChunk) |
| **981** | `ca01d374` | `7f3245c6` | `DONE` (adapted) | Reuse RegionizedWorldData in ActivationRange, ClientboundUpdateAttributesPacket, NaturalSpawner, and FlowingFluid |
| **982** | `f6c8c120` | `e768388e` | `DONE` | Skip PoiCompetitorScan job-site competition while its POI chunk is unloaded |
| **983** | `e20ed341` | `30d84379` | `DONE` | Skip PoiCompetitorScan POI type lookup when no nearby villager claims the job site |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

### Skipped — not applicable to 26.1.2 (3 cumulative — 2 in Batch 03)

| Magnolia | Policy | Reason |
|---|---|---|
| `438c056c` | Policy-a | `CanvasRegionizedWorldData` class does not exist in 26.1.2. |
| `7e1a1e69` | Policy-a | `CanvasRegionizedWorldData` class does not exist in 26.1.2. |

<details>
<summary>Verification evidence for skipped items</summary>

- `438c056c` / `7e1a1e69`: `CanvasRegionizedWorldData` does not exist in 26.1.2 — grep-verified across `canvas-server/src`, `paper-server/src`, and patches.

</details>

---

## License & Attribution

All items in this log are ported under **GNU General Public License v3.0 (GPL-3.0)** from [`MagnoliaLLC/Canvas`](https://github.com/MagnoliaLLC/Canvas) (`main` @ `8ae7b5e4`).
