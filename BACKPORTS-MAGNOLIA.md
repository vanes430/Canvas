# Backports from Magnolia (`MagnoliaLLC/Canvas`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-LOPHINE.md](BACKPORTS-LOPHINE.md)  
> **Source:** [`MagnoliaLLC/Canvas`](https://github.com/MagnoliaLLC/Canvas) (`main` @ `8ae7b5e4`, GPL-3.0) · **Base:** `40dccea0` (build 957) · **Status:** In progress — Batches 01-08 complete (85 triaged: 78 backported [builds 958-976, 978-979, 981-983, 987-991, 993, 996-1006, 1007-1032, 1034-1044], 4 skipped, 3 deferred)

This log tracks selective backports from `MagnoliaLLC/Canvas` executed in themed batches, starting with **Batch 01 — API Threading Guards, Diagnostics & Block Entity Sleep** and continuing with **Batch 02 — Experience Orb Merging, Hopper & Item-Entity Performance, and Container Broadcast Fixes**, **Batch 03 — POI Access, Village Distance & Region World Data Reuse**, **Batch 04 — Connection Packet Batching, Ordering & Timeouts**, **Batch 05 — Async Teleports, Rotation & Cross-Region Portal Handling**, **Batch 06 — Sword Use Cleanup, Captured Block States & Region-Scoped Gameplay Checks**, **Batch 07 — Recipes Thread-Safety, Crafter Cache & Item/Enchant Micro-Opts**, and **Batch 08 — Chunk Save/LZ4, Light Updates & Section Palette Optimizations**.

| Outcome | Count |
|---|---:|
| Triaged | 85 |
| Backported fixes & optimizations | 78 (builds 958-976, 978-979, 981-983, 987-991, 993, 996-1006, 1007-1032, 1034-1044) |
| Skipped (not applicable) | 4 (`f2f6965c`, `438c056c`, `7e1a1e69`, `ab9bd77d`) |
| Deferred | 3 (`d8df6dc7`, `12ae80b6`, `f4dee687`) |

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

## Batch 04 — Connection Packet Batching, Ordering & Timeouts

> Note: The 4 upstream 26.3 items in Batch 04 (builds 986, 992, 994, 995) are logged in [BACKPORTS-26.3.md](BACKPORTS-26.3.md#optimizations).

### Backported (31 cumulative — 7 in Batch 04)

| Build | Magnolia | Fork | Status | Summary |
|---:|---|---|---|---|
| **987** | `e9ee099c` | `940033a9` | `DONE` (adapted) | Coalesce consecutive PacketSendActions into single-task sendPackets() drain with at most one flush |
| **988** | `019b106b` | `80889597` | `DONE` | Queue non-flushed packets lazily on Netty SingleThreadEventExecutor via lazyExecute() |
| **989** | `86647915` | `a84a87e3` | `DONE` (adapted) | Keep Connection packets in order across event-loop drains via PostedWrites / canvas$post |
| **990** | `d989d7fc` | `be830566` | `DONE` (adapted) | Switch outbound protocols via queued holder and close Netty connections without blocking |
| **991** | `828de33e` | `807b1b3f` | `DONE` | Time out configuration waiting on client (SynchronizeRegistriesTask/JoinWorldTask) after 600 ticks |
| **993** | `f72d4249` | `47843e87` | `DONE` | Enable Netty FlushConsolidationHandler consolidateOutsideReads=true in ServerConnectionListener |
| **996** | `9e870a08` | `251b720f` | `DONE` | Deduplicate logging and disconnectAsync once per burst of out-of-order/unmatched keepalive responses |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

---

## Batch 05 — Async Teleports, Rotation & Cross-Region Portal Handling

### Backported (41 cumulative — 10 in Batch 05)

| Build | Magnolia | Fork | Status | Summary |
|---:|---|---|---|---|
| **997** | `d65be929` | `d327cc8b` | `DONE` | Preserve velocity on relative async teleports in CraftEntity.teleportAsync (Folia#441) |
| **998** | `e6941585` | `76ecc181` | `DONE` | Preserve entity rotation on /tp without explicit rotation in TeleportCommand |
| **999** | `69960bb5` | `b1b8e3b6` | `DONE` | Read destination rotation on its region in TeleportUtils.teleport (Folia#547) |
| **1000** | `d036ae2d` | `e49fd940` | `DONE` | Reset stored positions before placeSingleSync() in Entity.placeInAsync |
| **1001** | `e6412098` | `0a0e3c73` | `DONE` | Clear finalMovementsThisTick in Entity.resetStoredPositions() (Folia#324) |
| **1002** | `7b35a4bd` | `b607ffb0` | `DONE` (adapted) | Refuse Entity/CraftEntity.teleportAsync while entity is being placed (canvas$placing) |
| **1003** | `f751737e` | `3784575d` | `DONE` (adapted) | Defer Entity.teleportAsync 1 tick when listener redirects same-region teleport out of region |
| **1004** | `7caf3a48` | `fa283596` | `DONE` (adapted) | Defer CraftEntity.teleportAsync 1 tick when destination leaves current region |
| **1005** | `fd58534a` | `174a14f5` | `DONE` (adapted) | Fire post-teleport/portal events on placed copy, guard removed/off-thread, carry origin state |
| **1006** | `9b796f20` | `40ab894b` | `DONE` | Only place radius-3 PORTAL destination ticket for players, player passengers, or nearby viewers |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

### Deferred (3 cumulative — 2 in Batch 05)

| Magnolia | Status | Reason |
|---|---|---|
| `12ae80b6` | `DEFERRED` | Fix world unloads hanging on plugin teleports and losing players in transit — requires 26.2+ EntityRegionTransferState / PluginTeleportAsyncState subsystem absent in 26.1.2. |
| `f4dee687` | `DEFERRED` | Keep entities moving into or out of a world safe through its unload — requires 26.2+ EntityRegionTransferState / PortalTransferState subsystem absent in 26.1.2. |

---

## Batch 06 — Sword Use Cleanup, Captured Block States & Region-Scoped Gameplay Checks

### Backported (55 cumulative — 14 in Batch 06)

| Build | Magnolia | Fork | Status | Summary |
|---:|---|---|---|---|
| **1007** | `821b26af` | `0fdee916` | `DONE` | Clear temporary sword blocking and synthetic `BLOCKS_ATTACKS` in `LivingEntity.stopUsingItem`, strip it on `SwordItem` PASS fall-through |
| **1008** | `5829b968` | `91106ee4` | `DONE` | Add `SwordItem.inventoryTick` safety net removing leaked synthetic `BLOCKS_ATTACKS` (upstream dev/26.4) |
| **1009** | `5dae7f5e` | `5e68833b` | `DONE` (adapted) | Abort `startRiding` after a refused dismount and drop stale listed passengers in `Entity.baseTick` |
| **1010** | `8cddd3f7` | `6257d035` | `DONE` (adapted) | Skip `popExperience` in `Level.destroyBlock` while block states are captured |
| **1011** | `c7832ca9` | `ab135db3` | `DONE` | Snapshot block entities via `CraftBlock#getState(true)` when capturing pre-change state in `Level.setBlock` |
| **1012** | `495d8d77` | `f35f293c` | `DONE` (adapted) | Recheck removal/invulnerability/cancelled damage and notify `EnderDragonFight` for chained end crystal explosions |
| **1013** | `416c2fff` | `2b7583ca` | `DONE` (adapted) | Only recurse from a small dripleaf's upper half when the block below is its own lower half |
| **1014** | `94aad35f` | `3b8dd7be` | `DONE` | Keep disarmed tripwires static across `TripWireBlock` updates and `TripWireHookBlock` state calculation |
| **1015** | `5cae5a8f` | `7b222805` | `DONE` (adapted) | Mark item-meta block entities as not in the world; skip open/close updates for non-real barrels, chests and shulkers |
| **1016** | `0a4d6fb6` | `7a796863` | `DONE` (adapted) | Send nearby block/level events and sounds to the region's own players via `RegionizedWorldData#getLocalPlayers()` |
| **1017** | `65034041` | `b9a358b2` | `DONE` (adapted) | Sync wolf anger from `TickRegionScheduler` world data without reading a world its region does not tick |
| **1018** | `227d2cee` | `05454b3c` | `DONE` (adapted) | Sample another world's environment attributes from a fresh `ValueSampler` copy |
| **1019** | `ac49f8d6` | `442d2ee8` | `DONE` | Abandon a goat's ram preparation once its target leaves the ticking region |
| **1020** | `c929d896` | `41a10216` | `DONE` (adapted) | Check the whole reachable area of structure, test and jigsaw block actions |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

---

## Batch 07 — Recipes Thread-Safety, Crafter Cache & Item/Enchant Micro-Opts

### Backported (67 cumulative — 12 in Batch 07)

| Build | Magnolia | Fork | Status | Summary |
|---:|---|---|---|---|
| **1021** | `8790996c` | `0322f096` | `DONE` (adapted) | Copy the recipe map on write so region threads never read a change in progress |
| **1022** | `70c7fc1e` | `38e8e34d` | `DONE` (adapted) | Send exact and predicate shapeless recipes through Paper's matching |
| **1023** | `59aed0a1` | `d0bbaf82` | `DONE` (adapted) | Fall back to full matching when the shapeless shortcut fails |
| **1024** | `0ae4d93f` | `ccef953a` | `DONE` (adapted) | Keep the crafter recipe cache per region |
| **1025** | `2509fffa` | `dcf8ac04` | `DONE` (adapted) | Look up crafting recipes by ingredient count |
| **1026** | `25e8c198` | `0cac3676` | `DONE` | Empty the crafter recipe cache when recipes change |
| **1027** | `9991a02c` | `ddf977d5` | `DONE` | Keep more crafter recipes per region |
| **1028** | `954fa706` | `daa46d5d` | `DONE` | Skip enchantments without tick effects |
| **1029** | `82225b93` | `5aa61337` | `DONE` | Ask enchantments for tick effects before matching their slot |
| **1030** | `1874f52a` | `1fe46122` | `DONE` | Only build loot contexts for effects the enchantment has |
| **1031** | `5a3fef64` | `8345d5b7` | `DONE` | Cache an item stack's max stack size |
| **1032** | `d08a9df6` | `4f026457` | `DONE` (adapted) | Optimize `CraftItemStack#hasItemMeta` |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

---

## Batch 08 — Chunk Save/LZ4, Light Updates & Section Palette Optimizations

### Backported (78 cumulative — 11 in Batch 08)

| Build | Magnolia | Fork | Status | Summary |
|---:|---|---|---|---|
| **1034** | `44a093f9` | `81ad4bb4` | `DONE` | Skip saving unchanged chunks loaded from disk |
| **1035** | `ae23d36e` | `7c50f33d` | `DONE` | Mark a chunk read unchanged as saved without the region's game time |
| **1036** | `e0fceaa3` | `f8712d0b` | `DONE` | Reuse the lz4 buffers between chunk saves |
| **1037** | `d9fa7160` | `20ee081d` | `DONE` | Don't copy light data twice in light updates |
| **1038** | `e20b612e` | `dffc224e` | `DONE` | Fix and speed up light in chunk snapshots |
| **1039** | `ab227807` | `cbec6334` | `DONE` | Batch light changes per region tick |
| **1040** | `f689e4cf` | `1daccd62` | `DONE` | Skip block searches through sections that cannot hold the block |
| **1041** | `13a6fb90` | `138c48c1` | `DONE` | Remember the last full chunk each tick thread found |
| **1042** | `290705a1` | `f5fc00d9` | `DONE` | Reuse the level's palette factory |
| **1043** | `b99b57c3` | `4be93c41` | `DONE` | Read chunk section palettes without codecs |
| **1044** | `c823a36d` | `335a0695` | `DONE` | Stop isChunkGenerated from waiting on another region |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

### Skipped — not applicable to 26.1.2 (4 cumulative — 1 in Batch 08)

| Magnolia | Policy | Reason |
|---|---|---|
| `ab9bd77d` | Policy-a | Reuse block id arrays when shaping fake chunks — Extended View Distance feature is absent on ver/26.1.2. |

<details>
<summary>Verification evidence for skipped items</summary>

- `ab9bd77d`: Extended View Distance (EVD) feature is absent on ver/26.1.2 — no `0006-Extended-View-Distance.patch` or EVD fake-chunk shaping code exists to apply the block-id-array reuse to (grep-verified across the tree and patches).

</details>

---

## License & Attribution

All items in this log are ported under **GNU General Public License v3.0 (GPL-3.0)** from [`MagnoliaLLC/Canvas`](https://github.com/MagnoliaLLC/Canvas) (`main` @ `8ae7b5e4`).
