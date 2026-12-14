# Backports from Canvas 26.2

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Next campaign:** [BACKPORTS-26.3.md](BACKPORTS-26.3.md)  
> **Source range:** `ver/26.1.2..ver/26.2` (284 commits) · **Base:** `abd7a65b` (build 876) · **Status:** CLOSED (49/49 triaged)

| Outcome | Count |
|---|---:|
| Backported | 32 |
| Skipped (not applicable) | 12 |
| Already present in 26.1.2 | 3 (+1 hunk) |
| Deferred | 1 pair (2 commits) |

---

## Backported fixes (32)

| Build | Upstream | Fork | Status | Summary |
|---:|---|---|---|---|
| **877** | `ebd5382f` `b8080fea` `3b777a77` `3c1f3d15` | `6c82a99e` | `DONE` | Wrap `PlayerList.reloadAdvancementData`/`reloadRecipes` loops in `scheduleOrExecute` (fixes CME kick on `/mi reload all`) |
| **878** | `14553ed3` | `8ea7aa08` | `DONE` | Add tick-thread guards to `PlayerAdvancements.award`/`revoke`; fixup **1091** (`f21660f1`) routes `CraftMagicNumbers.loadAdvancement` reload/flush through each online player's `EntityScheduler` |
| **878** | `9ad41deb` | `e3a14008` | `DONE` | Schedule breeding criterion triggers (`Animal`, `Turtle`) on love-causer's region |
| **878** | `021409f8` | `8307a5f7` | `DONE` | Schedule fox breeding criterion trigger (`FoxBreedGoal.breed`) |
| **878** | `66e84257` | `dd954440` | `DONE` | Add `ServerLevel.getLocalPlayers(selector[, max])` and use in `LightningBolt` & `EnderDragonFight` |
| **878** | `989ae18b` | `db3b096c` | `DONE` | Collect `EntitySelector` entities via predicate + manual AABB intersect (prevents cross-region AABB check failures) |
| **879** | `8aba8c2b` | `249aba58` | `DONE` | Guard `SimpleCriterionTrigger` & `ServerRecipeBook`; schedule `PLAYER_HURT_ENTITY`, `THROWN_ITEM_PICKED_UP_BY_ENTITY`, `CURED_ZOMBIE_VILLAGER` |
| **880** | `d8b03895` | `3f9903c5` | `DONE` | Disable mid-tick task execution inside `ServerChunkCache` random-tick loop (reentrancy hazard) |
| **880** | `72e34530` | `a0fb4168` | `DONE` | Gracefully skip `EnderPearls.spawn()` when target world no longer exists |
| **880** | `98102b62` | `84c1be06` | `DONE` (partial) | Guard `TamableAnimal.canTeleportTo` with `getBlockStateIfLoaded` + region AABB check (hunk A already present) |
| **880** | `29615ea1` | `d62d80a9` | `DONE` (partial) | Skip ticking connections marked `handleConnectionDisconnectOnNextTick` in `RegionizedServer` & `RegionizedWorldData` |
| **880** | `9d9403bc` | `6e320867` | `DONE` | Guard `Leashable.restoreLeashFromSave` with `isTickThreadFor` checks |
| **880** | `2b498431` | `2ef5aa8c` | `DONE` (adapted) | Fail hard with full `CrashReport` context when `PlayerList.saveAll` fails to save a player |
| **880** | `0edfd9d1` | `abdb089b` | `DONE` | Add opt-in `regionScheduler.preventExcessiveVelocityMoveOutOfRegion` guard (default `false`) |
| **881** | `d5553b6f` | `e25d2442` | `DONE` | Allow global-tick-owned `ServerPlayer` during disconnect in `Scoreboard` reset/list thread checks |
| **881** | `843d9d71` | `e3a7d4bf` | `DONE` (adapted) | Null-guard `Score` in `Scoreboard.getPlayerScoreInfo` before wrapping in `ReadOnlyScore` |
| **882** | `ddc374bb` | `3f6183fa` | `DONE` | Guard `Creaking` home-pos block entity lookups with `isTickThreadFor` |
| **882** | `11f9083d` | `1f58a0b7` | `DONE` | Filter out-of-region targets in `PathNavigation` before `EntityPathfindEvent`; fixup **1090** (`5dca7557`) ports the missing per-tick out-of-region guard in `PathNavigation.tick` |
| **882** | `df0f2ebb` | `77a52374` | `DONE` | Refresh `EnderDragonFight` players before iterating on dragon creation (#295) |
| **882** | `ed2a35d0` | `ebcebcd0` | `DONE` | Schedule `WorldShutdownThread` uncaught-error stop to global tick; mark teleport transfer fields `volatile` |
| **883** | `1771aead` | `e90946da` | `DONE` | Add opt-in `vanillaFixes.mc261810` firework below-void discard fix (default `false`) |
| **883** | `649a3c36` | `a18b4afe` | `DONE` | Include `EnderDragon` in `ServerEntity` velocity-packet filter |
| **907** | `f569db16` | `6b109c5b` | `DONE` | Switch `PlayerList.playersByName` to `ConcurrentHashMap` (#297) |
| **907** | `5f5bb692` | `b81137b4` | `DONE` | Use `buildNumber().orElse(-1)` in bStats `Metrics` patch for non-CI builds |
| **907** | `0c7cdcea` | `b902febc` | `DONE` | Fix `BiomeManager` fiddle-distance pruning bound (`maxDistance` → `minDistance`, #311) |
| **907** | `d3519838` | `b3273862` | `DONE` (partial) | Exit `FoliaWatchdogThread` cleanly on shutdown; make tick-rate fields `volatile` |
| **907** | `4ad5c341` | `392bfa9b` | `DONE` (adapted) | Route JSON-RPC executor & `saveEverything` onto region-safe threads (`SaveAllCommand.triggerSaveEverything`); fixup **1093** (`33dba367`) moves the `jsonRpcServer` tick from `DedicatedServer.tickServer` into `RegionizedServer.globalTick` |
| **917** | `4920e986` | `ced8a6f9` | `DONE` | Fix `ActivityArrayMap` `hashCode`/`equals`/iterator removal and add `@NullMarked` (#279) |
| **917** | `97d6fd44` | `900c9352` | `DONE` | Switch `LevelStorageSource.LevelDirectory.resources` to concurrent map (#272) |
| **917** | `e197fc98` | `d53016b7` | `DONE` | Use `getLocalPlayers()` in block-destroy-progress broadcast |
| **917** | `28c7ab99` | `27cfebb8` | `DONE` | Hard-throw `IllegalStateException` on async teleport during login or logout |
| **952** | `332533c7` | `384491a9` | `DONE` (adapted) | Cast `WaypointTransmitter` to `LivingEntity` (not `ServerPlayer`) in `RegionThreadingWaypointManager` |

> Full technical notes and adaptation details for each commit live in the fork commit messages (`git show <fork-hash>`).

---

## Skipped — not applicable to 26.1.2 (12)

| Upstream | Policy | Reason |
|---|---|---|
| `3d5c3d14` | Cannot occur | NPE lives in 26.2's `LockedReference` `PerWorldDistanceConfig`; 26.1.2 uses null-proof `AtomicInteger(-1)`. |
| `0d4958ba` | Already present / policy-a | `Projectile.setPos` already null-guards; `CanvasRegionizedWorldData` absent. |
| `86aa9cb1` | Policy-a | `regionTransferState` absent; 26.1.2 sets transfer fields after both prechecks. |
| `9584ea5c` | Policy-a | `enchantCommand.uncapMaxLevel` config absent in 26.1.2. |
| `54115b94` | Policy-a | `MobCapsSubCommand` absent (26.2 feature `a7d7a7b6`). |
| `3697b18a` `d64886d6` `66e05fb3` | Policy-a | `AbstractCommandExecution` absent (26.2 command restructure `f9549a2d`). |
| `41de6d49` | Cannot occur | Immediate-send path is disabled in 26.1.2 (`Connection.send`); all sends are FIFO. |
| `2e7ac271` | Policy-a | 26.2 build-file patch structure & rewritten watchdog absent. |
| `4fee475d` | Policy-a | Canvas-brand watchdog message absent (Folia base file). |
| `ecfb582a` | Policy-a | 26.2 mid-tick cursor loop absent; reentrancy addressed by `d8b03895`. |

<details>
<summary>Verification evidence for skipped items</summary>

- `3d5c3d14`: 26.1.2's `PerWorldDistanceConfig.java` uses `AtomicInteger` with `-1` sentinel — `.get()` never unboxes null.
- `0d4958ba`: `Projectile.setPos` already null-guards `getCurrentWorldData()`; `CanvasRegionizedWorldData.getCanvasWorldData()` does not exist in 26.1.2.
- `86aa9cb1`: `clearRegionTransferState`/`regionTransferState`/`transferStateLock` absent (grep-verified); `canvas$lastTeleportOrigin` etc. are written after prechecks (`Entity.java` ~4614 vs 4513/4561).
- `9584ea5c`: `EnchantCommand.java` has no Canvas config lines (grep-verified).
- `54115b94`: `MobCapsSubCommand.java` absent.
- `3697b18a` / `d64886d6` / `66e05fb3`: `AbstractCommandExecution.java` absent.
- `41de6d49`: `Connection.send` has `if (false && connected && ...)` (~line 481), forcing FIFO via `pendingActions` + `flushQueue()`.
- `2e7ac271` / `4fee475d`: 26.1.2 uses the Folia base `FoliaWatchdogThread` without 26.2's `build.gradle.kts.patch` or Canvas brand message.
- `ecfb582a`: `AffinitySchedulerThreadPool` has no `localQueue.insert(cursor)` loop (grep-verified).

</details>

---

## Already present in 26.1.2 (3 + 1 hunk)

| Upstream | Summary |
|---|---|
| `68f14c11` | `AffinitySchedulerThreadPool.notifyTasks` already uses CAS + `changed`-gated unpark. |
| `e5b85ba6` | Async objective iteration already safe (`ScoreAccess.get` synchronized, `scoresByName` `ConcurrentHashMap`, snapshot team reads). |
| `2624a2dc` | Substantive `PlayerList` wrapper already landed in build 877 (`6c82a99e`); other file was index-line noise. |
| `98102b62` (hunk A) | `maybeTeleportTo` `getChunkIfLoaded` guard already in Folia base (hunk B ported in build 880). |

---

## Deferred (1 pair, 2 commits)

- **`a008767c` + `f3209ecb` — Bossbar thread-safety:** 26.2 restructured `BossEvent` into an immutable `VanillaBossData` record inside `LockedReference` (+165 lines) and updated `CraftBossBar`. 26.1.2's baseline diverged and already carries `Sets.newConcurrentHashSet()` in `CustomBossEvent`. **Revisit if** a concrete bossbar race appears or after a rebase ≥ 26.2.

<details>
<summary>Pre-existing Canvas-team backports already on this branch before fork point (do not re-backport)</summary>

`abd7a65b` precipitation opt fixes · `f0d763aa` typo fixup · `292d3f0f` scoreboards fix · `a21b3eb3` notifyTasks optimization · `c089fbc5` (`454bf1`) · `1a0c49d3` randoms fixup · `453a372d` collisions config restoration · `02195868` FancyNPCs incompat fix.

</details>
