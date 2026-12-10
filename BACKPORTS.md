# Backports hub (`ver/26.1.2` fork)

Branch based on upstream `abd7a65b` (= Canvas 26.1.2 **build 876** — the exact source of the
server jar this fork runs). This fork receives **bug-fix backports** from newer upstream lines
so the server stays on 26.1.2 while picking up important fixes.

## Campaign status

| Campaign | Source | Triaged | DONE | Skipped/NA | Already present | Deferred | Pending | Status |
|---|---|---|---|---|---|---|---|---|
| **26.2** | `ver/26.2` (284 commits `ver/26.1.2..ver/26.2`) | 49 fixes | 31 | 13 | 3 (+1 hunk) | 2 | 0 | **CLOSED** → full log: [BACKPORTS-26.2.md](BACKPORTS-26.2.md) |
| **26.3** | `main` (103 commits `ver/26.2..main`) | 50 fixes + 14 opts + ~20 upstream/chore | 24 | 4 | — | — | 22 fixes (+14 opts = separate user decision) | **ONGOING** → full log: [BACKPORTS-26.3.md](BACKPORTS-26.3.md) |

Current LIVE build: **931** (`26.1.2.build.931-stable`, commit `8309ddd8`).

## Rules

- **One fix per cycle** (user, 2026-12-10): port -> commit -> build -> deploy -> boot-verify ->
  next. No long batches (breakage attribution + untested surface per restart).
- **Coverage policy** (user, 2026-12-10): backport EVERY fix that is portable — no skips on
  difficulty/divergence grounds. Valid skips only: **(a)** depends on APIs/classes/mechanisms
  that only exist above 26.1.2 (document the missing piece), **(b)** result already present in
  the base or an existing backport (document evidence). Divergent shapes are ADAPTED, not skipped.
- **Docs in English.** Mapping style (in the per-campaign logs):
  ``upstream -> fork-commit -> build-N -> STATUS — reason`` — one line per fix, processing order;
  full detail lives in each fork commit message.
- One backport per commit: `Backport <what> from <source> (<upstream id>)`.
- Build: `build.sh` (JDK 25; runs `applyAllPatches` + `createPaperclipJar` as SEPARATE gradle
  invocations — combined graphs trip a validation problem). **Build number scheme B**:
  `BUILD_NUMBER = 876 + count of "Backport" commits since abd7a65b` — deterministic from git
  history (local == CI for the same HEAD); docs/CI pushes do NOT bump it (keeps the gradle
  build-cache effective — version churn regenerates versioned sources and invalidates compile
  caches; measured: CI run #8 all-caches-hit 7.4 min vs run #7 lean 4.2 min). Never build without
  a numeric BUILD_NUMBER: the version becomes `26.1.2.local-SNAPSHOT` and the `local` token breaks
  downstream version parsers (AuraSkills `VersionUtils` died with `NumberFormatException: "local"`
  while loading skills).
- **Patches are tool-generated, never hand-written**: edit the applied tree
  (`canvas-server/src/minecraft/java/` and/or `paper-server/src/main/java/`) -> run
  `fixupMinecraftSourcePatches` + `rebuildMinecraftSourcePatches` (and/or the `PaperServer`
  equivalents; see `rbp.sh` / `prepare_for_patch_roulette.sh`). Hand-written hunks only apply via
  fuzzy context matching and drift from the tool's line numbering.
- Deploy: root `server.jar` = self-contained Paperclip -> replace with the fresh build, move the
  old `versions/26.1.2/canvas-26.1.2.jar` aside (re-extracts on boot), restart via
  `scripts/panel_restart.py` (PANEL_KEY = per-session env only, never stored).
- Boot verification = `Done (` + **zero new ERROR/WARN** (benign pre-existing WARNs excluded:
  DamageIndicator scoreboards, FAWE snapshot, MineSkin key, SkinsRestorer API, Essentials
  self-built, packetevents update-check, CurrenciesAPI, ViaVersion, and the CanvasMC
  "unknown build channel" probe WARN (transient HTTP status probe against the Canvas API for
  local build numbers - seen once on build 922 across 30+ clean boots; benign).
- Patch layers: `canvas-server/minecraft-patches/base/*.patch` (plain git patches on the
  Folia-settled tree) + `minecraft-patches/sources/**/*.java.patch` (patch-roulette `+_` format;
  minus-side line numbers reference the applyUpstream+base tree state). Paper side:
  `canvas-server/paper-patches/base/` + `paper-patches/files/`.

## Deploy status

- Builds **877-883** (scheme-A/manual numbering era): 877 = the reload-kick wrapper (`6c82a99e`);
  878 = 26.2 entries 2-6; 879 = `8aba8c2b`; 880 = the 7-fix Tier-2 batch; 881 = scoreboard
  deltas; 882 = batch A; 883 = batch B. All booted clean, 0 errors.
- Build **917** (commit e688d41c, scheme A = 876+total-commits): wave-1 fixes (ActivityArrayMap,
  LevelStorageSource, destroy-progress, teleport ISE). Incident note: a stale `local-SNAPSHOT`
  jar was briefly deployed by an alphabetical-glob mistake and removed; build.sh now prints the
  exact jar path.
- Scheme switch (2026-12-10): build 917 = LAST scheme-A build. Scheme B (876 + Backport-only
  count) restarted numbering at **905** (CI run #10) — the number "goes down", semantically honest
  (number = backported fixes on top of upstream 876). CI cache slimmed to build-cache ONLY
  (deps+paperweight entries measured net-negative).
- Builds **907-921** (scheme B, one fix per cycle, each deployed + boot-verified): 907 = wave-2a/2b
  (playersByName CHM, bstats lenient, biome formula, watchdog partial, JsonRCP adapted);
  908-921 = the 26.3 campaign Done entries (see BACKPORTS-26.3.md). Current LIVE = **921**.
- CI/CD: `.github/workflows/build-latest.yml` — every push to `ver/26.1.2` builds and
  DELETE+RECREATES the `latest` release (date always fresh) with the paperclip jar.
- Player-side live test of the reload-kick scenario: **pending** (needs a logged-in player; idle
  players don't dirty the advancement sets, so the old bug can't fire).
