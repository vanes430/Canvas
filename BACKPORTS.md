# Backports log (`ver/26.1.2`)

This branch is based on upstream `abd7a65b` (= Canvas 26.1.2 build 876, the exact
source of the server jar this fork runs). It receives selected **bug-fix backports
from `ver/26.2`** so the server can stay on 26.1.2 while picking up important fixes.

Rules for this fork:

- One backport per commit, message style: `Backport <what> from 26.2 (<upstream id>)`.
- Every critical backport / patch-API change must be **built locally, live-tested on
  the server, and deployed via a panel restart** before it counts as done.
- Build: `BUILD_NUMBER=<n> JAVA_HOME=<jdk25> ./gradlew applyAllPatches && BUILD_NUMBER=<n> ./gradlew createPaperclipJar`
  (or just `../build.sh` — wrapper that auto-increments the build number).
  Java 25 required; git identity must be configured — the patch tooling commits
  internally. **Always set a numeric `BUILD_NUMBER`** (877+ for post-876 builds):
  without it the version becomes `26.1.2.local-SNAPSHOT`, and the `local` token
  breaks version parsers downstream (AuraSkills `VersionUtils` died with
  `NumberFormatException: "local"` while loading skills).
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

## Backport stream

One entry per fork commit, in order, until the queue is exhausted.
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
- Player-side live test of the reload-kick scenario: **pending** (needs a logged-in
  player; idle players don't dirty the advancement sets, so the old bug can't fire).
- Tooling note: `build.sh` runs `applyAllPatches` and `createPaperclipJar` as separate
  gradle invocations — combined in one graph they trip a validation problem
  (`:applyAllPatches` uses `:canvas-api:generateApiVersioningFile` output without a
  declared dependency).

## Already present on this branch (do not re-backport)

`abd7a65b` precipitation opt fixes · `f0d763aa` typo fixup · `292d3f0f` scoreboards
fix · `a21b3eb3` notifyTasks optimization · `c089fbc5` (454bf1) · `1a0c49d3` randoms
fixup · `453a372d` collisions config restoration · `02195868` FancyNPCs incompat fix.

## Skipped (with reason)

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

- **Tier 1 — advancement/criteria/threading:** COMPLETE (9ad41deb ✓, 021409f8 ✓, 66e84257 ✓, 989ae18b ✓, 8aba8c2b ✓; scoreboard trio d5553b6f/e5b85ba6/843d9d71 DEFERRED — diverged from this branch's own 292d3f0f scoreboard backport; revisit only on a concrete bug).
- **Tier 2 — crashes/region threading:** `ecfb582a` task self-link mid-tick crash ·
  `d8b03895` mid-tick tasks during random tick · `68f14c11` CAS task notify ·
  `98102b62` tamable cross-region teleports · `9d9403bc` leashables race ·
  `0edfd9d1` velocity escaping regions · `2b498431` fail hard on player save crashes ·
  `3d5c3d14` startup crash (no world overrides) · `72e34530` pearl data crash ·
  `0d4958ba` nullable canvasWorldData in projectiles · `29615ea1` disconnect state.
- **Tier 3 — concurrency/misc:** `4920e986` ActivityArrayMap hashCode · `97d6fd44`
  LevelStorageSource concurrent map · `1771aead` MC-261810 · `ddc374bb` creaking
  Folia fix · `649a3c36` dragons flap speed · `332533c7` waypoint NPE (check
  dependency on the 26.2 waypoints rewrite first) · `4ad5c341` JsonRCP ·
  `41de6d49` packet ordering (check upstream dependency) · `54115b94` category
  parsing · `2624a2dc` updateResources API · `9584ea5c` enchant cap · `28c7ab99`,
  `11f9083d`, `86aa9cb1`, `e197fc98`, `ed2a35d0`, `d64886d6`, `66e05fb3`, `a008767c`
  + `f3209ecb` (bossbars pair), `2e7ac271`, `d3519838`, `4fee475d`, `5f5bb692`,
  `0c7cdcea` (#311), `f569db16` (#297), `df0f2ebb` (#295) — each needs an
  applicability check against the 26.1.2 layout before porting.
