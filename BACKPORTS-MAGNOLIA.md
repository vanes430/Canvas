# Backports from Magnolia (`MagnoliaLLC/Canvas`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-LOPHINE.md](BACKPORTS-LOPHINE.md)  
> **Source:** [`MagnoliaLLC/Canvas`](https://github.com/MagnoliaLLC/Canvas) (`main` @ `8ae7b5e4` + post-rebase `724eb283`, GPL-3.0) · **Base:** `40dccea0` (build 957) · **Status:** Complete — Batches 01-16 complete (174 triaged: 158 backported [builds 958-976, 978-979, 981-983, 987-991, 993, 996-1006, 1007-1032, 1034-1044, 1058-1066, 1067-1075, 1076-1088, 1092, 1096-1103, 1105-1114, 1116-1125, 1128-1139, 1141-1148], 12 skipped, 2 already present/superseded, 2 deferred; latest build 1148)

This log tracks selective backports from `MagnoliaLLC/Canvas` executed in batches (01–16) and organized below into **Fixes**, **Correct Threading**, and **Optimizations**.

| Outcome | Count |
|---|---:|
| Triaged | 174 |
| Backported total (`Fixes`: 31 · `Correct Threading`: 31 · `Optimizations`: 96) | 158 (builds 958-976, 978-979, 981-983, 987-991, 993, 996-1006, 1007-1032, 1034-1044, 1058-1066, 1067-1075, 1076-1088, 1092, 1096-1103, 1105-1114, 1116-1125, 1128-1139, 1141-1148) |
| Skipped (not applicable) | 12 (`f2f6965c`, `438c056c`, `7e1a1e69`, `ab9bd77d`, `56ff9f4c`, `ad6391b0`, `ca2b7d53`, `a1bbe5da`, `0ee8711c`, `1e4349b4`, `dfb739f3`, `1d218b49`) |
| Already present / superseded | 2 (`82659102` already present in Batch 06 build 1017; `a95ab91b` superseded by `54e744b5` / build 1097) |
| Deferred | 2 (`12ae80b6`, `f4dee687`) |

> Note: Upstream 26.3 items executed alongside Batches 03–04 (builds 977, 980, 984, 985, 986, 992, 994, 995) are logged in [BACKPORTS-26.3.md](BACKPORTS-26.3.md#optimizations). Full per-commit rationale and adaptation notes live in the git commit messages (`git show <fork-hash>`).

---

## Fixes (31)

| Build | Batch | Magnolia | Fork | Status | Summary |
|---:|---:|---|---|---|---|
| **962** | 01 | `c78f1ae6` | `07a6d551` | `DONE` (adapted) | Restrict `BrewingStandBlockEntity` sleep (`canSleep()`, adapted to `ItemTags.BREWING_FUEL`) + wake hooks in `CraftBrewingStand`; fixup **1095** (`f40aa8a2`) regenerates the tracked `BrewingStandBlockEntity.java.patch` for the one-line `canSleep()` fuel-empty check correction |
| **963** | 01 | `7f0be458` | `6b25f59b` | `DONE` | Tighten `AbstractFurnaceBlockEntity.checkSleep` to empty input/fuel + wake hooks in `CraftFurnace` |
| **964** | 01 | `4511ff5d` | `60db66d7` | `DONE` | Wake sleeping campfire via `wakeUpNow()` in `CraftCampfire.setItem` / `setCookTime` |
| **965** | 01 | `381233a4` | `d66ddec7` | `DONE` | Add `ThreadDumps` lock/plugin diagnostics to watchdog & stuck-region crash reports + `disablePlugins` hang watcher |
| **967** | 02 | `d0e788bb` | `982fd9d8` | `DONE` | Fix fast orbs never merging and losing experience in `ExperienceOrb` |
| **968** | 02 | `6022b64a` | `044d7cbc` | `DONE` (adapted) | Fixup fast-orb merge scan tick gate in `ExperienceOrb.tick()` (upstream dev/26.4) |
| **991** | 04 | `828de33e` | `807b1b3f` | `DONE` | Time out configuration waiting on client (SynchronizeRegistriesTask/JoinWorldTask) after 600 ticks |
| **996** | 04 | `9e870a08` | `251b720f` | `DONE` | Deduplicate logging and disconnectAsync once per burst of out-of-order/unmatched keepalive responses |
| **1007** | 06 | `821b26af` | `0fdee916` | `DONE` | Clear temporary sword blocking and synthetic `BLOCKS_ATTACKS` in `LivingEntity.stopUsingItem`, strip it on `SwordItem` PASS fall-through |
| **1008** | 06 | `5829b968` | `91106ee4` | `DONE` | Add `SwordItem.inventoryTick` safety net removing leaked synthetic `BLOCKS_ATTACKS` (upstream dev/26.4) |
| **1009** | 06 | `5dae7f5e` | `5e68833b` | `DONE` (adapted) | Abort `startRiding` after a refused dismount and drop stale listed passengers in `Entity.baseTick` |
| **1010** | 06 | `8cddd3f7` | `6257d035` | `DONE` (adapted) | Skip `popExperience` in `Level.destroyBlock` while block states are captured |
| **1011** | 06 | `c7832ca9` | `ab135db3` | `DONE` | Snapshot block entities via `CraftBlock#getState(true)` when capturing pre-change state in `Level.setBlock` |
| **1012** | 06 | `495d8d77` | `f35f293c` | `DONE` (adapted) | Recheck removal/invulnerability/cancelled damage and notify `EnderDragonFight` for chained end crystal explosions |
| **1013** | 06 | `416c2fff` | `2b7583ca` | `DONE` (adapted) | Only recurse from a small dripleaf's upper half when the block below is its own lower half |
| **1014** | 06 | `94aad35f` | `3b8dd7be` | `DONE` | Keep disarmed tripwires static across `TripWireBlock` updates and `TripWireHookBlock` state calculation |
| **1015** | 06 | `5cae5a8f` | `7b222805` | `DONE` (adapted) | Mark item-meta block entities as not in the world; skip open/close updates for non-real barrels, chests and shulkers |
| **1022** | 07 | `70c7fc1e` | `38e8e34d` | `DONE` (adapted) | Send exact and predicate shapeless recipes through Paper's matching |
| **1023** | 07 | `59aed0a1` | `d0bbaf82` | `DONE` (adapted) | Fall back to full matching when the shapeless shortcut fails |
| **1060** | 09 | `fbadd029` | `d2b91fe3` | `DONE` | Attach random tick schedules to sections swapped into a chunk |
| **1061** | 09 | `9cc75053` | `749807cf` | `DONE` | Pick a ticking block a random tick added to its section during the loop |
| **1062** | 09 | `6fbfe2b6` | `817962ac` | `DONE` | Skip a random tick past a ticking list that shrank during the loop |
| **1064** | 09 | `d5572846` | `62db79bd` | `DONE` | Read a ticking block entity's state from its chunk again |
| **1066** | 09 | `35b93872` | `22e06d5d` | `DONE` | Compute the region tick length in double precision |
| **1074** | 10 | `e7602f11` | `64c2f51e` | `DONE` | Spawn group members in the chunk they land in (unclamp `NaturalSpawner.spawnCategoryForPosition` chunk lookup via `getChunkIfLoaded`) |
| **1075** | 10 | `a12904de` | `76cd2b5e` | `DONE` | Find a profiled region's split successor by its section (shift center chunk coords by `sectionChunkShift` before split-map lookup) |
| **1082** | 11 | `60662504` | `e8ce6572` | `DONE` | Wake a resting mob when a section around it is swapped or written directly (block-write counter moved onto `PalettedContainer`, `RestFingerprint` remembers each captured section's slot) |
| **1092** | 10 / Audit | `b10ab36b` | `98b2b7d4` | `DONE` | Return offline respawn locations without validating them — `CraftOfflinePlayer#getRespawnLocation` returns the stored respawn location directly instead of the cross-thread `findRespawnAndUseSpawnBlock` validation lookup (deep-audit backport; initially skipped policy-a) |
| **1137** | 16 | `c363ceb8` | `05822491` | `DONE` | Create the console command source when the command runs (`DedicatedServer.handleConsoleInputs` falls back to `createCommandSourceStack()` when `input.source.getLevel() == null`) |
| **1138** | 16 | `8ddc9fea` | `b8b92ebb` | `DONE` | Search treasure maps from the nearest ring, within the world border (`ChunkGenerator.findNearestMapStructure` skips rings/chunks outside `WorldBorder` unless `locateStructuresOutsideWorldBorder` is enabled) |
| **1141** | 15 | `a394a3e0` | `e6f2eb8d` | `DONE` | Keep a canceled entity track refused until the player leaves view (`ChunkMap.TrackedEntity.canvas$refusedBy` remembers canceled `PlayerTrackEntityEvent` rejections across ticks until purge, disconnect, or `removePlayer`) |

---

## Correct Threading (31)

| Build | Batch | Magnolia | Fork | Status | Summary |
|---:|---:|---|---|---|---|
| **958** | 01 | `6bcfb68c` | `7024df01` | `DONE` | Guard `CraftInventoryPlayer` writes by region (`TickGuard.guard`) |
| **959** | 01 | `23bb4149` | `f1d4120e` | `DONE` | Guard `CraftChunk#getHandle(ChunkStatus)` by region (`TickGuard.guard`) |
| **960** | 01 | `b1f286ce` | `d696fdb2` | `DONE` (partial) | Replace `AsyncCatcher.catchOp` with `TickGuard.guard` on `CraftPlayer` sent-chunk API (EVD hunks skipped) |
| **961** | 01 | `4a6841dc` | `0fa0c84f` | `DONE` | Remove conversation chat UOE and schedule `acceptConversationInput` onto player's region |
| **966** | 01 | `0761ee9b` | `5483655d` | `DONE` (adapted) | Reject management RPC submissions once `!this.server.isRunning()` (`MinecraftExecutorServiceImpl`) |
| **989** | 04 | `86647915` | `a84a87e3` | `DONE` (adapted) | Keep Connection packets in order across event-loop drains via PostedWrites / canvas$post |
| **990** | 04 | `d989d7fc` | `be830566` | `DONE` (adapted) | Switch outbound protocols via queued holder and close Netty connections without blocking |
| **997** | 05 | `d65be929` | `d327cc8b` | `DONE` | Preserve velocity on relative async teleports in CraftEntity.teleportAsync (Folia#441) |
| **998** | 05 | `e6941585` | `76ecc181` | `DONE` | Preserve entity rotation on /tp without explicit rotation in TeleportCommand |
| **999** | 05 | `69960bb5` | `b1b8e3b6` | `DONE` | Read destination rotation on its region in TeleportUtils.teleport (Folia#547) |
| **1000** | 05 | `d036ae2d` | `e49fd940` | `DONE` | Reset stored positions before placeSingleSync() in Entity.placeInAsync |
| **1001** | 05 | `e6412098` | `0a0e3c73` | `DONE` | Clear finalMovementsThisTick in Entity.resetStoredPositions() (Folia#324) |
| **1002** | 05 | `7b35a4bd` | `b607ffb0` | `DONE` (adapted) | Refuse Entity/CraftEntity.teleportAsync while entity is being placed (canvas$placing) |
| **1003** | 05 | `f751737e` | `3784575d` | `DONE` (adapted) | Defer Entity.teleportAsync 1 tick when listener redirects same-region teleport out of region |
| **1004** | 05 | `7caf3a48` | `fa283596` | `DONE` (adapted) | Defer CraftEntity.teleportAsync 1 tick when destination leaves current region |
| **1005** | 05 | `fd58534a` | `174a14f5` | `DONE` (adapted) | Fire post-teleport/portal events on placed copy, guard removed/off-thread, carry origin state |
| **1016** | 06 | `0a4d6fb6` | `7a796863` | `DONE` (adapted) | Send nearby block/level events and sounds to the region's own players via `RegionizedWorldData#getLocalPlayers()` |
| **1017** | 06 | `65034041` | `b9a358b2` | `DONE` (adapted) | Sync wolf anger from `TickRegionScheduler` world data without reading a world its region does not tick |
| **1018** | 06 | `227d2cee` | `05454b3c` | `DONE` (adapted) | Sample another world's environment attributes from a fresh `ValueSampler` copy |
| **1019** | 06 | `ac49f8d6` | `442d2ee8` | `DONE` | Abandon a goat's ram preparation once its target leaves the ticking region |
| **1020** | 06 | `c929d896` | `41a10216` | `DONE` (adapted) | Check the whole reachable area of structure, test and jigsaw block actions |
| **1021** | 07 | `8790996c` | `0322f096` | `DONE` (adapted) | Copy the recipe map on write so region threads never read a change in progress |
| **1044** | 08 | `c823a36d` | `335a0695` | `DONE` | Stop isChunkGenerated from waiting on another region |
| **1065** | 09 | `010125ab` | `f3ae4e62` | `DONE` | Keep a region's pause and sprint across merges and splits |
| **1069** | 10 | `ea749249` | `c5dfb917` | `DONE` (adapted) | Hand save tickets over when regions merge or split (`TicketHolder.propagate`/`close`, combining `SaveAllTicket.and()`) |
| **1070** | 10 | `482c70ce` | `08310b64` | `DONE` (adapted) | Fix region threading gaps in advancements, death loot, ender pearls and /spreadplayers (off-region guards, atomic `EnderPearls` compute, thread-local random) |
| **1071** | 10 | `c35aa249` | `8dd25198` | `DONE` | Skip criterion triggers for entities on another region (`EFFECTS_CHANGED`/`THROWN_ITEM_PICKED_UP_BY_PLAYER`/`CHANNELED_LIGHTNING` guards, Folia#543) |
| **1072** | 10 | `bb79d9c1` | `832b12c0` | `DONE` | Consume respawn anchor charges on the anchor's region (immediately after respawn event + re-dispatch lookup via `canvas$loadOrRunAtChunksAsync`) |
| **1073** | 10 | `c2ede208` | `b7cee5d2` | `DONE` | Drop wither roses for skulls whose wither is on another region (record victim tick on ownerless wither-skull hit, rose if dies within 100 ticks, Folia#388) |
| **1107** | 12 | `0116218d` | `18bd4027` | `DONE` (adapted) | Keep patrol, trader and cat spawns at the vanilla rate per player across regions (each spawner picks a random world player again and only acts in the region whose tick thread owns them via `TickThread.isTickThreadFor`; per-region timers and the trader's global spawn-delay data kept) |
| **1114** | 14 | `92bf3b66` | `94b63865` | `DONE` | Keep the fluid shape cache safe across regions (replace `Maps.newIdentityHashMap()` with `ConcurrentHashMap` for `FlowingFluid.shapes`) |

---

## Optimizations (96)

| Build | Batch | Magnolia | Fork | Status | Summary |
|---:|---:|---|---|---|---|
| **969** | 02 | `65457cc0` | `5663fed3` | `DONE` | Cache and reuse hopper `suckInAction` `BooleanSupplier` in `HopperBlockEntity` |
| **970** | 02 | `a92d55bc` | `b3a15a70` | `DONE` | Cache attached/source block containers in `HopperBlockEntity` (`CanvasContainerCache`) |
| **971** | 02 | `0be8550e` | `3029b320` | `DONE` (adapted) | Skip empty hopper item-entity searches section by section (`ChunkEntitySlices`/`EntityLookup`/`HopperBlockEntity`) |
| **972** | 02 | `0b507447` | `90b5db61` | `DONE` (adapted) | Filter by Item kind inside entity walk during `ItemEntity` merging and pre-check before wall raycast |
| **973** | 02 | `6a7ea067` | `efd73430` | `DONE` (adapted) | Skip `HopperBlockEntity.getEntityContainer` search via section-aware `canvas$noneOfClass(Container.class, box)` |
| **974** | 02 | `de4be2c9` | `345daaa3` | `DONE` | Skip unchanged slots early in `AbstractContainerMenu.broadcastChanges()` |
| **975** | 02 | `f5be3ae1` | `595944e8` | `DONE` | Reuse one lazy `CanvasSlotCopy` per `AbstractContainerMenu.broadcastChanges()` |
| **976** | 02 | `6e1d28a7` | `108e4547` | `DONE` | Guard `RandomizableContainerBlockEntity.getItem(0)` `unpackLootTable(null)` with `lootTable != null` |
| **978** | 03 | `46547e9c` | `1aee7054` | `DONE` | Read PoiManager village distances under StampedLock read lock without world-wide monitor (stacks on 458a3a18) |
| **979** | 03 | `3975b2f5` | `714e40c3` | `DONE` | Optimize PoiAccess.findNearestPoiRecords with BitSet + per-column PoiChunk cache (PoiManager.canvas$getPoiChunk) |
| **981** | 03 | `ca01d374` | `7f3245c6` | `DONE` (adapted) | Reuse RegionizedWorldData in ActivationRange, ClientboundUpdateAttributesPacket, NaturalSpawner, and FlowingFluid |
| **982** | 03 | `f6c8c120` | `e768388e` | `DONE` | Skip PoiCompetitorScan job-site competition while its POI chunk is unloaded |
| **983** | 03 | `e20ed341` | `30d84379` | `DONE` | Skip PoiCompetitorScan POI type lookup when no nearby villager claims the job site |
| **987** | 04 | `e9ee099c` | `940033a9` | `DONE` (adapted) | Coalesce consecutive PacketSendActions into single-task sendPackets() drain with at most one flush |
| **988** | 04 | `019b106b` | `80889597` | `DONE` | Queue non-flushed packets lazily on Netty SingleThreadEventExecutor via lazyExecute() |
| **993** | 04 | `f72d4249` | `47843e87` | `DONE` | Enable Netty FlushConsolidationHandler consolidateOutsideReads=true in ServerConnectionListener |
| **1006** | 05 | `9b796f20` | `40ab894b` | `DONE` | Only place radius-3 PORTAL destination ticket for players, player passengers, or nearby viewers |
| **1024** | 07 | `0ae4d93f` | `ccef953a` | `DONE` (adapted) | Keep the crafter recipe cache per region |
| **1025** | 07 | `2509fffa` | `dcf8ac04` | `DONE` (adapted) | Look up crafting recipes by ingredient count |
| **1026** | 07 | `25e8c198` | `0cac3676` | `DONE` | Empty the crafter recipe cache when recipes change |
| **1027** | 07 | `9991a02c` | `ddf977d5` | `DONE` | Keep more crafter recipes per region |
| **1028** | 07 | `954fa706` | `daa46d5d` | `DONE` | Skip enchantments without tick effects |
| **1029** | 07 | `82225b93` | `5aa61337` | `DONE` | Ask enchantments for tick effects before matching their slot |
| **1030** | 07 | `1874f52a` | `1fe46122` | `DONE` | Only build loot contexts for effects the enchantment has |
| **1031** | 07 | `5a3fef64` | `8345d5b7` | `DONE` | Cache an item stack's max stack size |
| **1032** | 07 | `d08a9df6` | `4f026457` | `DONE` (adapted) | Optimize `CraftItemStack#hasItemMeta` |
| **1034** | 08 | `44a093f9` | `81ad4bb4` | `DONE` | Skip saving unchanged chunks loaded from disk |
| **1035** | 08 | `ae23d36e` | `7c50f33d` | `DONE` | Mark a chunk read unchanged as saved without the region's game time |
| **1036** | 08 | `e0fceaa3` | `f8712d0b` | `DONE` | Reuse the lz4 buffers between chunk saves |
| **1037** | 08 | `d9fa7160` | `20ee081d` | `DONE` | Don't copy light data twice in light updates |
| **1038** | 08 | `e20b612e` | `dffc224e` | `DONE` | Fix and speed up light in chunk snapshots |
| **1039** | 08 | `ab227807` | `cbec6334` | `DONE` | Batch light changes per region tick |
| **1040** | 08 | `f689e4cf` | `1daccd62` | `DONE` | Skip block searches through sections that cannot hold the block |
| **1041** | 08 | `13a6fb90` | `138c48c1` | `DONE` | Remember the last full chunk each tick thread found |
| **1042** | 08 | `290705a1` | `f5fc00d9` | `DONE` | Reuse the level's palette factory |
| **1043** | 08 | `b99b57c3` | `4be93c41` | `DONE` | Read chunk section palettes without codecs |
| **1058** | 09 | `214be869` | `3fdcadde` | `DONE` | Keep scheduled ticks in buckets by trigger tick and priority |
| **1059** | 09 | `c6b15f29` | `91486845` | `DONE` | Schedule each chunk's random ticks by the pick they land on |
| **1063** | 09 | `4432e8df` | `6d216ed4` | `DONE` | Cache block entity ticker lookups and index game event listener sections |
| **1067** | 10 | `138a7575` | `93174e21` | `DONE` | Expire chunk tickets on the tick they are due via `SectionTicketExpiry` stamp swept only when due (portal tickets keep every-tick sweep) |
| **1068** | 10 | `a8af4ab9` | `3b3ab535` | `DONE` (adapted) | Leave claimed chunk ticket updates to their thread during the tick (`waitForOthers=false` in tick/poll paths) |
| **1076** | 11 | `86979180` | `f1863c38` | `DONE` | Skip unchanged frozen ticks and empty effect ticks (`activeEffects.isEmpty()` guard in `tickEffects`, no `setTicksFrozen` write when the counter is already zero) |
| **1077** | 11 | `14633a23` | `3e77c7bf` | `DONE` | Skip equipment checks while nothing held changed (`StackHolder`/`StackHolders` in-place mutation tracking; `detectEquipmentUpdates` early-return, enchantment tick effects skipped unless a held item carries one) |
| **1078** | 02 / 11 | `d8df6dc7` | `bd15e448` | `DONE` | Remember failed hopper transfers until either side changes (`TrackedStackList` version memoization in `HopperBlockEntity`; un-defers the Batch 02 entry once `14633a23` landed) |
| **1079** | 11 | `8dedd3d9` | `17fb52ae` | `DONE` | Skip repeated work in entity movement and fire checks (cache the supporting chunk in `getOnPos`, skip the speed-factor multiply without horizontal delta, evaluate `fireImmune()` only when fire is possible) |
| **1080** | 11 | `195ed968` | `847bc1c2` | `DONE` | Skip the physics of a resting item and keep a sign's update tag until it changes (rest snapshot in `ItemEntity`, cached update tag in `SignBlockEntity`) |
| **1081** | 11 | `60da45ba` | `857d5b88` | `DONE` | Skip the travel of a resting entity while nothing it rests on changed (`RestFingerprint` over per-section `canvas$changes` counters) |
| **1083** | 11 | `341d6e3c` | `be962451` | `DONE` | Keep the supporting block when it is the same block (reuse the `mainSupportingBlockPos` Optional in `Level.findSupportingBlock`) |
| **1084** | 11 | `81670151` | `d8531846` | `DONE` | Reuse recorded block effects between steps (packed position long + type bitmask in the step collector) |
| **1085** | 11 | `beeabe15` | `6da1e8ff` | `DONE` | Search for an entity's supporting block without allocating (scalar candidate tracking, `CollisionUtil.voxelShapeIntersectNoEmpty`) |
| **1086** | 11 | `f0a01b3c` | `4116c439` | `DONE` | Check the blocks an entity is inside without allocating (entity-retained `InsideBlockScan`, scalar fluid-box math, `BlockGetter#canvas$forEachBlockIn`) |
| **1087** | 11 | `d8e8928c` | `b86a4151` | `DONE` (adapted) | Figure the inside block pre-check's area without making boxes (bounds derived arithmetically from dimensions; also lands the no-effect pre-check it builds on) |
| **1088** | 11 | `9ab0115b` | `01c1480c` | `DONE` | Iterate intersected blocks without allocating (scalar bounds, reused `MutableBlockPos` cursor, lazily allocated visited set) |
| **1096** | 13 | `91e4528f` | `7f6cc881` | `DONE` | Single-map line-of-sight cache in `Sensing` (single `Int2BooleanOpenHashMap` replacing dual seen/unseen `IntSet`s) |
| **1097** | 13 | `54e744b5` | `00dc8bc7` | `DONE` | Skip tempt range player scan in `TemptGoal` when no region-local player holds tempting food (supersedes `a95ab91b`) |
| **1098** | 13 | `620ab077` | `8eebeaa2` | `DONE` | Cache `Brain` memory checks per `Behavior` using a brain-keyed identity check |
| **1099** | 13 | `256fb767` | `9d695aa1` | `DONE` | Untrack only tracked waypoints in `RegionThreadingWaypointManager` |
| **1100** | 13 | `31a7957a` | `9089d09e` | `DONE` | Allocation-free waypoint azimuth calculation in `WaypointTransmitter` (primitive `double` math instead of `Vec3` allocations) |
| **1101** | 13 | `026ebee3` | `eb567f94` | `DONE` | Registry-id attribute lookup in `Attribute`, `AttributeMap`, and `AttributeSupplier` (direct array indexing instead of `Map` lookups) |
| **1102** | 13 | `6d1671f0` | `2113c07f` | `DONE` | Cache `LivingEntity` health in a primitive field synced on `DATA_HEALTH_ID` writes |
| **1103** | 13 | `65c868ef` | `77bcc897` | `DONE` | Skip section-level neighbor danger scans in `WalkNodeEvaluator` / `PathfindingContext` when a chunk section contains no dangerous blocks |
| **1105** | 12 | `f30bc018` | `a6220e73` | `DONE` (adapted) | Count mobs for spawning from the region's loaded entities (walk `worldData.getLoadedEntities()` with cheap category/mob-cap filters first, resolve chunks on demand via `moonrise$getFullChunkIfLoaded`; keeps the 26.1.2 `getRoughBiome` spawn-cost lookup in place of upstream's `EnvironmentAttributes.NATURAL_MOB_SPAWNS`; drops `ChunkEntitySlices.getEntityArr()`) |
| **1106** | 12 | `6246db50` | `84485589` | `DONE` | Don't count entities for mob caps where nothing can spawn (precompute `mobSpawning` in `ServerChunkCache.tickChunks`; skip the `NaturalSpawner.createState` counting pass with `spawnCookie = null` when spawning is impossible) |
| **1108** | 12 | `4fc9c462` | `0189c5e3` | `DONE` | Stagger entity activation checks (each player scans nearby entities only every fourth tick offset by player id; found entities stay active until `currentTick + 3`) |
| **1109** | 12 | `87b55713` | `e6cb796e` | `DONE` | Look despawn ranges up by mob category ordinal (re-index configured per-category despawn ranges into an `EnumMap` for `Mob.checkDespawn`; port of PaperMC/Paper#12876) |
| **1110** | 12 | `96aee6f9` | `14782bc8` | `DONE` | Count mob categories by ordinal (`int[]` indexed by `MobCategory.ordinal()` replaces the `Object2IntMap<MobCategory>` in `LocalMobCapCalculator.MobCounts`) |
| **1111** | 12 | `50e433b7` | `b9c9399c` | `DONE` (adapted) | Skip spawn cost lookups no biome can answer (per-level `canvas$mayHaveSpawnCost` check guards the per-entity spawn-cost lookup in `NaturalSpawner.createState`; a lazily memoized per-type predicate stands in for upstream's absent `EnvironmentAttributes`/timeline API) |
| **1112** | 12 | `3f2033aa` | `e9c19e82` | `DONE` (adapted) | Stop the structure mob lookup at the first matching start (iterate structure-start keys and early-return on the first matching bounding box/piece via `SectionPos` + `getStartForStructure`; `NaturalSpawner.mobsAt` passes the chunk into a guarded `getMobsAt(..., LevelChunk)` overload) |
| **1113** | 12 | `3a732f8d` | `f66e513a` | `DONE` | Skip the player scan when fire spreading is disabled (`spreadRadius == 0` early-return in `ServerLevel.canSpreadFireAround` skips the `ChunkMap.anyPlayerCloseEnoughTo` distance scan) |
| **1116** | 14 | `f1faa223` | `868c40d4` | `DONE` | Read a section's palette once per collision scan (`PalettedContainer.readPalette` AT, skip empty AABB-adjusted section ranges, hoist `blocksData`/`blocksStorage` in `CollisionUtil`) |
| **1117** | 14 | `38d8c957` | `7cf3e686` | `DONE` | Cache the collision shapes of moving blocks (copy-on-write 30-slot `canvas$movedShapes` cache on `VoxelShape` and fast path in `PistonMovingBlockEntity.getCollisionShape`) |
| **1118** | 14 | `167da691` | `f60b29ef` | `DONE` | Cache retracting piston collision shapes (precomputed 18-slot `PISTON_BASE_WITH_MOVING_HEAD_SHAPES` array in `PistonMovingBlockEntity`) |
| **1119** | 14 | `7a4b62c1` | `fb157367` | `DONE` (adapted) | Read piston neighbor signals without a capture check per block (`canvas$neighborSignal` reading `ChunkStatus.FULL` directly when `!worldData.captureTreeGeneration` in `PistonBaseBlock`) |
| **1120** | 14 | `5a0adf5b` | `7af3e68b` | `DONE` | Search fluid slopes without allocating (parallel-array `SlopeDistanceNodeDeque`, `MutableBlockPos` scratch locals, and `HORIZONTAL_DIRECTIONS` array in `FlowingFluid`) |
| **1121** | 14 | `b5b9de6a` | `c92d09a9` | `DONE` | Avoid allocating a lambda per fluid hole check (`holeCache.containsKey` / `get` / `put` replacing `computeIfAbsent` in `FlowingFluid.SpreadContext`) |
| **1122** | 14 | `295b2152` | `09f9ecc0` | `DONE` | Read grass and mycelium spread light without a second chunk lookup (`StarLightInterface.isRawBrightnessAtLeast` + `SpreadingSnowyBlock` `cachedChunk` + `BuiltInRegistries.BLOCK`) |
| **1123** | 14 | `cc9d2ef3` | `e55c2376` | `DONE` | Check a neighbor update source's ownership once (`canvas$sourceOwned` byte memoization in `CollectingNeighborUpdater.MultiNeighborUpdate` with 26-block radius probe) |
| **1124** | 14 | `b4f75391` | `d4880167` | `DONE` | Count redstone torch toggles per position (`RedstoneTorchBlock.Toggles` combining `ArrayDeque` + `Long2IntOpenHashMap` across `RegionizedWorldData` and `RedstoneTorchBlock`) |
| **1125** | 14 | `43bb801f` | `a709a161` | `DONE` (adapted) | Share cached block data with physics events (`BlockStateBase.canvas$sharedBlockData()` in `Level` and `NeighborUpdater`, avoiding per-event `.clone()`; EVD-only hunk skipped) |
| **1128** | 16 | `77f95c8a` | `d2615ce6` | `DONE` | Format numbers with the root locale (`CpuInfoReport` `String.format(Locale.ROOT, ...)`, `RegionizedTpsBar` & `RegionizedRamBar` `DecimalFormatSymbols.getInstance(Locale.ROOT)`) |
| **1129** | 16 | `68439a7a` | `e7263566` | `DONE` | Convert an adventure component once for every packet it is sent in (weak-keyed Guava `CONVERTED` cache on `AdventureComponent`) |
| **1130** | 16 | `eac3d2ff` | `29eaa295` | `DONE` | Answer whether an adventure component is plain text without converting it (`AdventureComponent.tryCollapseToString()`) |
| **1131** | 16 | `0551923c` | `dc7ccb81` | `DONE` | Compare adventure components without converting them (`AdventureComponent.equals` wrapper fast path) |
| **1132** | 16 | `297170b5` | `23c5cf3c` | `DONE` | Write three- to five-byte VarInts and VarLongs in whole words (`VarInt.write` and `VarLong.write` using `writeMedium`/`writeInt` + trailing `writeByte`) |
| **1133** | 16 | `3a6103c6` | `20be96d5` | `DONE` | Copy fixed-size long arrays into heap buffers in one pass (`FriendlyByteBuf.writeFixedSizeLongArray` `VarHandle` bulk copy for big-endian heap buffers) |
| **1134** | 16 | `40939efd` | `b43063be` | `DONE` (adapted) | Keep a mob's air supply off the wire (direct `SynchedEntityData.DataItem.setValue` + `onSyncedDataUpdated` for non-`ServerPlayer` in `Entity#setAirSupply`) |
| **1135** | 16 | `6fdd48d1` | `0ffbe8c3` | `DONE` | Answer an entity's region ownership without a hash lookup (`Entity.canvas$worldData` volatile back-pointer checked in `RegionizedWorldData.hasEntity`) |
| **1136** | 16 | `dea9d203` | `3aae3a4d` | `DONE` | Build `GenericGameEvent` only when something listens (`GameEventDispatcher.post` checks `GenericGameEvent.getHandlerList().getRegisteredListeners().length != 0`) |
| **1139** | 16 | `724eb283` | `e61d43da` | `DONE` | Stop the push scan once it has what pushing reads (`ChunkEntitySlices` / `EntityLookup` / `Level.canvas$getPushableEntities` / `LivingEntity` early exit on `maxCollisions` + `maxCramming`, post-rebase `main`) |
| **1142** | 15 | `2af72072` | `894b27c1` | `DONE` (adapted) | Only clean up hidden entities for removed entities a player hid (`ViewerVisibility.hold`/`release` gating `ServerLevel` `onEntityRemove` loop; EVD hunks skipped) |
| **1143** | 15 | `84ee4f91` | `13719ac7` | `DONE` (adapted) | Skip players with nothing hidden when an entity is removed (`CraftPlayer.onEntityRemove` early-returns when `invertedVisibilityEntities.isEmpty()`; EVD hunk skipped) |
| **1144** | 15 | `64f43be0` | `1581f2a0` | `DONE` | Track a bare interaction hitbox only near the viewer's reach (`ChunkMap.TrackedEntity.updatePlayer` clamps passenger-less `Interaction` `visibleRange` to `entityInteractionRange + width + 16.0`) |
| **1145** | 15 | `1e88df68` | `1a0362bc` | `DONE` (adapted) | Hold a one-step head turn until the head stops or turns on (`ServerEntity.tick` defers `headTurn == 1` `ClientboundRotateHeadPacket` until `yHeadRot == canvas$lastSeenYHeadRot`; skipped `forceStateResync` hunk) |
| **1146** | 15 | `56adbcb2` | `72c77d28` | `DONE` (adapted) | Let a collision push wait for the next tracker update (`Entity.canvas$collisionPush` restores `needsSync` for non-players with periodic `updateInterval`) |
| **1147** | 15 | `b764cd11` | `dec470cd` | `DONE` | Build vehicle event locations only for vehicles that move (`AbstractBoat` & `AbstractMinecart` bitwise movement checks and listener guards for `VehicleUpdateEvent`/`VehicleMoveEvent`) |
| **1148** | 15 | `63d90e92` | `1ed43782` | `DONE` | Ask whether an entity is pushable once per push check (`EntitySelector.pushableBy` drops redundant `!input.isPushable()` check already covered by `canCollideWithBukkit`) |

---

## Skipped — not applicable to 26.1.2 (12)

| Magnolia | Batch | Policy | Reason |
|---|---:|---|---|
| `f2f6965c` | 01 | Policy-a | `MapItemSavedData#tickOnCursor` / Paper#14534 absent in 26.1.2 (`tickCarriedBy` already `synchronized` + `ensureTickThread` guarded). |
| `438c056c` | 03 | Policy-a | `CanvasRegionizedWorldData` class does not exist in 26.1.2. |
| `7e1a1e69` | 03 | Policy-a | `CanvasRegionizedWorldData` class does not exist in 26.1.2. |
| `ab9bd77d` | 08 | Policy-a | Reuse block id arrays when shaping fake chunks — Extended View Distance feature is absent on ver/26.1.2. |
| `56ff9f4c` | 09 | Policy-a | Fix retrogen chunk loads — 26.4 retrogen target absent on ver/26.1.2. |
| `ad6391b0` | 09 | Policy-a | Fix Restricted Command API — `CommandBox.java` absent on ver/26.1.2. |
| `ca2b7d53` | 10 | Policy-a | Load the whole stand-up area before validating respawn locations async — `getRespawnLocationAsync` API absent on ver/26.1.2. |
| `a1bbe5da` | 14 | Policy-a | Index entity fluid trackers instead of iterating them — `EntityFluidInteraction.java` already uses an O(1) `Reference2ObjectArrayMap` (`trackerByFluid`) in 26.1.2. |
| `0ee8711c` | 16 | Policy-a | Keep the fallback of object components (`AdventureCodecs.java`) — `ObjectComponent#fallback()` requires `adventure-api` 5.x; 26.1.2 pins `adventureVersion = "4.26.1"`. |
| `1e4349b4` | 15 | Policy-a | Two-phase entity tracker tick — relies on >=26.4 entity-tracker refactor (`newPairingEntities`/`newSendEntityChanges`, `NearbyPlayers` counters, `UpdateInterval` enum, `InterpolationTracker`, and 26.3 `MoveSimulationType` API, all absent in 26.1.2). |
| `dfb739f3` | 15 | Policy-a | Upstream EVD/tracker `ViewerVisibility.java` refactor — target class does not exist in 26.1.2. |
| `1d218b49` | 15 | Policy-a | `fixPassengerDesync()` / tracker passenger desync — target `fixPassengerDesync()` method is absent in 26.1.2. |

<details>
<summary>Verification evidence for skipped items</summary>

- `f2f6965c`: `MapItemSavedData#tickOnCursor` and Paper#14534 map-holder rework fields (`subscribedMaps`, `inventoryMaps`, `inInventory`, `inventoryTicked`, `viewedFrames`) do not exist in 26.1.2 (grep-verified). The existing `MapItemSavedData#tickCarriedBy` at `MapItemSavedData.java:203-204` is already `synchronized` and guarded by `TickThread.ensureTickThread`.
- `438c056c` / `7e1a1e69`: `CanvasRegionizedWorldData` does not exist in 26.1.2 — grep-verified across `canvas-server/src`, `paper-server/src`, and patches.
- `ab9bd77d`: Extended View Distance (EVD) feature is absent on ver/26.1.2 — no `0006-Extended-View-Distance.patch` or EVD fake-chunk shaping code exists to apply the block-id-array reuse to (grep-verified across the tree and patches).
- `56ff9f4c`: Fix retrogen chunk loads — the 26.4 retrogen target is absent on ver/26.1.2, so there is no applicable code to port.
- `ad6391b0`: Fix Restricted Command API — `CommandBox.java` is absent on ver/26.1.2.
- `ca2b7d53`: `getRespawnLocationAsync` is absent on ver/26.1.2 — grep-verified across the tree (no matches), so the async respawn-location validation API this commit modifies does not exist to port to. (`b10ab36b` was initially skipped for the same reason but was backported by the deep audit as build 1092 / `98b2b7d4`: `CraftOfflinePlayer#getRespawnLocation` now returns the stored location directly instead of the cross-thread validation lookup.)
- `a1bbe5da`: `EntityFluidInteraction.java` on ver/26.1.2 already stores fluid trackers in `private final Map<TagKey<Fluid>, EntityFluidInteraction.Tracker> trackerByFluid = new Reference2ObjectArrayMap<>()` with direct `trackerByFluid.get(fluid)` lookups, so there is no `fluidTrackers` list iteration to replace.
- `0ee8711c`: `canvas-api/build.gradle.kts` on ver/26.1.2 pins `adventureVersion = "4.26.1"`; `ObjectComponent#fallback()` is an `adventure-api` 5.x addition absent in 4.26.1.
- `1e4349b4`: Requires the >=26.4 two-phase entity-tracker refactor (`newPairingEntities`/`newSendEntityChanges`, `NearbyPlayers` wake/removed counters, `UpdateInterval` enum, `InterpolationTracker`, and 26.3 `MoveSimulationType`), all absent on ver/26.1.2.
- `dfb739f3`: Targets upstream EVD/tracker `ViewerVisibility.java`, which does not exist on ver/26.1.2.
- `1d218b49`: Targets `fixPassengerDesync()`, which does not exist on ver/26.1.2.

</details>

---

## Deferred (2)

| Magnolia | Batch | Status | Reason |
|---|---:|---|---|
| `12ae80b6` | 05 | `DEFERRED` | Fix world unloads hanging on plugin teleports and losing players in transit — requires 26.2+ EntityRegionTransferState / PluginTeleportAsyncState subsystem absent in 26.1.2. |
| `f4dee687` | 05 | `DEFERRED` | Keep entities moving into or out of a world safe through its unload — requires 26.2+ EntityRegionTransferState / PortalTransferState subsystem absent in 26.1.2. |

---

## License & Attribution

All items in this log are ported under **GNU General Public License v3.0 (GPL-3.0)** from [`MagnoliaLLC/Canvas`](https://github.com/MagnoliaLLC/Canvas) (`main` @ `8ae7b5e4`).
