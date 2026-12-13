# Backports from Canvas 26.3 (`main`)

Fixes backported from upstream `main` (Canvas 26.3, stable channel) to this
fork's `ver/26.1.2` branch (base: `abd7a65b`, Canvas 26.1.2 build 876). For
the campaign overview, the status definitions, and how the build numbers
work, see the [backports hub](BACKPORTS.md); the preceding campaign is
logged in [BACKPORTS-26.2.md](BACKPORTS-26.2.md).

**Source range:** 103 commits (`ver/26.2..main`, merge-base `4a0ed14a`).
Note that this range contains the 26.3 upstream rebase early on (`1a05366b`
"26.3 Update", the "Update Upstream (Paper)" commits, and `8f1bc5c1`
"Rewrite packet processing"), so most fixes target the 26.3 codebase.
Every candidate was checked for applicability against the 26.1.2 tree
before porting; fixes whose targets do not exist in 26.1.2 are listed as
skipped with evidence, following the coverage policy in the hub.

**Outcome:** of the 50 fix slots triaged, 41 were backported, 8 were
skipped (9 commits), and 1 was deferred — see "Deferred" below. A further
14 optimization commits and ~20 upstream/chore/structural commits in the
range were triaged separately and are listed at the end of this file.

## Backported fixes (41)

Format: `upstream -> fork-commit -> build-N -> STATUS — reason` (full
detail in each fork commit message).

- `b9375295` -> `e947cf8b` -> **908** -> DONE — TickRegions#started volatile — completes the d3519838 watchdog adaptation (tree keeps the field public; 26.2 has private + hasStarted()).
- `99106478` -> `9c0601de` -> **909** -> DONE — loadOrRunAtChunksAsync coordinate order — tree passed (minX,minZ,maxX,maxZ) to a (minX,maxX,minZ,maxZ) callee -> scrambled async chunk loads (areChunksLoaded takes a DIFFERENT order, which is how it slipped through).
- `0f485c1d` -> `95c56e0f` -> **910** -> DONE (adapted) — shoulder-entity thread-safety — tree had NO checks at all (the 26.2 NPE-prone unconditional check never existed here); ported 26.3's final NPE-safe placement (getHandle check at top + entity check INSIDE the null guard).
- `3969b5f7` -> `b1feb69b` -> **911** -> DONE — connection double-count vs player limit — tree pre-state == 26.2 pre-fix verbatim (`count > limit`, no dedup) which was PERMISSIVE (maxPlayers+1 connections accepted); now contains-dedup + `>= limit` = vanilla-correct.
- `6a5b48e9` -> `faa0dfa1` -> **912** -> DONE — world-unload completion scheduled to global tick — WorldShutdownThread's completion block (worlds.remove + removeLevel + server.worlds.remove + ticket callback) ran on the per-world shutdown thread; parallel unloads raced on the shared world lists. Block was byte-identical pre-fix.
- `9717e43a` -> `72691e56` -> **913** -> DONE — relist regions each unload pass — CraftServer's world-unload waiter computed the region list ONCE and checked staleness against it every pass; regions deschedule during unload -> waiter misjudged liveness. New files/CraftServer patch.
- `f8c39af7` -> `889b831a` -> **914** -> DONE (#378) — unload remaining entities on world unload — world unload saved chunks but never removed leftover entities -> their schedulers never retired + plugin-retired callbacks kept the unloaded world alive. Loop verbatim; shuttingDown field inherited from RegionShutdownThread:21 (consumers at :34/:44).
- `f9398814` -> `e320d9df` -> **915** -> DONE — teleport hold tickets wrong world — teleportAsync's TELEPORT_HOLD_TICKET pair was added/removed on the ORIGIN world's holder manager; the DESTINATION region is the one that must keep ticking (arrival + shutdown completion). 2-line swap verbatim; the second hold pair (~line 5019, portal/passenger path) left on originWorld exactly as upstream's commit does.
- `2f76331c` -> `4034a373` -> **916** -> DONE (adapted) — pearl owner while teleporting — tree's Folia pearl-teleport block used `getOwnerRaw()` (stale/removed reference -> pearls silently stopped pulling their owner); swapped to findOwnerIncludingDeadPlayer(level, owner UUID) (helper already at :71, used in tick()); attemptTeleport call untouched (branch position semantics differ; upstream commit doesn't touch it).
- `2563264d` -> `3b7ba857` -> **917** -> DONE — ender dragon parts pre-positioned — parts (subEntities) start at 0,0,0 and were used before first positioning; aiStep() now positions every part once through the partsPositioned flag (tree's subEntities = EnderDragonPart[] so the for-each compiles as-is).
- `abb02f1a` -> `c21397a9` -> **918** -> DONE — raids tick single increment + periodic save — tree had BOTH globalTick() and tick(ServerLevel) incrementing this.tick (double+ increment) and no periodic setDirty (raid state could lag uncommitted); increment + `%200 setDirty` now live in globalTick only; tick() drops its increment. Post-fix state verified against the upstream patch blob.
- `85078754` -> `2e5eed1a` -> **919** -> DONE (partial) — WeakConcurrentCollection fixes — iterator(): dropped the redundant List.copyOf snapshot (backed = CopyOnWriteArrayList whose iterator is already snapshot-safe); compactIfNeeded(): counts dead WeakReferences in one pass instead of trusting the drifted liveCount atomic for the 25% threshold. LockedReference volatile: tree's copy ALREADY has it (nothing to port).
- `5f3ba31b` -> `e408b5f6` -> **920** -> DONE (partial) — InvSee closeInventory thread-safety — entity-removal inventory closing (SPIGOT-6876 block) called closeInventory on merchant traders + viewers directly; InvSee-style plugins add viewers from foreign threads -> thread-check trips. Both UNLOADED sites wrapped via CraftHumanEntity.taskScheduler.scheduleOrExecute ("// invsee plugins?" comments kept). The commit's two CANT_USE sites have NO target in 26.1.2 (ServerLevel has no CANT_USE close paths — 26.2-era upstream additions).
- `8cbdb20e` -> `f1917b99` -> **922** -> DONE — region file cache close on shutdown — worlds with NO regions never reached the saveRegionChunks call that closes the caches; new `finishChunkSystemShutdown(world)` + isEmpty guards in both shutdown paths (rotation-skipped during cycles 12-14, resumed first).
- `a106962b` -> `d7a4063c` -> **936** -> DONE (partial) — tick-rate bounds + pearl region lookup — MIN_TR/MAX_TR (0.01/10000) + setTickRate IllegalStateException guard; pearl shutdown save looked up the region via entityPlayer.level() instead of thrownEnderpearl.level() (stasis-chamber pearls in other dimensions). RegionTickSubCommand bounds hunk skipped (command absent; ServerRegionTickManager is the tree's caller).
- `6c44b2db` -> `c75d38dc` -> **937** -> DONE — axolotl off-region fluid-read guard (isTickThreadFor before getFluidIfLoaded in AxolotlAi).
- `b6c3a681` -> `ae63b9c7` -> **938** -> DONE — Allay AI safety check MOVED: coarse getItemDepositPosition guard removed (eraseMemory fallthrough preserved), precise isTickThreadFor guard joined shouldDepositItemsAtLikedNoteblock's return condition.
- `a0176e8e` -> `e260bbef` -> **948** -> DONE (adapted) — chunk-system executor upstream-type compat (Fix #349) — ChunkTaskScheduler executor fields keep their moonrise type (plugins may access them directly): pool Queue final->non-final; BalancedChunkSystem Queue extends it via qualified-super into a dedicated unused upstreamGroup; StreamGroup.createExecutor returns the concrete pool Queue; the fork's field-type patch reverted via the sources layer. Fork package io.canvasmc.canvas.world.chunk (tracked sources) vs upstream ...chunk_system (patch tree) — equivalent port; MoonriseCommon unchanged (interface-typed fields, grep-verified caller set).
- `5d695174` -> `e694a002` -> **947** -> DONE (adapted) — shoulder-entity release/get thread guards (Fix #346) — releaseLeft/RightShoulderEntity + getShoulderEntityLeft/Right get ensureTickThread top guards; getters also snapTo the player position (y+0.7) before getBukkitEntity to prevent thread violations. Set-guards NOT re-applied: tree already carries 0f485c1d's final NPE-safe placement (910). EntityType.create arg shape kept at 26.1.2 form (no EntitySpawnRequest).
- `bb9abef5` -> `77f80835` -> **946** -> DONE — criterion-trigger same-region enforcement (Fix #369) — scheduleOrExecute wrappers around PLAYER_HURT_ENTITY (direct + shield paths), THROWN_ITEM_PICKED_UP_BY_ENTITY, BRED_ANIMALS (Animal/Fox/Turtle) and CURED_ZOMBIE_VILLAGER replaced with strict TickThread.isTickThreadFor same-region guards; AbstractArrow/TargetBlock hunks NO-OP (26.2-only canvas blocks absent from tree, grep-verified).
- `7f706c0a` -> `a5848bb1` -> **945** -> DONE — clone-command redstone-time shift + failure report — cloned ScheduledTicks kept absolute triggerTick -> wrong firing window in the destination region; now shifted by (toRedstone - fromRedstone) + ERROR_FAILED report at count 0.
- `7bd764a3` -> `03b3a738` -> **944** -> DONE — remaining Folia visibility API races (Folia#536 companion) — CraftPlayer.unlistedEntities -> ConcurrentHashMap.newKeySet() + pluginWeakReferences -> synchronizedMap (cross-region reads/mutations).
- `cffe27f8` -> `091f5a12` -> **942** -> DONE — /spreadplayers owning-region chunk coords — (int) truncation -> Mth.floor for negative-coordinate piles.
- `fed5e4b1` -> `2389a539` -> **943** -> DONE — region profiler pinned-thread dumper (#381) — vendored spark SamplerModule captures ProfilingState at start + ThreadDumper.Specific(runner thread); manual stops no longer pollute profiles with every region thread.
- `b519be89` -> `b9e7893e` -> **941** -> DONE — jigsaw region guard + unchecked-sign-event fix — handleJigsawGenerate requires isTickThreadFor; sign block-entity access guarded inside while UncheckedSignChangeEvent still fires off-region.
- `2e94f36d` -> `e6066355` -> **940** -> DONE — respawn-anchor stale-charge revalidation — the async charge-consume lambda mutated the captured blockState unconditionally; now re-reads getBlockState(pos) + instanceof RespawnAnchorBlock + charge>0 before setBlockAndUpdate.
- `2621fedb` -> `7cda3d70` -> **939** -> DONE — end-gateway exit-search marking — async search wrote exitPortal directly (never marked changed -> position lost on restart); now routes through setExitPosition(tpLoc, exactTeleport).
- `4a717828` -> `29bbfc33` -> **934** -> DONE — preRemove gets the correct `reason` param (was the stale `removalReason` field, assigned two lines below).
- `a5f8c4c7` -> `7d8432c1` -> **935** -> DONE — book/drop rate-limit nanoTime trackers — lastTick-only updates kicked players editing a book twice without moving; nanotime windows replace them (old fields kept as upstream).
- `14b91c8a` -> `cb224912` -> **932** -> DONE — respect ALLOW_ENTERING_NETHER_USING_PORTALS — canvas$ensureCanPortalAsync now throws TeleportValidationException when the origin level's gamerule forbids nether portal entry (isAllowedToEnterPortal verified at ServerLevel:2976).
- `9767c6b8` -> `e8e6f768` -> **933** -> DONE — dismount-cancellation suppression — unRide(boolean) + ejectPassengers(boolean) overloads; forced-true at teleportAsync, LivingEntity.die() player unmount, ThrownEnderpearl attemptTeleport, TeleportCommand stopRiding.
- `230cce23` -> `8309ddd8` -> **931** -> DONE (adapted) — shulker-bullet portal mid-tick abort — tree keeps the move sequence inline in tick() (no stepMoveAndHit decomposition); faithful adaptation = 'if (this.handlePortal()) return;' at the tree's single portal check (handlePortal already boolean via Folia base). Upstream's ThrowableProjectile/AbstractArrow hunks = renumbering noise.
- `546ea293` -> `a50d4860` -> **930** -> DONE — pearl owner teleport location (Folia#529) — the canvas block sent owners to `this.position()` (can overshoot the landing point); vanilla-correct = `this.oldPosition()`. Completes the 2f76331c line to upstream's final state.
- `2d289a0f` -> `e330f9a5` -> **929** -> DONE (partial) — off-region unsafe-operation guards — Warden.canTargetEntity level-check -> isTickThreadFor(entity); MobEffectUtil ElderGuardian condition +isTickThreadFor(input); LivingEntity.canAttack + TargetingConditions.test early guards. SKIPPED (policy-a): the 5x synchronized(additionalAlliedRules) Warden blocks (Paper API absent).
- `bf0cda37` -> `eac6871c` -> **927** -> DONE — scheduled-tick priority on region merge — LevelChunkTicks.offsetTicks rebuilt moved ticks WITHOUT priority -> repeaters/comparators fell back to normal priority after merges; entry.priority() added verbatim.
- `e5a620c9` -> `70f7f57a` -> **928** -> DONE — tracker-own-region guards (Folia#536) — CraftPlayer unregisterEntity + show-path seenBy now require isTickThreadFor guards (cross-region tracker touches).
- `d700964d` -> `22417f58` -> **925** -> DONE — Rotations skip-validation thread-local — shared static flag let one region's createWithoutValidityChecks call suppress another region's rotation validation (Folia port 2732d277).
- `97ae024c` -> `c512e40d` -> **926** -> DONE — moved-too-quickly join-loop fix — the tree's tickCount==0 reset only covered handleMovePlayer; the teleport-accept path (join/dimension teleports) had none -> warn loop; guard added verbatim.
- `83815476` -> `9bc920db` -> **924** -> DONE — POI debug-subscriber wrong level — GoToPotentialJobSite.stop() updated debug subscribers on the outer `level` param instead of the dimension-resolved `serverLevel` (cross-dimension job sites); verbatim upstream fix + comment.
- `7c712efc` -> `2d3d3617` -> **923** -> DONE — release retired entity-scheduler tasks — retire() fired the retired callbacks but never cleared the oneTimeDelayed map (retired schedulers kept task lists + captured callbacks alive).
- `df823b4c` -> `6c88b788` -> **921** -> DONE — volatile scheduler-state reads + center-section sort fix — getStateVolatile(): STATE_HANDLE.get() -> getVolatile() in FoliaRegionScheduler (minecraft tree) + FoliaGlobalRegionScheduler/FoliaEntityScheduler (paper-server tree); RegionizedTaskQueue.getReferenceCounterVolatile(): same swap. ThreadedRegionizer.getCenterSection(): the Z comparator fed getChunkZ(x1/x2) — chunk X values into the Z getter (wrong-axis sort); now getChunkZ(k1/k2).

## Skipped — not applicable to 26.1.2 (8 items, 9 commits)

- `92e2858d` -> SKIP (not applicable) — tree's LAST_SAVE_ABSENT placeholder mechanism is already nanoTime-consistent.
- `681ece82` -> SKIP (policy-a) — `unloadWorldAsync` is a 26.2-added Canvas API; absent from 26.1.2.
- `15e77434` -> SKIP (policy-a) — targets 26.2's `AbstractCommandExecution` command system; absent from 26.1.2.
- `080f4bf9` -> SKIP (policy-a) — tree's ExplorationMapFunction has no structure-claim logic; StructureStart already has the modern tryReference API.
- `cc4e7611` (Remove wither skull/rose fix) — **SKIP (undocumented revert)**: reverts the tree's
  LIVE canvas fix for Folia#388 (`canvas$isDyingFromWitherRose` flag in LivingEntity/ServerPlayer,
  tree LivingEntity:1954) with NO replacement and NO commit rationale (empty body). Porting it would
  RESURRECT the wither-rose region-thread bug on 26.1.2 (whose Folia base predates any native #388
  fix). Not a "fix" under the coverage policy — flagged for a maintainer decision (it's a small 4-deletion
  revert if ever wanted).
- `9a313338` (Port LeafPile#13) — **policy (a)**: `ca.spottedleaf.concurrentutil` is an EXTERNAL
  Maven dependency in 26.1.2 (gradle cache: `ca.spottedleaf:concurrentutil` +
  `ca.spottedleaf.leafpile:concurrentutil`; 10 compiled entries in the server jar) — ReentrantAreaLock.java
  is not source and cannot be patched; the tree's one concurrentutil source file (SchedulableTick.java)
  does NOT contain the Node/notifier/waitUntilReady code LeafPile#13 modifies (grep-verified empty —
  different upstream version); and 26.1.2's patch structure has no `features/` layer for the new
  0005-LeafPile-PR-13.patch. Cohesive library-level fix — no partial port possible.

### Evidence

- `2949565d` + `91e21cec` (inventory-close-on-cross-region-teleport pair) — **policy (a)**: both
  target 26.2-era Canvas teleport code that does not exist in 26.1.2 — grep-verified: tree
  Entity.java has NO `thisAsBukkit`/`getViewers()` loop (2949565d's insertion point absent);
  tree ServerPlayer's teleport paths contain NO `closeContainer` block (all four
  `inventoryMenu != containerMenu` sites are dismount/freeze/death/disabled-SPIGOT-6552 paths),
  and 91e21cec's three `ensureTickThread("...allied rules...")` guards target a Paper API absent
  from 26.1.2. The tree's teleports never close inventories, so the pair's premise (stop closing
  on common teleports) is already the tree's behavior.
- `92e2858d` (initialize lastSave at player creation) — the bug it fixes (26.2's
  `lastSave = MinecraftServer.currentTick` tick-based init vs the nanoTime autosave loop = unit
  mismatch -> autosave spam) does not exist here: 26.1.2's Folia base uses the `LAST_SAVE_ABSENT`
  (Long.MIN_VALUE) placeholder + an explicit check in saveAll, and every write is nanoTime-based
  (PlayerList:295 join-init, :488 save-path, ServerPlayer:205 field). Porting the 26.3
  simplification = risk-without-benefit on a proven save path.
- `681ece82` (unloadWorldAsync name lowercasing) — `unloadWorldAsync` is itself a Canvas API added
  by 26.2's `paper-patches/base/0002-Region-Threading.patch` (the `WorldUnloadResult` ENUM exists
  in canvas-api, but the METHOD is absent — grep-verified across CraftServer/MinecraftServer/
  DedicatedServer). The `worlds.get(name)` -> `getWorld(name)` lowercasing fix has no target here.
- `15e77434` (pass the scheduled entity to entity command actions) — **policy (a)**: targets
  `io/canvasmc/canvas/threadedregions/command/AbstractCommandExecution.java` — the 26.2 command
  system restructure (`f9549a2d`); no trace in 26.1.2 (grep-verified: executeOnEntity/CSEFunction
  absent). Same situation as the `3697b18a`/`d64886d6`/`66e05fb3` skips.
- `82c2c551` (fix a few issues with commands) — **policy (a)**: every hunk lives inside the
  26.2 command-system restructure (`AbstractCommandExecution` scheduler chains —
  `.onComplete`/`.start(source)`, `LockedReference` data instances, canvas-wrapped
  ExecuteCommand/KickCommand/KillCommand paths). Tree's command files are pure
  vanilla+Folia with NO canvas scheduler blocks (grep-verified: onComplete/
  ExecutionCallbacks/threadedregions.command absent from all four) — nothing to port.
  Same family as the `3697b18a`/`d64886d6`/`66e05fb3`/`15e77434` skips.
- `080f4bf9` (exploration map structure tryReference) — **policy (a)**: tree's
  ExplorationMapFunction (166 lines) has NO structure-claim logic (`claimStructureAt` is a
  26.2-era Canvas addition); the tree's StructureStart already carries the modern API
  (`canBeReferenced()` throws UOE "Use tryReference()" — Folia base). No port target.

## Deferred (1)

- `fd6328d3` -> **DEFER** (structural rework, 2337 lines) — map-holder-tracking rework (Folia#540 + Paper #14499/#14500 ports) whose own description states the prerequisite: "Canvas unloads them before its global map autosave, **which replaced Folia's**" — 26.1.2 has NO Canvas global map autosave (grep-verified) and the rework spans ActivationRange/RegionizedServer/MinecraftServer/ServerLevel/ServerEntityGetter/NbtPredicate on a diverged baseline. Faithful port = reimplementation of a 2.3k-line rework — disproportionate risk per the one-fix-per-cycle rule. **Revisit after a 26.2 rebase.**

## Optimizations

One optimization from this range has been backported so far, in build 949:

- `846f94a9` -> `c31e6e8c` -> **949** -> DONE — only process ticket updates when
  chunk tasks run — `RegionizedTaskQueue.drainTasks()` now processes
  chunk-holder ticket updates only when tick, chunk, or global-region chunk
  tasks actually ran during the drain, instead of whenever the leftover
  chunk-task allowance happened to be positive.

The remaining 13 optimization commits from this range have not been
backported:

- `958848ff` Batch-connection-packet-writes
- `7b701ef3` Reduce-redundant-world-data-lookups
- `6c907c03` Only-copy-tracked-entity-viewers
- `24034fe6` Reduce-getCurrentTick-calls
- `0b3d2978` Minecraft2Bukkit-conversion-caching
- `1d772418` OAL-object-reuse
- `0bfe3590` Flush-calls-consolidation
- `b679d034` Cheaper-nearest-player-spawning
- `458a3a18` Non-blocking-village-distance
- `0d51fb8c` Collision-thread-checks
- `c43bd4ac` Field-lookup-entity-tick-checks
- `4f19441f` Root-locale-TPS-numbers
- `070f3a9b` Join-player-list-packets.

## Upstream, chore and structural commits (not fixes)

The 16+ "Update Upstream (Paper)" commits, `1a05366b` (26.3 Update), `8f1bc5c1` (packet-processing
rewrite), `7b8da22c`, `8c30aaf2`, `2a3bf65c`, `ca9238f0`, `c14b095d`, `5af07a56`, `e5eef446`,
`a636063e` (annotations-only), `abfb6b92` (shutdown-task API), `b54ce4d0` (redstone option),
`2aee8627` (item-lore option), `34aeaa04` (AbstractCommandExecution typo — file absent in 26.1.2).

