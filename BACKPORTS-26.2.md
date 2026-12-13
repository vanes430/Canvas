# Backports from Canvas 26.2

Fixes backported from upstream `ver/26.2` to this fork's `ver/26.1.2` branch
(base: `abd7a65b`, Canvas 26.1.2 build 876). For the campaign overview, the
status definitions, and how the build numbers work, see the
[backports hub](BACKPORTS.md).

**Source range:** 284 commits (`ver/26.1.2..ver/26.2`). Of the 49 bug fixes
triaged in this range, 31 were backported, 13 do not apply to 26.1.2, 3 were
already present in this branch (plus one hunk of a fourth), and 2 commits
(one paired change) were deferred. The queue is closed; the deferred item
is documented at the end of this file.

## Backported fixes (31)

- `ebd5382f`+`b8080fea`+`3b777a77`+`3c1f3d15` -> `6c82a99e` -> **877** -> PlayerList.reloadAdvancementData/reloadRecipes region-threading wrapper — unwrapped loops mutated/iterated all online players' non-thread-safe advancement HashSets from a foreign region thread on runtime resource reloads (plugin re-registering Bukkit recipes -> RecipeManager.finalizeRecipeLoading -> PlayerList.reloadResources) -> ConcurrentModificationException in PlayerAdvancements.flushDirty -> Canvas kicked players (the `/mi reload all` bug — deterministic 3/3 with players online). Upstream wraps both loops in taskScheduler.scheduleOrExecute ("would kill any player that is outside the region in context").
- `14553ed3` -> `8ea7aa08` -> **878** -> PlayerAdvancements award/revoke thread checks — fail-fast guard: cross-thread award/revoke throws instead of silently corrupting the dirty sets (defense in depth for the above).
- `9ad41deb` -> `e3a14008` -> **878** -> breeding criterion triggers scheduled (Animal.spawnChildFromBreeding + TurtleBreedGoal.breed) — breeding can complete outside the love-causer's region; awardStat+BRED_ANIMALS.trigger now via scheduleOrExecute (fDamage/partner snapshots per upstream).
- `021409f8` -> `8307a5f7` -> **878** -> fox breeding criterion trigger (FoxBreedGoal.breed) — same fix, partner-snapshot local per upstream.
- `66e84257` -> `dd954440` -> **878** -> ServerLevel.getLocalPlayers(selector[, maxResults]) overloads + usages (LightningBolt 256-block loop, EnderDragonFight validPlayer loop) — global player iteration could include out-of-region players -> thread checks; now region-local only.
- `989ae18b` -> `db3b096c` -> **878** -> entity selector region-bounds fix — selector AABBs large enough to cross region bounds tripped the AABB-based getEntities thread checks; now collects via the predicate overload + manual AABB intersect.
- `8aba8c2b` -> `249aba58` -> **879** -> criterion trigger region-threading races — SimpleCriterionTrigger funnel guard (placed AFTER the disableCriterionTrigger early-return to mirror 26.2's effective behavior), ServerRecipeBook add/remove guards, PLAYER_HURT_ENTITY (x2) + THROWN_ITEM_PICKED_UP_BY_ENTITY + CURED_ZOMBIE_VILLAGER via scheduleOrExecute. LightningBolt hunk skipped (superseded by `66e84257`).
- `d8b03895` -> `3f9903c5` -> **880** -> ServerChunkCache random-tick mid-tick exclusion — mid-tick tasks inside random-tick iteration = reentrancy hazard; commented as upstream; mid-tick still runs from 3 ServerLevel.tick call sites (verified) — nothing disabled.
- `72e34530` -> `a0fb4168` -> **880** -> EnderPearls null-level graceful skip — `orElseThrow()` crashed BEFORE the existing graceful check when a world was removed between runs; now map/orElse(null) feeds the existing LOGGER+return skip.
- `98102b62` -> `84c1be06` -> **880** -> TamableAnimal.canTeleportTo guard (hunk B) — getBlockStateIfLoaded (null-safe) + skip noCollision when the target AABB is outside the current region (isTickThreadFor(Level,BlockPos) overload verified). Hunk A already present (see below).
- `29615ea1` -> `d62d80a9` -> **880** -> connection disconnect tick guards — Folia never adds Paper's #13616 check; `handleConnectionDisconnectOnNextTick` guard re-added to both connection tick loops (RegionizedServer + RegionizedWorldData). 26.2-only 0005-Canvas-RegionizedWorldData portion skipped.
- `9d9403bc` -> `6e320867` -> **880** -> Leashable.restoreLeashFromSave isTickThreadFor guards — delayed leash info pointing off-region threw from getOrCreateKnot/setLeashedTo (Entity + Level/BlockPos overloads verified).
- `2b498431` -> `2ef5aa8c` -> **880** -> saveAll fail-hard with context — `this.save(player)` wrapped: Throwable -> CrashReport (player name + fillCrashReportCategory + UUID) -> ReportedException instead of dying silently. Adapted around 26.1.2's Canvas save optimizations (local-player iteration + maxPerTick).
- `0edfd9d1` -> `abdb089b` -> **880** -> excessive-velocity region-bounds prevention — Entity movement guard after maybeBackOffFromEdge: raw velocity >= 30 blocks + not in region -> warn + zero delta + return. Config-gated (`regionScheduler.preventExcessiveVelocityMoveOutOfRegion`, default false = upstream default — opt-in).
- `d5553b6f` -> `e25d2442` -> **881** -> scoreboard global-tick ownership allowance — the 3 strict reset checks threw when the global tick owned the player during disconnect; tryThreadCheckScoreHolder lets global-tick-owned ServerPlayers pass.
- `843d9d71` -> `e3a7d4bf` -> **881** -> getPlayerScoreInfo score-level null guard — PlayerScores.get(objective) is @Nullable; the tree guarded the PlayerScores lookup but wrapped a possibly-null Score anyway. Adapted to 26.1.2's `io.canvasmc.canvas.world.scores.ReadOnlyScore`.
- `ddc374bb` -> `3f6183fa` -> **882** -> Creaking home-pos region-threading guards — hurtServer treats out-of-region home pos as bypass; protector check gates getBlockEntity behind isTickThreadFor ("generic reference" semantics, upstream comments preserved).
- `11f9083d` -> `1f58a0b7` -> **882** -> PathNavigation out-of-region target filter — without the check, mobs (horses — MagnoliaMC report) "deleted themselves" pathfinding to targets outside their region; targets filtered before EntityPathfindEvent.
- `df0f2ebb` -> `77a52374` -> **882** -> EnderDragonFight END-stage player update (#295) — players refresh on a 20-tick scan; a player leaving inside that window while the stage creates the dragon could crash the iteration; updatePlayers() + counter reset inserted before it.
- `ed2a35d0` -> `ebcebcd0` -> **882** -> world-shutdown exception scheduling + volatile teleport fields — uncaught errors on the WORLD shutdown thread called stopServer() ON that thread; now scheduled via RegionizedServer.addTask (global tick). canvas$lastTeleportOrigin / canvas$teleportingToDimension -> volatile (cross-thread reads during region transfers).
- `1771aead` -> `e90946da` -> **883** -> MC-261810 firework low-propulsion fix — entity-attached fireworks got discarded by onBelowWorld while the attached entity was still in-region, cutting the boost ~1 tick; override skips when `vanillaFixes.mc261810` is on (default false = upstream) + attached entity in region.
- `649a3c36` -> `a18b4afe` -> **883** -> EnderDragon velocity-packet filter — command-summoned dragons never received the velocity packet -> abnormal wing-flap client-side until first hit; joins the motion-packet filter list (comment item 5).
- `4920e986` -> `ced8a6f9` -> **917** -> ActivityArrayMap hashCode/iterator fixes (#279) — Leaf-derived util maps: wrong hashCode, fragile equals/iterator internals; parent files byte-identical to 26.1.2's -> post-fix versions taken verbatim; package-info gains @NullMarked (jspecify already used in that source set).
- `97d6fd44` -> `900c9352` -> **917** -> LevelStorageSource concurrent resources map (#272) — LevelDirectory.resources HashMap accessed from multiple region threads -> Maps.newConcurrentMap().
- `e197fc98` -> `d53016b7` -> **917** -> block-destroy-progress local-players filter — the broadcast iterated the FULL player list just to filter by dimension; out-of-region players can't see the block anyway -> getLocalPlayers().
- `28c7ab99` -> `27cfebb8` -> **917** -> async-teleport login/logout hard ISE — canvas$ensureCanTeleportAsync now hard-throws IllegalStateException for ServerPlayers during login (suppressTrackerForLogin) / logout (hasDisconnected); those states must never be silenced by the soft TeleportValidationException path (async teleports there break the player badly / orphan it from the disconnecting region).
- `f569db16` -> `6b109c5b` -> **907** -> PlayerList.playersByName concurrent map (#297) — the map is touched from region threads while the main list mutates -> ConcurrentHashMap.
- `5f5bb692` -> `b81137b4` -> **907** -> bstats build number lenient — `buildInfo.buildNumber().getAsInt()` throws when versioning info is absent (non-CI builds) -> orElse(-1). One-line edit of the Rebrand patch's added line (no regen tooling for paper-patches/base; applyAllPatches verified).
- `0c7cdcea` -> `b902febc` -> **907** -> BiomeManager fiddle-distance formula fix (#311) — max-bound `Math.max(d+fiddle, |d-fiddle|)` + strict `<` let wrong corners survive the prune loop -> wrong biome selection at chunk borders; upstream min-bound `max(0, |d|-fiddle)` + `<=` (3 blocks converted).
- `d3519838` -> `b3273862` -> **907** -> watchdog full-exit on shutdown + volatile tick rate (PARTIAL) — FoliaWatchdogThread spun `continue` on server stop (never exited cleanly); now `RegionShutdownThread.canvas$isShutdown() -> return` + `!TickRegions.started -> continue` (tree field; 26.2 has a hasStarted() method) + null-getServer guard KEPT (26.1.2 safety). CURRENT_TICK_RATE/CURRENT_TIME_BETWEEN_TICKS -> volatile (tree constant DEFAULT_TICK_TIME_NANOS). Skipped: affinityConfig parameter rewiring (26.2-only scheduler file structure).
- `4ad5c341` -> `392bfa9b` -> **907** -> JsonRCP region-threading (ADAPTED) — management-thread calls ran on wrong threads: executor submit -> CompletableFuture.supplyAsync/runAsync on RegionizedServer.scheduleToOrExecute; saveEverything -> SaveAllCommand.triggerSaveEverything + assume-success. Adapted: 26.1.2's RegionizedServer lacks the autosaveSafe* API -> helper wraps the branch's proven region-ticket saveAll path. AT part skipped (unreferenced by these hunks).

## Skipped — not applicable to 26.1.2 (13)

- `3d5c3d14` -> SKIP (cannot occur) — NPE lives in 26.2's LockedReference redesign; tree's AtomicInteger sentinel is null-proof.
- `0d4958ba` -> SKIP (already present + policy-a) — tree's Projectile.setPos already null-guards; CanvasRegionizedWorldData absent.
- `86aa9cb1` -> SKIP (policy-a) — regionTransferState mechanism absent; transfer fields set AFTER both prechecks.
- `332533c7` -> SKIP (policy-a) — shouldScheduleBasedOnDistance absent (26.2 waypoints rewrite).
- `9584ea5c` -> SKIP (policy-a) — enchantCommand config lines absent from tree's EnchantCommand.
- `54115b94` -> SKIP (policy-a) — MobCapsSubCommand absent (26.2 feature `a7d7a7b6`).
- `3697b18a` -> SKIP (policy-a) — AbstractCommandExecution absent (26.2 command restructure `f9549a2d`).
- `d64886d6` -> SKIP (policy-a) — same absent file.
- `66e05fb3` -> SKIP (policy-a) — same absent file.
- `41de6d49` -> SKIP (not applicable) — immediate-send path disabled in tree (Folia connection fixes) -> all sends FIFO; ordering race impossible.
- `2e7ac271` -> SKIP (policy-a) — build.gradle.kts.patch structure + 26.2 watchdog rewrite absent.
- `4fee475d` -> SKIP (policy-a) — canvas brand watchdog message absent (Folia-base file).
- `ecfb582a` -> SKIP (policy-a) — mid-tick cursor loop absent from tree scheduler; reentrancy covered by the `d8b03895` port.

### Evidence

- `3d5c3d14` (startup crash, worlds with no overrides) — the NPE lives in 26.2's redesigned
  PerWorldDistanceConfig (record over LockedReference<Integer>; `getValue() == -1` unboxes null).
  26.1.2's version (`canvas-server/src/sources/java/.../PerWorldDistanceConfig.java`) uses
  AtomicInteger with a -1 sentinel — `.get()` is never null; no unboxing comparison exists.
- `0d4958ba` (nullable canvasWorldData in Projectiles, #314) — 26.1.2's `Projectile.setPos` already
  null-guards `getCurrentWorldData()` ("if current world data is null, we may be async or on
  startup thread" — verified, single usage site). The `CanvasRegionizedWorldData.getCanvasWorldData()`
  structure the upstream fix adapts does not exist in 26.1.2 (26.2-only class layout).
- `86aa9cb1` (clear teleport transfer state on failed precheck) — `clearRegionTransferState()` /
  `regionTransferState` / `transferStateLock` absent (grep-verified); 26.1.2's transfer fields
  (`canvas$lastTeleportOrigin` etc., Entity.java ~4614) are set AFTER both precheck call sites
  (4513/4561) — a failed precheck cannot leave stale state. The `ed2a35d0` volatile-field
  hardening covers the cross-thread aspect that does exist.
- `332533c7` (waypoint transmitter NPE) — `shouldScheduleBasedOnDistance` does not exist anywhere in
  26.1.2 (grep-verified); the fix targets 26.2's waypoints-rewrite structure (LivingEntity vs
  ServerPlayer transmitter casts).
- `9584ea5c` (enchant command cap 255) — modifies the `enchantCommand.uncapMaxLevel`-gated line;
  26.1.2's EnchantCommand.java has NO Canvas enchant-command config lines (grep-verified).
- `54115b94` (category parsing `upper`) — MobCapsSubCommand.java absent (mob-caps command = 26.2
  feature `a7d7a7b6`, itself out of fix scope).
- `3697b18a` / `d64886d6` / `66e05fb3` — all live in `AbstractCommandExecution.java` (Canvas async
  command scheduler), absent in 26.1.2 (command system restructured in 26.2 by `f9549a2d`).
- `41de6d49` (Folia packet ordering "with latest upstream") — the bug needs the immediate-send path
  enabled; 26.1.2's `Connection.send` has it DISABLED by the Folia connection fixes
  (`if (false && connected && (InnerUtil.canSendImmediate…` ~line 481) — all sends go FIFO through
  pendingActions + flushQueue(); the out-of-order race cannot occur.
- `2e7ac271` (expand watchdog output) — touches `canvas-api/build.gradle.kts.patch` +
  `canvas-server/build.gradle.kts.patch` (26.2 build-file patch structure, absent) and extends the
  26.2 canvas-rewritten 107-line watchdog; 26.1.2's watchdog = Folia base file.
- `4fee475d` (uppercase brand name in watchdog) — the "DO NOT REPORT THIS TO PAPER/FOLIA…CANVAS"
  message doesn't exist in 26.1.2's FoliaWatchdogThread (grep-verified empty).
- `ecfb582a` (task self-link during cursor iteration of mid-tick tasks) — crash surface is 26.2's
  rewritten scheduler mid-tick cursor loop (`localQueue.insert(cursor)` / `adjustedForRunBuffer`
  gating); 26.1.2's `io.canvasmc.canvas.tick.AffinitySchedulerThreadPool` has no cursor loop and no
  `insert(` calls (grep-verified). Mid-tick task reentrancy in 26.1.2 is addressed by `d8b03895`.

## Already present in 26.1.2 (3 fixes + 1 hunk)

- `68f14c11` -> ALREADY-PRESENT — tree's notifyTasks already CAS + changed-gated unpark.
- `e5b85ba6` -> ALREADY-PRESENT — async-allow intent covered via a different shape.
- `2624a2dc` -> ALREADY-PRESENT — substantive hunk = the `6c82a99e` wrapper; other file = noise.
- `98102b62` hunk A -> ALREADY-PRESENT — maybeTeleportTo guard in the Folia base (hunk B ported).

### Evidence

- `68f14c11` (CAS task notify) — 26.1.2's `AffinitySchedulerThreadPool.notifyTasks` ALREADY uses
  `markedWithTasks.compareAndSet(false, true)` + `changed`-gated unpark (identical to upstream's
  post-fix shape; arrived via the Folia base / the `a21b3eb3` backport era). Verified in tree.
- `e5b85ba6` (allow async iteration of objectives) — covered via a DIFFERENT shape in 26.1.2:
  `292d3f0f` + Folia base removed the iterate/getOrCreate checks; `ScoreAccess.get()` is
  `synchronized` (tree ~line 132); `getPlayerScoreInfo` carries "no need for thread check, this is
  read only"; team reads use snapshot-copy `Entry(newTeamsByName, …)` (tree ~318-355);
  `scoresByName` is a ConcurrentHashMap. The upstream async-allow intent is fully covered.
- `2624a2dc` (CraftServer#updateResources fix) — its substantive hunk (the PlayerList
  scheduleOrExecute wrapper) IS entry 1 (`6c82a99e`); the commit's other touched file
  (0007-Purpur-Ender-Chest) is index-line-only noise (verified).
- `98102b62` hunk A (maybeTeleportTo chunk-loaded guard) — already in the Folia base
  (byte-identical comment + `getChunkIfLoaded(x >> 4, z >> 4)` check, tree ~line 283).

## Deferred (1 paired change, 2 commits)

- `a008767c` + `f3209ecb` -> DEFERRED — bossbars thread-safe pair: NOT a hunk-port. 26.2 restructured
  BossEvent into an immutable VanillaBossData record inside a LockedReference + 7 compareAndSet*
  methods (+165 lines); CraftBossBar switched to the new accessors. 26.1.2's baseline diverged
  (Paper-adventure-style accessors; CustomBossEvent already carries its own
  `Sets.newConcurrentHashSet() // TODO do better` mitigation). Porting = full bossbar-stack
  reimplementation on a different baseline + runtime risk on a player-visible feature.
  **Revisit if**: a concrete bossbar race shows up, or after a 26.2 rebase.

## Pre-existing Canvas-team backports on this branch (not ours — do not re-backport)

`abd7a65b` precipitation opt fixes · `f0d763aa` typo fixup · `292d3f0f` scoreboards fix ·
`a21b3eb3` notifyTasks optimization · `c089fbc5` (454bf1) · `1a0c49d3` randoms fixup ·
`453a372d` collisions config restoration · `02195868` FancyNPCs incompat fix.

