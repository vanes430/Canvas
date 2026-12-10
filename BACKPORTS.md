# Backports log (`ver/26.1.2`)

This branch is based on upstream `abd7a65b` (= Canvas 26.1.2 build 876, the exact
source of the server jar this fork runs). It receives selected **bug-fix backports
from `ver/26.2`** so the server can stay on 26.1.2 while picking up important fixes.

Rules for this fork:

- **One-fix-per-cycle rule (user, 2026-12-10)**: no long batches — each fix gets its
  own port → commit → build → deploy → live-verify cycle before the next one starts.
  Long batches were judged too risky (hard to attribute breakage, too much untested
  surface per restart).
- **Coverage policy (user, 2026-12-10): backport EVERY fix that is portable — do not
  skip on difficulty/divergence grounds. The only valid skips are:**
  (a) fixes depending on APIs/classes/mechanisms that only exist above 26.1.2
  (26.2-era structures — document the missing piece), and (b) fixes whose result is
  already present in the 26.1.2 base or an existing backport ("Already present"
  section — document the evidence). Divergent code shapes are ADAPTED, not skipped.
- One backport per commit, message style: `Backport <what> from 26.2 (<upstream id>)`.
- Every critical backport / patch-API change must be **built locally, live-tested on
  the server, and deployed via a panel restart** before it counts as done.
- Build: `JAVA_HOME=<jdk25> ./gradlew applyAllPatches && ./gradlew createPaperclipJar`
  — **separate invocations** (a combined graph trips a validation problem; see the
  tooling note under Deploy status) — or just run `build.sh`, which does this and
  computes the build number for you. Java 25 required; git identity must be
  configured — the patch tooling commits internally.
- **Build number scheme B** (user, 2026-12-10): `BUILD_NUMBER = 876 + jumlah commit
  "Backport ..." sejak fork base abd7a65b` — deterministik dari git history (build.sh
  + workflow menghitung nomor SAMA; perbarui konstanta saat rebase). Hanya commit
  backport yang dihitung: push docs/CI TIDAK menaikkan versi → build-cache gradle
  tetap efektif (churn versi me-regenerate source versioned & meng-invalidasi cache
  compile — terbukti: run #8 all-caches-hit 7.4 menit vs run #7 lean 4.2 menit).
  Jangan pernah build tanpa BUILD_NUMBER numerik: versi jadi `26.1.2.local-SNAPSHOT`
  dan token `local` merusak parser versi downstream (AuraSkills `VersionUtils` mati
  dengan `NumberFormatException: "local"` saat loading skill).
- **Patches are tool-generated, never hand-written**: edit the applied tree
  (`canvas-server/src/minecraft/java/`) → run `./gradlew rebuildMinecraftSourcePatches`
  (see `rbp.sh` / `prepare_for_patch_roulette.sh`). The tool regenerates all source
  patches from the tree diff (143 files; untouched ones come out byte-identical) with
  exact roulette line references. Hand-written hunks only apply via fuzzy context
  matching and drift from the tool's line numbering.
- Deploy: the root `server.jar` is the self-contained Paperclip (embedded
  `server-26.1.2.jar.patch` + libraries). Replace the root `server.jar` with the
  freshly built paperclip and move the old `versions/26.1.2/canvas-26.1.2.jar`
  aside so it is re-extracted on boot.
- Patches live in two layers: `canvas-server/minecraft-patches/base/*.patch`
  (plain git patches on the Folia-settled tree) and
  `canvas-server/minecraft-patches/sources/**/*.java.patch` (patch-roulette format,
  `@@ -110,7 +_,7 @@` — the `+_` side is recalculated automatically; minus-side
  line numbers reference the tree state produced by `applyUpstream` + base patches).

## 26.3 campaign (source: `main` branch — mcVersion 26.3, 103 commits `ver/26.2..main`)

Same rules as the 26.2 campaign, PLUS the one-fix-per-cycle rule. Caveat: `main`
contains the 26.3 upstream rebase early in the range (`1a05366b` "26.3 Update" +
16× "Update Upstream (Paper)" + `8f1bc5c1` "Rewrite packet processing") — most
fixes target the 26.3 codebase, so every candidate gets an applicability check
against the 26.1.2 tree before porting (policy (a) skips documented like before).

**Triage (103 commits):**
- ~50 bug-fix candidates (queue below, priority order)
- ~14 optimizations (SEPARATE decision — user: fixes-only for now; list: 846f94a9,
  958848ff, 7b701ef3, 6c907c03, 24034fe6, 0b3d2978, 1d772418, 0bfe3590, b679d034,
  458a3a18, 0d51fb8c, c43bd4ac, 4f19441f, 070f3a9b)
- ~20 upstream/chore/structural (skip policy-(a): the 16+ "Update Upstream" commits,
  `1a05366b` 26.3 Update, `8f1bc5c1` packet-processing rewrite, `7b8da22c`,
  `8c30aaf2`, `2a3bf65c`, `ca9238f0`, `c14b095d`, `5af07a56`, `e5eef446`,
  `a636063e` annotations-only, `abfb6b92` shutdown-task API, `b54ce4d0` redstone
  option, `2aee8627` item-lore option, `34aeaa04` AbstractCommandExecution typo —
  file absent in 26.1.2)

**Fix queue (priority order — one per cycle):**
1. ~~`b9375295`~~ ✓ TickRegions#started volatile — COMPLETES the d3519838 adaptation (`e947cf8b`, build 908 LIVE)
2. ~~`92e2858d`~~ SKIP not-applicable — tree's LAST_SAVE_ABSENT placeholder mechanism is already nanoTime-consistent (see Skipped)
3. ~~`99106478`~~ ✓ loadOrRunAtChunksAsync coordinate order (`9c0601de`, build 909 LIVE) — real bug in tree: (minX,minZ,maxX,maxZ) passed to (minX,maxX,minZ,maxZ) callee
4. ~~`0f485c1d`~~ ✓ ADAPTED shoulder-entity thread-safety (`95c56e0f`, build 910 LIVE) — tree had NO checks at all; ported 26.3 final NPE-safe placement
5. ~~`681ece82`~~ SKIP policy-(a) — `unloadWorldAsync` is a Canvas API added in 26.2's patches (`WorldUnloadResult` 26.2-only); absent from 26.1.2 (see Skipped)
6. ~~`3969b5f7`~~ ✓ connection double-count vs player limit (`b1feb69b`, build 911) — tree pre-state == 26.2 pre-fix verbatim; `> limit` was permissive (maxPlayers+1)
7. ~~`6a5b48e9`~~ ✓ schedule world-unload completion to global tick (`faa0dfa1`, build 912 LIVE)
8. ~~`9717e43a`~~ ✓ relist regions each pass of world unload (`72691e56`, build 913 LIVE) — new files/CraftServer patch
9. ~~`f8c39af7`~~ ✓ unload remaining entities on world unload (`889b831a`, build 914 LIVE, #378) — shuttingDown inherited from RegionShutdownThread:21
10. ~~`f9398814`~~ ✓ teleport hold tickets wrong world (`e320d9df`, build 915 LIVE) — 2-line origin→destination swap; second hold pair (portal path ~5019) left as upstream
11. ~~`2f76331c`~~ ✓ pearl owner while teleporting (build 916) — tree had getOwnerRaw() stale-ref bug; helper already at :71; lookup-line swap only
12. `2563264d` ender dragon parts before positioned
13. `abb02f1a` raids tick double-increment + periodic save
14. `8cbdb20e` region file cache close on shutdown
15. `7c712efc` release entity scheduler tasks on retire
16. `df823b4c` volatile task state + region center section sorting
17. `85078754` concurrent utility fixes
18. `5f3ba31b` InvSee thread checks
19. `83815476` POI debug subscribers wrong level
20. `d700964d` Rotations skip-validation thread-local
21. `97ae024c` "moved too quickly" warn on login
22. `bf0cda37` scheduled-tick priority on region merge
23. `e5a620c9` entity tracker touched from own region only
24. `2d289a0f` off-region unsafe-operation fix
25. `2949565d` (+`91e21cec` pair — inventory close on cross-region teleport only; 91e21cec depends on "new API from upstream" — verify)
26. `546ea293` owners teleported to proper vanilla location
27. `230cce23` shulker bullets/arrows portals
28. `14b91c8a` ALLOW_ENTERING_NETHER_USING_PORTALS
29. `9767c6b8` dismount event cancellation
30. `4a717828` preRemove removal reason
31. `a5f8c4c7` book editing region threading
32. `15e77434` scheduled entity to command actions
33. `080f4bf9` exploration map structure tryReference
34. `a106962b` tick rate bound to Vanilla + pearl saving
35. `6c44b2db` axolotl off-region fluid states
36. `b6c3a681` Allay AI safety
37. `2621fedb` end gateway exit-search marking
38. `2e94f36d` respawn block stale charge
39. `b519be89` jigsaw packet + off-region sign event
40. `82c2c551` command fixes
41. `cffe27f8` spreadplayers region check
42. `fed5e4b1` region profiler manual stop (#381)
43. `7bd764a3` remaining Folia visibility API races
44. `fd6328d3` map holder tracking rework (bigger)
45. `7f706c0a` clone command rewrite fixes (verify dependency on 26.3 rewrite)
46. `9a313338` Port LeafPile#13 (verify dependency)
47. `cc4e7611` wither skull/rose fix removal (verify intent — revert?)
48. `bb9abef5` Fix #369 · 49. `5d695174` Fix #346 · 50. `a0176e8e` Fix #349

## Backport stream

**Progress**: **26.2 campaign: 31/49 di-backport — semua 49 ditriage, antrean KOSONG** (deployed s/d build 915; 916 = siklus 26.3 #11) · 3 already-present · 13 skip · 2 deferred (bossbar). **26.3 campaign: 9/50 fix di-port** (b9375295→908, 99106478→909, 0f485c1d→910, 3969b5f7→911, 6a5b48e9→912, 9717e43a→913, f8c39af7→914, f9398814→915, 2f76331c→916) + 2 skip (92e2858d n-a, 681ece82 policy-a) · 39 fix + 14 opts menunggu.

One entry per fork commit, in chronological order, until the queue is exhausted.
Format: backported at `<fork commit>` <- `<upstream 26.2 commit(s)>` — subject — build, plus the reason.

1. backported at `6c82a99e` <- `ebd5382f`/`b8080fea`/`3b777a77` + `3c1f3d15` — **PlayerList.reloadAdvancementData/reloadRecipes region-threading wrapper** — build 877
   - **Alasan**: di 26.1.2 kedua loop itu jalan di thread pemanggil. Reload resource runtime (plugin re-register resep Bukkit → `RecipeManager.finalizeRecipeLoading()` → `PlayerList.reloadResources()`) memodifikasi/mengiterasi HashSet advancement SEMUA pemain online yang tidak thread-safe dari foreign region thread, sementara tick pemain sendiri mengiterasi set yang sama → `ConcurrentModificationException` di `PlayerAdvancements.flushDirty` → Canvas nge-kick pemain (bug `/mi reload all` — deterministik 3/3 saat ada pemain online). Upstream 26.2 membungkus kedua loop dengan `taskScheduler.scheduleOrExecute` (komentar mereka: tanpa wrapper "would kill any player that is outside the region in context").

2. backported at `8ea7aa08` <- `14553ed3` — **Thread check untuk PlayerAdvancements award/revoke** — build 878
   - **Alasan**: fail-fast guard — award/revoke criterion dari thread asing sekarang melempar exception eksplisit, bukan diam-diam merusak dirty set. Defense in depth untuk #1: sisa caller async yang salah akan terlihat jelas di log, bukan jadi CME kick acak.

3. backported at `e3a14008` <- `9ad41deb` — **Breeding criterion trigger region-threading (Animal.spawnChildFromBreeding + TurtleBreedGoal.breed)** — build 878
   - **Alasan**: `awardStat(ANIMALS_BRED)` + `BRED_ANIMALS.trigger` jalan di thread yang menyelesaikan breeding — bisa di luar region love-causer → pelanggaran thread check / korupsi state criteria. Sekarang dijadwalkan lewat `scheduleOrExecute` (snapshot `fDamage`/`partner` seperti upstream).

4. backported at `8307a5f7` <- `021409f8` — **Fox breeding criterion trigger region-threading (FoxBreedGoal.breed)** — build 878
   - **Alasan**: fix yang sama seperti #3 untuk jalur fox breeding, dengan partner-snapshot local seperti upstream.

5. backported at `dd954440` <- `66e84257` — **ServerLevel.getLocalPlayers(selector[, maxResults]) overloads + usages (LightningBolt, EnderDragonFight)** — build 878
   - **Alasan**: loop pemain 256-block LightningBolt dan loop `validPlayer` EnderDragonFight mengiterasi daftar pemain GLOBAL (bisa berisi pemain di luar region → thread check). Overload region-local baru memastikan iterasi hanya pemain lokal region tersebut.

6. backported at `db3b096c` <- `989ae18b` — **Entity selector region-bounds thread-check fix** — build 878
   - **Alasan**: bounding box selector yang cukup besar sampai memotong batas region membuat overload `getEntities` berbasis AABB kena thread check. Sekarang koleksi lewat overload predicate + cek intersect AABB manual (entitas di luar box tetap tersaring).

7. backported at `249aba58` <- `8aba8c2b` — **Criterion trigger region-threading races** — build 879
   - **Alasan**: beberapa criterion fire di luar thread pemain: `PLAYER_HURT_ENTITY` (jalur hurt + shield-block — "indirect damage sources" bisa beda thread), `THROWN_ITEM_PICKED_UP_BY_ENTITY` (`getGlobalPlayerByUUID` di-override ServerLevel untuk ambil dari full player list → pemain bisa out-of-region), `CURED_ZOMBIE_VILLAGER` (conversion starter bisa out-of-region). Ditambah guard `ensureTickThread` di funnel `SimpleCriterionTrigger.trigger` dan `ServerRecipeBook.addRecipes/removeRecipes`. Hunk LightningBolt di-skip (sudah disupersede #5). Adaptasi bentuk 26.1.2: binding `instanceof`, guard ditaruh SESUDAH early-return `disableCriterionTrigger` (26.1.2 menaruh config check di method base — penempatan ini mereplikasi perilaku efektif 26.2), package `advancements/criterion`.

8. backported at `3f9903c5` <- `d8b03895` — **mid-tick tasks excluded from random-tick iteration (ServerChunkCache)** — build 880
   - **Alasan**: loop random tick memanggil `moonrise$executeMidTickTasks()` tiap 8 iterasi — reentrancy hazard di chunk system. Di-comment sesuai upstream; mid-tick tasks tetap jalan via 3 call site `ServerLevel.tick` (diverifikasi ada di 26.1.2) — tidak ada fitur yang mati.

9. backported at `a0fb4168` <- `72e34530` — **pearl data null-level crash fix (EnderPearls)** — build 880
   - **Alasan**: `spawn()` membaca entri `"level"` data pearl dengan `orElseThrow()` — world yang dihapus antar-run crash SEBELUM graceful-skip null existing bekerja. diganti `map()/orElse(null)` sehingga `LOGGER.error` + `return` existing aktif. Edit source Canvas langsung (bukan patch).

10. backported at `84c1be06` <- `98102b62` — **tamable cross-region teleport guard (canTeleportTo)** — build 880
   - **Alasan**: `canTeleportTo()` bisa memuat chunk / cek collision di luar region boundary → crash. Hunk B di-port: `getBlockStateIfLoaded` (null-safe) + skip `noCollision` kalau AABB target bukan di region current (`isTickThreadFor(Level, BlockPos)` — overload diverifikasi ada di moonrise 26.1.2). Hunk A (`maybeTeleportTo` chunk-loaded guard) sudah ada di basis Folia — lihat "Already present".

11. backported at `d62d80a9` <- `29615ea1` — **connection disconnect tick guard (RegionizedServer + RegionizedWorldData)** — build 880
   - **Alasan**: Folia tidak pernah menambahkan cek Paper #13616, jadi koneksi yang dijadwalkan disconnect tetap di-tick. Guard `handleConnectionDisconnectOnNextTick` (field verified di Connection.java 26.1.2) ditambahkan ke kedua loop tick koneksi. Bagian `0005-Canvas-RegionizedWorldData.patch` upstream di-skip — struktur class itu hanya ada di 26.2 (policy (a)).

12. backported at `6e320867` <- `9d9403bc` — **Leashable region-threading race guards** — build 880
   - **Alasan**: `restoreLeashFromSave` bisa bekerja pada delayed leash info yang menunjuk entitas/posisi OUT of region → `getOrCreateKnot`/`setLeashedTo` melempar exception. Kedua cabang kini mewajib `TickThread.isTickThreadFor` (overload Entity + Level/BlockPos verified ada di moonrise 26.1.2). Port langsung, bentuk tree identik dengan pre-fix 26.2.

13. backported at `2ef5aa8c` <- `2b498431` — **fail-hard player save crashes with context** — build 880
   - **Alasan**: `saveAll` memanggil `this.save(player)` tanpa penjagaan — exception save mati diam/abstrak. Kini dibungkus try/catch: Throwable → `CrashReport` berisi nama pemain + `fillCrashReportCategory` + UUID → dilempar ulang sebagai `ReportedException`. Diadaptasi-around optimasi save Canvas 26.1.2 (iterasi local-player + `maxPerTick`).

14. backported at `abdb089b` <- `0edfd9d1` — **excessive-velocity region-bounds prevention** — build 880
   - **Alasan**: entitas dengan velocity berlebih bisa terbawa melewati batas region → crash/kontaminasi. Guard di `Entity` movement (setelah `maybeBackOffFromEdge`): jika velocity >= 30 block dan `isTickThreadFor(Level, Vec3, Vec3, int)` false → warn + `setDeltaMovement(Vec3.ZERO)` + return. Digerbangi flag config baru `regionScheduler.preventExcessiveVelocityMoveOutOfRegion` (**default false** = default upstream — opt-in; guard aktif hanya bila di-set true di config).

15. backported at `e25d2442` <- `d5553b6f` — **scoreboard global-tick ownership allowance** — build 881
   - **Alasan**: 3 check reset strict (`resetAllPlayerScores`/`resetSinglePlayerScore`/`listPlayerScores`) melempar exception saat global tick memiliki pemain (disconnect handling). Helper `tryThreadCheckScoreHolder` membiarkan ServerPlayer yang di-own global tick lolos (holder non-entity tetap di-check). `RegionizedServer.isGlobalTickThread` verified ada di 26.1.2.

16. backported at `e3a7d4bf` <- `843d9d71` — **null-score guard getPlayerScoreInfo** — build 881
   - **Alasan**: `PlayerScores.get(objective)` itu `@Nullable` — tree hanya guard lookup `PlayerScores`-nya, tapi tetap membungkus Score yang mungkin null ke `ReadOnlyScore`. Kini Score diekstrak + null-check sebelum wrapping (adapted ke `io.canvasmc.canvas.world.scores.ReadOnlyScore` 26.1.2).

17. backported at `3f6183fa` <- `ddc374bb` — **Creaking home-pos region-threading guards** — build 882
   - **Alasan**: `hurtServer` + cek protectorheart membaca `getHomePos()` lintas region → bisa crash/aneh. Hunk 1: home-pos out-of-region = bypass (fallthrough ke super). Hunk 2: `isTickThreadFor(level(), homePos)` gate sebelum `getBlockEntity` (blok treated-as-air out-of-region,semantik "generic reference" upstream — komentar dipertahankan).

18. backported at `1f58a0b7` <- `11f9083d` — **path-navigation out-of-region target filter** — build 882
   - **Alasan**: tanpa thread check, mob (kuda — laporan MagnoliaMC) bisa "menghapus diri" saat pathfinding ke target di luar region. Loop target kini menyaring `isTickThreadFor(level, pos)` SEBELUM `EntityPathfindEvent` (target out-of-region tidak diteruskan ke event). if di-expand per upstream.

19. backported at `77a52374` <- `df0f2ebb` (#295) — **respawn-stage player-update crash** — build 882
   - **Alasan**: pemain di-refresh per scan 20-tick; pemain yang keluar dalam jendela itu saat stage END membuat naga → iterasi `dragonEvent.getPlayers()` bisa crash. `updatePlayers()` + reset counter disisipkan sebelum iterasi (hunk sources upstream ternyata renumbering-noise; isi nyata di hunk 0004).

20. backported at `ebcebcd0` <- `ed2a35d0` — **world-shutdown exception scheduling + volatile teleport fields** — build 882
   - **Alasan**: error uncaught di WORLD shutdown thread memanggil `stopServer()` langsung di thread itu → shutdown salah thread. Kini dijadwalkan via `RegionizedServer.addTask` (global tick). Field teleport-transfer `canvas$lastTeleportOrigin`/`canvas$teleportingToDimension` → `volatile` (read lintas thread saat region transfer). Import sudah ada di 26.1.2.

21. backported at `e90946da` <- `1771aead` — **MC-261810 firework low-propulsion fix (FireworkRocketEntity.onBelowWorld + config `vanillaFixes.mc261810`)** — build 883
   - **Alasan**: firework rocket yang menempel entitas dibuang `onBelowWorld()` padahal entitas tempelnya masih di tick-region yang sama → boost putus ~1 tick. Override skip discard saat flag config ON (**default false** = default upstream — opt-in) + entitas tempel di region (`isTickThreadFor(Entity)` overload verified). Flag masuk Part `UpstreamFixes` (pola bare-field, konsisten sibling `mc*`).

22. backported at `a18b4afe` <- `649a3c36` — **EnderDragon velocity-packet filter (ServerEntity)** — build 883
   - **Alasan**: naga yang di-summon via command (atau edge-case first world load) tidak pernah menerima velocity packet → wing-flapping di client terlihat abnormal cepat sampai kena hit. EnderDragon ikut daftar filter motion-packet (bersama ShulkerBullet/EyeOfEnder/Squid/ItemEntity) + komentar item 5. Re-indent komentar kosmetik upstream di-skip.

23. backported at `ced8a6f9` <- `4920e986` (#279) — **ActivityArrayMap hashCode/iterator fixes** — build 916+
   - **Alasan**: class util map Canvas (turunan Leaf brain-collections): hashCode salah, equals/iterator内部 rapuh (SimpleEntry, remove() iterator tak support). Ketiga file utama verified BYTE-IDENTIK antara parent 26.2 dan tree 26.1.2 → versi post-fix diambil verbatim ke `src/sources/java`; package-info dapat `@NullMarked` (jspecify sudah dipakai di source set itu).

24. backported at `900c9352` <- `97d6fd44` (#272) — **LevelStorageSource concurrent resources map** — build 916+
   - **Alasan**: `LevelDirectory.resources` HashMap diakses banyak region thread saat world-list/storage → `Maps.newConcurrentMap()` (komentar upstream dipertahankan).

25. backported at `d53016b7` <- `e197fc98` — **block-destroy progress hanya ke local players** — build 916+
   - **Alasan**: broadcast destroy-progress mengiterasi FULL player list (semua world/region) hanya untuk filter dimensi; pemain out-of-region memang tidak bisa melihat block-nya → `getLocalPlayers()`.

26. backported at `27cfebb8` <- `28c7ab99` — **async-teleport login/logout hard ISE** — build 916+
   - **Alasan**: `canvas$ensureCanTeleportAsync` kini hard-throws `IllegalStateException` untuk ServerPlayer saat login (`suppressTrackerForLogin`) / logout (`hasDisconnected`) — kedua state itu tidak boleh di-silence lewat path soft TeleportValidationException: teleport async di sana merusak pemain parah / orphan region. Field API verified ada di 26.1.2.

27. backported at `6b109c5b` <- `f569db16` (#297) — **PlayerList playersByName concurrent map** — build 918
   - **Alasan**: map `playersByName` di-akses region thread sementara list utama dimutasi thread lain → `ConcurrentHashMap` (komentar upstream dipertahankan).

28. backported at `b81137b4` <- `5f5bb692` — **bstats build number lenient** — build 918
   - **Alasan**: `buildInfo.buildNumber().getAsInt()` melempar exception saat info versioning absen (build non-CI); upstream pakai `orElse(-1)`. Edit satu baris + line `paper-patches/base/0001-Rebrand.patch` (line count tetap; applyAllPatches memverifikasi — tak ada tooling regen untuk paper-patches/base).

30. backported at `b3273862` <- `d3519838` — **watchdog full-exit on shutdown + volatile tick rate (PARTIAL)** — build 907
   - **Alasan**: watchdog Folia 26.1.2 spin `continue` saat server stop (thread tidak pernah exit bersih); guard `RegionShutdownThread.canvas$isShutdown() → return` + `!TickRegions.started → continue` (field publik tree; 26.2 punya method hasStarted — adaptasi). `CURRENT_TICK_RATE`/`CURRENT_TIME_BETWEEN_TICKS` → `volatile` (nama konstanta tree `DEFAULT_TICK_TIME_NANOS`). guard null `getServer()` DIPERTAHANKAN (keamanan 26.1.2). BAGIAN yang di-skip: rewiring parameter affinityConfig — file scheduler 26.2 (`canvas.threadedregions.SchedulerUtil` dst.) tidak ada di 26.1.2 (struktur `canvas.tick` beda).

31. backported at `392bfa9b` <- `4ad5c341` — **JsonRCP region-threading (ADAPTED)** — build 907
   - **Alasan**: call management-thread (JSON-RPC) jalan di thread region salah. Executor: `submit()` → `CompletableFuture.supplyAsync/runAsync(..., RegionizedServer.getInstance()::scheduleToOrExecute)`. SaveEverything: → `SaveAllCommand.triggerSaveEverything(...)` + assume-success (komentar upstream dipertahankan). ADAPTASI: `autosaveSafe*` (API RegionizedServer 26.2) tidak ada di 26.1.2 → helper dibungkus ke jalur `saveAll` region-ticket yang sudah terbukti di branch. Bagian AT (`jsonRpcServer` public) di-skip — tidak direferensikan hunk ini.

29. backported at `b902febc` <- `0c7cdcea` (#311) — **biome fiddle-distance formula fix (BiomeManager)** — build 918
   - **Alasan**: bound max-law `Math.max(d+fiddle, |d-fiddle|)` + `<` strict membuat corner salah survive prune loop → seleksi biome di border chunk keliru. Formula upstream: bound min `max(0, |d|-fiddle)` + `<=` (3 blok dikonversi). Patch tool-generated.
## Deploy status

- Build 877 (`26.1.2.build.877-stable`, commit `6c82a99e`) — first deployed fork build
  (the reload-kick wrapper). Boot clean, 0 errors, reload smoke clean.
- Build 878 (`26.1.2.build.878-stable`, commit `db3b096c`) — adds the advancement
  thread checks (`8ea7aa08`), breeding criterion triggers (`e3a14008`, `8307a5f7`),
  `getLocalPlayers` overloads + usages (`dd954440`) and the entity-selector fix
  (`db3b096c`). Boot clean (0 errors, all plugins enabled), reload smoke clean.
- Build 879 (`26.1.2.build.879-stable`, banner commit `83bbc1b` = docs HEAD captured
  at versioning time; code identical to `249aba58`) — adds the criterion trigger race
  fixes (`8aba8c2b`). Boot clean: 0 errors, 0 guard exceptions.
- Build 880 (`26.1.2.build.880-stable`) — adds the Tier-2 batch (entries 8-14:
  `3f9903c5`, `a0fb4168`, `84c1be06`, `d62d80a9`, `6e320867`, `2ef5aa8c`, `abdb089b`).
  Velocity prevention is config-gated (default off = upstream default).
- Build 881 (`26.1.2.build.881-stable`) — adds the scoreboard deltas (`e25d2442`, `e3a7d4bf`). LIVE.
- Build 882 (`26.1.2.build.882-stable`) — adds Tier-3 batch A (`3f6183fa`, `1f58a0b7`, `77a52374`, `ebcebcd0`). LIVE.
- Build 883 (`26.1.2.build.883-stable`) — adds Tier-3 batch B (`e90946da`, `a18b4afe`). LIVE.
- Build 917 (`26.1.2.build.917-stable`, commit e688d41c) — wave-1 (entries 23-26). LIVE — first
  build under the git-derived number scheme (876 + commits-since-base). Incident note: a stale
  `local-SNAPSHOT` jar was briefly deployed by an alphabetical glob mistake and removed;
  build.sh now prints the exact jar path. Release `latest` = build 917 (run #8).
- Build 907 (`26.1.2.build.907-stable`) — scheme B first full-fork build: wave-2a (`6b109c5b`,
  `b81137b4`, `b902febc`) + wave-2b (`b3273862`, `392bfa9b`) on top of 917. Number = 876 + 31
  Backport commits (docs/CI pushes no longer bump it — build-cache stays effective).
- Numbering/cache correction (2026-12-10): build 917 = LAST scheme-A build (total
  commits). Scheme B (Backport-only) restarts the number at **905** (876+29) — the
  number "goes down" from 917, semantically honest (number = fixes on top of
  upstream). CI cache slimmed to build-cache ONLY: the deps+paperweight entries
  measured net-negative (run #7 lean 4.2min vs run #8 all-caches-hit 7.4min —
  restore+re-verify of ~4.6GB cost more than the upstream setup it saved).
- Player-side live test of the reload-kick scenario: **pending** (needs a logged-in
  player; idle players don't dirty the advancement sets, so the old bug can't fire).
- Tooling note: `build.sh` runs `applyAllPatches` and `createPaperclipJar` as separate
  gradle invocations — combined in one graph they trip a validation problem
  (`:applyAllPatches` uses `:canvas-api:generateApiVersioningFile` output without a
  declared dependency).

## Already present on this branch (do not re-backport)

- `68f14c11` (CAS task notify) — 26.1.2's `AffinitySchedulerThreadPool.notifyTasks` ALREADY uses
  `markedWithTasks.compareAndSet(false, true)` + `changed`-gated unpark (identical to upstream's
  post-fix shape; arrived via the Folia base / the `a21b3eb3` backport era). Verified in tree.
- `98102b62` hunk A (`maybeTeleportTo` chunk-loaded guard) — already in the Folia base
  (byte-identical comment + `getChunkIfLoaded(x >> 4, z >> 4)` check, tree line ~283). Only
  hunk B (`canTeleportTo`) was ported.
- `2624a2dc` (CraftServer#updateResources fix) — its substantive hunk (the PlayerList
  `scheduleOrExecute` wrapper) IS entry 1 (`6c82a99e`); the commit's other touched file
  (0007-Purpur-Ender-Chest) is index-line-only noise (verified). Nothing left to port.
- `e5b85ba6` (allow async iteration of objectives) — already present via a DIFFERENT shape in
  26.1.2: `292d3f0f` + Folia base removed the iterate/getOrCreate checks; `ScoreAccess.get()` is
  `synchronized` (tree line ~132); `getPlayerScoreInfo` carries "no need for thread check, this is
  read only"; team reads use snapshot-copy `Entry(newTeamsByName, ...)` (tree lines ~318-355);
  `scoresByName` is a ConcurrentHashMap. The upstream async-allow intent is fully covered.

`abd7a65b` precipitation opt fixes · `f0d763aa` typo fixup · `292d3f0f` scoreboards
fix · `a21b3eb3` notifyTasks optimization · `c089fbc5` (454bf1) · `1a0c49d3` randoms
fixup · `453a372d` collisions config restoration · `02195868` FancyNPCs incompat fix.

## Skipped (with reason)

- `3d5c3d14` (startup crash, worlds with no overrides) — **cannot occur in 26.1.2**: the NPE
  lives in 26.2's redesigned `PerWorldDistanceConfig` (record over `LockedReference<Integer>`,
  `getValue() == -1` unboxes null). 26.1.2's version (`canvas-server/src/sources/java/.../PerWorldDistanceConfig.java`)
  uses `AtomicInteger` with a `-1` sentinel — `.get()` is never null, no unboxing comparison exists.
- `0d4958ba` (nullable canvasWorldData in Projectiles, #314) — **already present + policy (a)**:
  26.1.2's `Projectile.setPos` already null-guards `getCurrentWorldData()` ("if current world data
  is null, we may be async or on startup thread" — verified, single usage site, guarded). The
  `CanvasRegionizedWorldData.getCanvasWorldData()` structure the upstream fix adapts does not exist
  in 26.1.2 (26.2-only class layout).
- `86aa9cb1` (clear teleport transfer state on failed precheck) — **policy (a)**: the 26.2 target
  mechanism doesn't exist in 26.1.2 — `clearRegionTransferState()`/`regionTransferState`/
  `transferStateLock` are absent (grep-verified), and 26.1.2's transfer fields
  (`canvas$lastTeleportOrigin` etc., Entity.java:4614) are set AFTER both precheck call sites
  (4513/4561) — a failed precheck cannot leave stale state here. The `ed2a35d0` volatile-field
  hardening (entry #20) covers the cross-thread aspect that does exist.
- `332533c7` (waypoint transmitter NPE) — **policy (a)**: `shouldScheduleBasedOnDistance` does not
  exist anywhere in 26.1.2 (grep-verified); the fix targets 26.2's waypoints-rewrite structure
  (`LivingEntity` vs `ServerPlayer` transmitter casts in the new Canvas file).
- `92e2858d` (initialize lastSave at player creation) — **not applicable**: the bug it fixes
  (26.2's `lastSave = MinecraftServer.currentTick` tick-based init vs the nanoTime autosave loop =
  unit mismatch) does not exist here — 26.1.2's Folia base uses the `LAST_SAVE_ABSENT`
  (Long.MIN_VALUE) placeholder + an explicit check in saveAll, and every write is nanoTime-based
  (PlayerList:295 join-init, :488 save-path, ServerPlayer:205 field). Porting the 26.3
  simplification = risk-without-benefit on a proven save path.
- `681ece82` (unloadWorldAsync name lowercasing) — **policy (a)**: `unloadWorldAsync` is itself a
  Canvas API added by 26.2's `paper-patches/base/0002-Region-Threading.patch` (with 26.2's
  `io.canvasmc.canvas.WorldUnloadResult`) — the METHOD is absent from 26.1.2 (grep-verified;
  the enum itself exists in canvas-api). The `worlds.get(name)` → `getWorld(name)` lowercasing
  fix has no target here.
- `9584ea5c` (enchant command cap 255) — **policy (a)**: it modifies the `enchantCommand.uncapMaxLevel`-gated
  line; 26.1.2's `EnchantCommand.java` has NO Canvas enchant-command config lines (grep-verified) — the
  target line does not exist here.
- `54115b94` (category parsing `upper`) — **policy (a)**: `MobCapsSubCommand.java` does not exist in
  26.1.2 (the mob-caps command is 26.2 feature `a7d7a7b6`, itself out of fix scope).
- `3697b18a` (BlockPos.containing in command execution) — **policy (a)**: `AbstractCommandExecution.java`
  does not exist in 26.1.2 (command system restructured in 26.2 by `f9549a2d`).
- `d64886d6` (run callback when scheduling failed) + `66e05fb3` (CSEs not throwing runtime
  exception) — **policy (a)**: both live in `AbstractCommandExecution.java` (Canvas async command
  scheduler) — same absent-command-system situation as `3697b18a`; 26.1.2 has no equivalent
  scheduling-callback code to patch.
- `41de6d49` (Folia packet ordering "with latest upstream") — **not applicable**: the bug needs the
  immediate-send path enabled; 26.1.2's `Connection.send` has it DISABLED by the Folia connection
  fixes (`if (false && connected && (InnerUtil.canSendImmediate...` — tree line ~481), so ALL sends
  go FIFO through `pendingActions` + `flushQueue()` — the out-of-order race cannot occur here.
- `2e7ac271` (expand watchdog output) — **policy (a)**: touches `canvas-api/build.gradle.kts.patch` +
  `canvas-server/build.gradle.kts.patch` (26.2 build-file patch structure — absent in 26.1.2) and
  extends the 26.2 canvas-rewritten watchdog file (107-line patch-provided version); 26.1.2's
  watchdog = Folia base file.
- `4fee475d` (uppercase brand name in watchdog) — **policy (a)**: the "DO NOT REPORT THIS TO
  PAPER/FOLIA...CANVAS" message it fixes does not exist in 26.1.2's Folia-based
  FoliaWatchdogThread (grep-verified empty) — it belongs to 26.2's watchdog rewrite.
- **DEFERRED (user decision 2026-12-10)** — `a008767c` + `f3209ecb` (bossbars thread-safe pair):
  NOT a hunk-port — 26.2 restructured BossEvent into an immutable `VanillaBossData` record inside a
  `LockedReference` + 7 `compareAndSet*` methods (+165 lines), and CraftBossBar switched to the new
  accessors. 26.1.2's baseline diverged (Paper-adventure-style accessors; CustomBossEvent already
  carries its own `Sets.newConcurrentHashSet() // TODO do better` mitigation). Porting = full
  reimplementation of the bossbar stack on a different baseline + runtime risk on a
  player-visible feature. Revisit if a concrete bossbar race shows up or after a 26.2 rebase.
- `ecfb582a` (task self-link during cursor iteration of mid-tick tasks) — **policy (a)**: the crash
  surface is 26.2's rewritten scheduler mid-tick cursor loop (`localQueue.insert(cursor)` /
  `adjustedForRunBuffer` gating in the 861-line `threadedregions/scheduler/AffinitySchedulerThreadPool`).
  26.1.2's scheduler (`io.canvasmc.canvas.tick.AffinitySchedulerThreadPool`) has no cursor loop and no
  `insert(` calls (verified by grep) — the mechanism does not exist here. Mid-tick task reentrancy in
  26.1.2 is addressed by the `d8b03895` port (#8).

- Base upgrades & mergers: `7acc9c38` (Update to 26.2), `b6502c3f`/`31fb4ac8`/`85fc1417`
  (merger work), `0a392f3c`/`1fc99621` (patch application), `3e7736fa` (Folia 26.2 pull),
  `4c842889`/`4944078a` (Folia#391), `6a4e150e` (Leaf pull) — these define the 26.2
  baseline, not standalone fixes.
- Patch reorganization: `4b2c7fb9`, `3b777a77` layout moves, `b8080fea`, `f9549a2d`,
  `14d80c9e`, rebuild/`reorg` commits — 26.2-only structure; porting their fixes means
  re-hunking onto the 26.1.2 layout (done case-by-case above).
- Features/configs (not fixes): `a7d7a7b6`, `caecb9e0`, `45a770dd`, `454bf18f`
  (already backported via `c089fbc5`), `de20a49a`, `0b9141e5`, `992acfc9`, `497a5408`,
  `612d903b`, `2d8cd129`, `0530aafa`, autosave series (`c9f3420a`, `64a540a9`,
  `04163ee7`, `b34c0499`, `039ccc02`, `1ba18455`, `0b867e60`), annotation/cleanup
  series (`99e56c33`, `42ab9439`, `1862e7ff`, `893ae793`, `de00322c`, `2106ac2b`,
  `d9900696`, `9f088ffe`, `6f8af538`, `b8080fea`...), `[ci-skip]`/docs (`63d2b8b8`,
  `360a92fc`, `dfabb3a4`, `e637ef9a`, `1cd67b98`, `1449d011`, `f6567b27`, `5ece10e3`).

## Backport queue (triaged from the 284 commits `ver/26.1.2..ver/26.2`)

- **Tier 1 — advancement/criteria/threading:** COMPLETE (9ad41deb ✓, 021409f8 ✓, 66e84257 ✓, 989ae18b ✓, 8aba8c2b ✓; scoreboard trio ✓✓ — d5553b6f + 843d9d71 ported, e5b85ba6 already-present).
- **Tier 2 — crashes/region threading:** COMPLETE — ~~`d8b03895`~~ ✓ · ~~`72e34530`~~ ✓ ·
  ~~`98102b62`~~ ✓ (hunk B) · ~~`29615ea1`~~ ✓ · ~~`9d9403bc`~~ ✓ · ~~`2b498431`~~ ✓ ·
  ~~`0edfd9d1`~~ ✓ · ~~`68f14c11`~~ already present · ~~`3d5c3d14`~~ / ~~`0d4958ba`~~ /
  ~~`ecfb582a`~~ skipped (see Skipped, evidence-based).
- **Tier 3 — concurrency/misc: TRIAGED COMPLETE (wave-1 + wave-2a + wave-2b).** Original list follows
  for reference: `4920e986` ActivityArrayMap hashCode · `97d6fd44`
  LevelStorageSource concurrent map · `1771aead` MC-261810 · `ddc374bb` creaking
  Folia fix · `649a3c36` dragons flap speed · `332533c7` waypoint NPE (check
  dependency on the 26.2 waypoints rewrite first) · `4ad5c341` JsonRCP ·
  `41de6d49` packet ordering (check upstream dependency) · `54115b94` category
  parsing · `2624a2dc` updateResources API · `9584ea5c` enchant cap · `28c7ab99`,
  `11f9083d`, `86aa9cb1`, `e197fc98`, `ed2a35d0`, `d64886d6`, `66e05fb3`, `a008767c`
  + `f3209ecb` (bossbars pair), `2e7ac271`, `d3519838`, `4fee475d`, `5f5bb692`,
  `0c7cdcea` (#311), `f569db16` (#297) — each needs an applicability check against the 26.1.2
  layout before porting. Batch A DONE: ~~`11f9083d`~~ ✓ · ~~`ddc374bb`~~ ✓ · ~~`df0f2ebb`~~ ✓ ·
  ~~`ed2a35d0`~~ ✓ · ~~`86aa9cb1`~~ skip-(a) · ~~`332533c7`~~ skip-(a).
  Batch B DONE: ~~`1771aead`~~ ✓ · ~~`649a3c36`~~ ✓ · ~~`9584ea5c`~~ skip-(a) ·
  ~~`54115b94`~~ skip-(a) · ~~`3697b18a`~~ skip-(a) · ~~`2624a2dc`~~ already-present (entry 1).
  Wave-1 DONE: ~~`4920e986`~~ ✓ · ~~`97d6fd44`~~ ✓ · ~~`e197fc98`~~ ✓ · ~~`28c7ab99`~~ ✓ ·
  ~~`d64886d6`~~ skip-(a) · ~~`66e05fb3`~~ skip-(a).
  Wave-2a DONE: ~~`f569db16`~~ ✓ · ~~`5f5bb692`~~ ✓ · ~~`0c7cdcea`~~ ✓.
  Remaining wave-2b (7): `4ad5c341` JsonRCP · `41de6d49` packet ordering · `a008767c`+`f3209ecb`
  bossbars pair · `2e7ac271` watchdog output · `d3519838` watchdog shutdown · `4fee475d` watchdog
  brand. Preliminary: `2e7ac271`/`4fee475d` look policy-(a) (26.1.2's watchdog is the Folia base
  file; the canvas watchdog rewrite + brand message are 26.2-only) — confirming.
