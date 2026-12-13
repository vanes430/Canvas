# Backports to Canvas 26.1.2

This branch (`ver/26.1.2`) is a fork of [Canvas](https://github.com/CraftCanvasMC/Canvas)
based on upstream commit `abd7a65b` (Canvas 26.1.2, **build 876**). It selectively
backports bug fixes from newer Canvas lines — first `ver/26.2`, then `main` (26.3) —
so a server can stay on 26.1.2 while still receiving important fixes that were made
for later versions.

Every triaged fix is recorded in a per-campaign log:

| Campaign | Upstream source | Fixes triaged | Backported | Skipped | Already in 26.1.2 | Deferred |
|---|---|---|---|---|---|---|
| 26.2 | `ver/26.2` — 284 commits (`ver/26.1.2..ver/26.2`) | 49 | 31 | 13 | 3 (+1 hunk) | 2 commits (1 paired change) |
| 26.3 | `main` — 103 commits (`ver/26.2..main`) | 50 slots | 41 | 8 items (9 commits) | — | 1 |

Full logs: [BACKPORTS-26.2.md](BACKPORTS-26.2.md) ·
[BACKPORTS-26.3.md](BACKPORTS-26.3.md)

Optimization and upstream/chore commits in the same ranges were triaged
separately from the fix campaigns; see the end of the
[26.3 log](BACKPORTS-26.3.md#optimizations-not-backported-14).

## Reading a log entry

Entries use one consistent format:

```
upstream -> fork-commit -> build-N -> STATUS — what was wrong and what the fix does
```

- **upstream** — short hash(es) of the fix on the newer branch.
- **fork-commit** — the commit on this branch that applies the backport. Its
  commit message carries the full detail: what diverged, what was adapted, and
  what was verified.
- **build-N** — the first release build of this fork that contains the fix.
- **STATUS** — one of:
  - `DONE` — backported. `(adapted)` or `(partial)` notes where the 26.1.2 shape
    of the code differs from the source branch and the port had to be adjusted.
  - `SKIP` — deliberately not backported, with the reason given on the line and
    evidence collected under the entry or in the "Evidence" section:
    the fix targets code that only exists in newer versions, the bug cannot
    occur on this branch, or the commit is not actually a fix (for example an
    undocumented revert).
  - `ALREADY-PRESENT` — 26.1.2 already contained an equivalent fix, arrived at
    independently or through the Folia base.
  - `DEFERRED` — the fix is applicable in principle but requires restructuring
    or reimplementing a subsystem rather than porting hunks. Each deferred item
    documents what is missing here and what would have to happen first.

## Deferred work

Two items were deferred rather than backported, because a faithful port means
reimplementing a subsystem on a diverged baseline:

- **Map-holder tracking rework** (`fd6328d3`, 2,337 lines — see the
  [26.3 log](BACKPORTS-26.3.md#deferred-1)). Its prerequisite — Canvas's global
  map autosave, which replaced Folia's — does not exist in 26.1.2. Revisit
  after a rebase onto 26.2 or newer.
- **Bossbar thread-safety pair** (`a008767c` + `f3209ecb` — see the
  [26.2 log](BACKPORTS-26.2.md#deferred-1-paired-change-2-commits)). 26.2
  restructured `BossEvent` around an immutable record; 26.1.2's baseline
  diverged from that shape. Revisit if a concrete bossbar race appears, or
  after a rebase onto 26.2 or newer.

Everything else in both ranges was resolved as backported, skipped with
evidence, or already present.

## Making a backport

For contributors extending these campaigns to newer upstream ranges:

- **One fix per commit**, subject format:
  `Backport <what> from <source> (<upstream id>)`. No long batches — each fix
  should be attributable and buildable on its own.
- **Coverage policy:** every portable fix is backported. Difficulty or
  divergence alone is not a reason to skip; divergent shapes are adapted. A
  fix is only recorded as not backported when (a) it depends on APIs, classes,
  or mechanisms that only exist above 26.1.2 (the missing piece is documented),
  (b) the result is already present in this branch (evidence documented), or
  (c) it is not a fix at all (upstream/chore commits, undocumented reverts).
- **Patches are tool-generated, never hand-written.** Edit the applied tree
  (`canvas-server/src/minecraft/java/` and/or `paper-server/src/main/java/`),
  then run `fixupMinecraftSourcePatches` + `rebuildMinecraftSourcePatches`
  (and/or the `PaperServer` equivalents; see `rbp.sh` /
  `prepare_for_patch_roulette.sh`). Hand-written hunks only apply through fuzzy
  context matching and drift from the tool's line numbering.
- **Patch layers:** `canvas-server/minecraft-patches/base/*.patch` (plain git
  patches on the Folia-settled tree) and
  `canvas-server/minecraft-patches/sources/**/*.java.patch` (patch-roulette
  `+_` format; minus-side line numbers reference the
  applyUpstream+base tree state). Paper side:
  `canvas-server/paper-patches/base/` + `paper-patches/files/`.
- Campaign logs are kept in English, one line per fix in processing order,
  following the format above.

## Build numbers

Build with `build.sh` on JDK 25. It runs `applyAllPatches` and
`createPaperclipJar` as **separate** Gradle invocations — combined task graphs
trip a validation problem.

Release builds use scheme B:

```
BUILD_NUMBER = 876 + count of "Backport" commits since abd7a65b
```

The number is deterministic from git history (a local build and CI produce the
same number for the same HEAD), and documentation-only commits do not bump it.
This keeps the build cache effective: version churn regenerates versioned
sources and invalidates compile caches.

Never build without a numeric `BUILD_NUMBER`. Without one the version becomes
`26.1.2.local-SNAPSHOT`, and the `local` token breaks downstream version
parsers that expect a numeric build.
