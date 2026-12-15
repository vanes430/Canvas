# Backports from Canvas 26.3 (`main`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-26.2.md](BACKPORTS-26.2.md)  
> **Source range:** `ver/26.2..main` (103 commits, merge-base `4a0ed14a`) · **Base:** `abd7a65b` (build 876) · **Status:** COMPLETE (50/50 fix slots triaged)

| Outcome | Count |
|---|---:|
| Backported fixes | 42 (builds 908–948, 951) |
| Skipped (not applicable) | 7 items (8 commits) |
| Deferred | 1 (`fd6328d3`) |
| Optimizations (separate queue) | 14 backported (builds 949, 977, 980, 984-986, 992, 994-995, 1104, 1115, 1126-1127, 1140), 0 queued |

---

## Backported fixes (42)

| Build | Upstream | Fork | Status | Summary |
|---:|---|---|---|---|
| **908** | `b9375295` | `e947cf8b` | `DONE` | Mark `TickRegions.started` `volatile` (completes `d3519838` watchdog fix) |
| **909** | `99106478` | `9c0601de` | `DONE` | Fix swapped `loadOrRunAtChunksAsync` args (`minZ, maxX` → `maxX, minZ`); fixup **1089** (`1c2d7afa`) corrects the `moonrise$areChunksLoaded` pre-check coordinate order in the `BlockPos`/radius overload |
| **910** | `0f485c1d` | `95c56e0f` | `DONE` (adapted) | Add NPE-safe thread checks to `CraftPlayer.setShoulderEntityLeft`/`Right` |
| **911** | `3969b5f7` | `b1feb69b` | `DONE` | Deduplicate `PlayerList.countConnection` and restore `>= limit` vanilla check |
| **912** | `6a5b48e9` | `faa0dfa1` | `DONE` | Schedule `WorldShutdownThread` world-list removal & callback to global tick |
| **913** | `9717e43a` | `72691e56` | `DONE` | Relist regions each pass in `CraftServer` world-unload waiter |
| **914** | `f8c39af7` | `889b831a` | `DONE` | Unload remaining entities during `WorldShutdownThread` (#378) |
| **915** | `f9398814` | `e320d9df` | `DONE` | Add/remove `TELEPORT_HOLD_TICKET` on `destination` world instead of `originWorld` |
| **916** | `2f76331c` | `4034a373` | `DONE` (adapted) | Resolve pearl owner via `findOwnerIncludingDeadPlayer` instead of stale `getOwnerRaw()` |
| **917** | `2563264d` | `3b7ba857` | `DONE` | Pre-position `EnderDragon` parts once in `aiStep()` before first use |
| **918** | `abb02f1a` | `c21397a9` | `DONE` | Increment `Raids.tick` only in `globalTick()` and mark dirty every 200 ticks |
| **919** | `85078754` | `2e5eed1a` | `DONE` (partial) | Drop redundant `List.copyOf` in `WeakConcurrentCollection.iterator()` and count dead refs in `compactIfNeeded()` |
| **920** | `5f3ba31b` | `e408b5f6` | `DONE` (partial) | Schedule `UNLOADED` inventory closes for merchant traders & viewers via `scheduleOrExecute` (InvSee safety) |
| **921** | `df823b4c` | `6c88b788` | `DONE` | Fix `VarHandle.get()` → `getVolatile()` in Folia schedulers & `RegionizedTaskQueue`; fix `getCenterSection` Z-axis sort (`x1` → `k1`) |
| **922** | `8cbdb20e` | `f1917b99` | `DONE` | Add `finishChunkSystemShutdown` so regionless worlds still close regionfile caches on shutdown |
| **923** | `7c712efc` | `2d3d3617` | `DONE` | Clear `EntityScheduler.oneTimeDelayed` on `retire()` to prevent task leaks |
| **924** | `83815476` | `9bc920db` | `DONE` | Update POI debug subscribers on resolved `serverLevel` in `GoToPotentialJobSite.stop()` |
| **925** | `d700964d` | `22417f58` | `DONE` | Make `Rotations.SKIP_VALIDATION` a `ThreadLocal<Boolean>` |
| **926** | `97ae024c` | `c512e40d` | `DONE` | Reset player position when `tickCount == 0` on teleport-accept (fixes moved-too-quickly join loop) |
| **927** | `bf0cda37` | `eac6871c` | `DONE` | Preserve `ScheduledTick` priority in `LevelChunkTicks.offsetTicks` on region merge |
| **928** | `e5a620c9` | `70f7f57a` | `DONE` | Add `isTickThreadFor` guards to `CraftPlayer` tracker unregister & show-path `seenBy` (Folia#536) |
| **929** | `2d289a0f` | `e330f9a5` | `DONE` (partial) | Add `isTickThreadFor` guards in `Warden.canTargetEntity`, `MobEffectUtil`, `LivingEntity.canAttack`, `TargetingConditions.test` |
| **930** | `546ea293` | `a50d4860` | `DONE` | Teleport pearl owner to `this.oldPosition()` instead of `this.position()` (Folia#529) |
| **931** | `230cce23` | `8309ddd8` | `DONE` (adapted) | Abort `ShulkerBullet.tick()` mid-tick if `this.handlePortal()` returns `true`; fixup **1094** (`db4579af`) ports the missing mid-tick portal abort to `AbstractArrow.stepMoveAndHit` |
| **932** | `14b91c8a` | `cb224912` | `DONE` | Enforce `isAllowedToEnterPortal` gamerule in `canvas$ensureCanPortalAsync` |
| **933** | `9767c6b8` | `e8e6f768` | `DONE` | Add `unRide(boolean)` / `ejectPassengers(boolean)` cancellation-suppression overloads |
| **934** | `4a717828` | `29bbfc33` | `DONE` | Pass `reason` parameter (not stale `this.removalReason`) to `Entity.preRemove` |
| **935** | `a5f8c4c7` | `7d8432c1` | `DONE` | Replace tick-based book/drop rate limits with `System.nanoTime()` windows |
| **936** | `a106962b` | `d7a4063c` (+`1e2c1361`) | `DONE` (partial) | Enforce `TickRegionScheduler` `[0.01, 10000]` tick-rate bounds (NaN guard in **950**); look up pearl shutdown region via `thrownEnderpearl.level()` |
| **937** | `6c44b2db` | `c75d38dc` | `DONE` | Guard `AxolotlAi` fluid lookup with `isTickThreadFor` |
| **938** | `b6c3a681` | `ae63b9c7` | `DONE` | Move `AllayAi` `isTickThreadFor` guard into `shouldDepositItemsAtLikedNoteblock` |
| **939** | `2621fedb` | `7cda3d70` | `DONE` | Route async `TheEndGatewayBlockEntity` exit update through `setExitPosition` so it marks changed |
| **940** | `2e94f36d` | `e6066355` (+`1e2c1361`) | `DONE` | Revalidate respawn anchor block & charge inside async charge-consume callback (stale `blockState` fix in **950**) |
| **941** | `b519be89` | `b9e7893e` | `DONE` | Guard `handleJigsawGenerate` and sign block-entity access with `isTickThreadFor` |
| **942** | `cffe27f8` | `091f5a12` | `DONE` | Use `Mth.floor` instead of `(int)` cast for `/spreadplayers` chunk coordinates |
| **943** | `fed5e4b1` | `2389a539` | `DONE` | Pin spark `SamplerModule` thread dumper to `RegionProfiler.STATE` runner thread (#381) |
| **944** | `7bd764a3` | `03b3a738` | `DONE` | Make `CraftPlayer.unlistedEntities` and `pluginWeakReferences` thread-safe (Folia#536) |
| **945** | `7f706c0a` | `a5848bb1` | `DONE` | Shift cloned `ScheduledTick` trigger times by `(toRedstone - fromRedstone)` and report failure on count 0 |
| **946** | `bb9abef5` | `77f80835` | `DONE` | Replace criterion-trigger `scheduleOrExecute` wrappers with strict same-region `isTickThreadFor` guards (#369) |
| **947** | `5d695174` | `e694a002` | `DONE` (adapted) | Add `ensureTickThread` guards to shoulder-entity release/get and snap getters to player position (#346) |
| **948** | `a0176e8e` | `e260bbef` | `DONE` (adapted) | Restore Moonrise `BalancedPrioritisedThreadPool.OrderedStreamGroup.Queue` field types on `ChunkTaskScheduler` (#349) |
| **951** | `681ece82` | `022bdf7f` | `DONE` | Use `this.getWorld(name)` in `CraftServer.unloadWorldAsync(String, ...)` so world names are lowercased |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

---

## Skipped — not applicable to 26.1.2 (7 items, 8 commits)

| Upstream | Policy | Reason |
|---|---|---|
| `2949565d` + `91e21cec` | Policy-a | Targets 26.2 teleport inventory-close blocks & allied-rules API absent in 26.1.2. |
| `92e2858d` | Cannot occur | 26.1.2 `LAST_SAVE_ABSENT` placeholder is already `nanoTime`-consistent. |
| `15e77434` | Policy-a | Targets 26.2 `AbstractCommandExecution` (absent in 26.1.2). |
| `82c2c551` | Policy-a | Targets 26.2 `AbstractCommandExecution` command chains (absent in 26.1.2). |
| `080f4bf9` | Policy-a | `ExplorationMapFunction` has no `claimStructureAt`; `StructureStart` already uses `tryReference()`. |
| `cc4e7611` | Undocumented revert | Reverts live Folia#388 wither-rose fix (`canvas$isDyingFromWitherRose`) with no replacement. |
| `9a313338` | Policy-a | Port LeafPile#13: `ca.spottedleaf.concurrentutil` is an external Maven jar in 26.1.2 (`ReentrantAreaLock` is not source). |

<details>
<summary>Verification evidence for skipped items</summary>

- `2949565d` + `91e21cec`: `Entity.java` has no `thisAsBukkit`/`getViewers()` loop; `ServerPlayer` teleport paths have no `closeContainer` block; allied-rules Paper API absent (grep-verified).
- `92e2858d`: 26.1.2 uses `LAST_SAVE_ABSENT` (`Long.MIN_VALUE`) with `nanoTime` writes (`PlayerList:295`, `:488`, `ServerPlayer:205`) — tick/nanoTime unit mismatch does not exist here.
- `15e77434` / `82c2c551`: `AbstractCommandExecution`, `executeOnEntity`, `onComplete`, `ExecutionCallbacks` absent (grep-verified).
- `080f4bf9`: `ExplorationMapFunction` (166 lines) has no `claimStructureAt`; `StructureStart.canBeReferenced()` already throws UOE `"Use tryReference()"`.
- `cc4e7611`: Empty commit body; porting would resurrect Folia#388 on 26.1.2's pre-fix Folia base.
- `9a313338`: `ReentrantAreaLock.java` is compiled inside the external `concurrentutil` jar; 26.1.2 also has no `features/` patch layer for `0005-LeafPile-PR-13.patch`.

</details>

---

## Deferred (1)

- **`fd6328d3` — Map-holder tracking rework (2,337 lines):** Depends on Canvas's global map autosave (*"which replaced Folia's"*), which does not exist in 26.1.2, and spans 6 core classes on a diverged baseline. **Revisit after a rebase ≥ 26.2.**

---

## Optimizations

### Backported (14)

| Build | Upstream | Fork | Status | Summary |
|---:|---|---|---|---|
| **949** | `846f94a9` | `c31e6e8c` | `DONE` | Only call `processTicketUpdates()` in `RegionizedTaskQueue.drainTasks()` when chunk or global-region chunk tasks actually ran |
| **977** | `458a3a18` | `fab8b61b` | `DONE` | Skip PoiManager village distance monitor when hasVillageUpdates is false (#372) |
| **980** | `7b701ef3` | `b46073d5` | `DONE` (adapted) | Reduce redundant RegionizedWorldData lookups and move getRandomLocalPlayer() onto RegionizedWorldData (CanvasRegionizedWorldData skipped) |
| **984** | `24034fe6` | `9c1fb25d` | `DONE` | Hoist RegionizedServer.getCurrentTick() / worldData.regionData.getCurrentTick() in ActivationRange, Entity, and PistonMovingBlockEntity |
| **985** | `c43bd4ac` | `e7c812a6` | `DONE` | Use TickThreadRunner.currentTickingWorldRegionizedData field lookup in TickThread.isTickThreadFor(Entity) |
| **986** | `958848ff` | `f5ae188b` | `DONE` | Batch consecutive Connection packet writes/flushes and defer queue processing while flushing is suspended |
| **992** | `0bfe3590` | `90f259a1` | `DONE` (adapted) | Suspend/resume flushing around TickRegions.drainOnePacket() and replace per-packet isTickThreadFor with canvas$flushSuspender |
| **994** | `1d772418` | `980f6527` | `DONE` | Iterate worldData.getLocalPlayers() directly without allocating ObjectArrayList in TickRegions.drainOnePacket() |
| **995** | `070f3a9b` | `354b41ec` | `DONE` | Send join ClientboundPlayerInfoUpdatePacket in batches of 200 entries (#364) |
| **1104** | `b679d034` | `e4cd1f23` | `DONE` | Use cheaper nearest player check for spawning (bounded region-local-player scan with spectator skip and 24-block early exit instead of per-candidate `getNearestPlayer` world scans in `NaturalSpawner.spawnCategoryForPosition`) |
| **1115** | `0d51fb8c` | `03fec4ca` | `DONE` | Optimize collision thread checks (add `TickThread.isTickThreadFor(Level, int, int, int, int, int)` buffer overload and hoist `ownsEveryChunk` / `searchingOneChunk` in `CollisionUtil`) |
| **1126** | `0b3d2978` | `cbf7ac8a` | `DONE` | Optimize Minecraft2Bukkit entity type conversion caching (hoist config read, gate lookup and `putIfAbsent` behind it, enable `cacheMinecraft2BukkitEntityTypeConversion` by default) |
| **1127** | `4f19441f` | `660bb36e` | `DONE` (adapted) | Use root locale for TPS numbers in `/tps` (`CommandServerHealth` uses `DecimalFormatSymbols.getInstance(Locale.ROOT)`) |
| **1140** | `6c907c03` | `d451e077` | `DONE` | Only copy tracked entity viewers when removing them (`ChunkMap.TrackedEntity.updatePlayers` collects `toRemove` only when players leave instead of copying `seenBy` every chunk update) |

### Remaining queue (0)

None — all 14 queued 26.3 optimizations have been backported.

<details>
<summary>Upstream, chore, and structural commits in range (not fixes)</summary>

16+ `"Update Upstream (Paper)"` commits, `1a05366b` (26.3 Update), `8f1bc5c1` (packet-processing rewrite), `7b8da22c`, `8c30aaf2`, `2a3bf65c`, `ca9238f0`, `c14b095d`, `5af07a56`, `e5eef446`, `a636063e` (annotations-only), `abfb6b92` (shutdown-task API), `b54ce4d0` (redstone option), `2aee8627` (item-lore option), `34aeaa04` (`AbstractCommandExecution` typo — absent in 26.1.2).

</details>
