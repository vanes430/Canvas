# Backports to Canvas 26.1.2

This branch (`ver/26.1.2`) forks [Canvas](https://github.com/CraftCanvasMC/Canvas) at `abd7a65b` (**Canvas 26.1.2, build 876**) and selectively backports bug fixes and verified optimizations from newer Canvas lines (`ver/26.2`, `main` / 26.3).

> Server admin quick summary: [QUICK_FEATURE.md](QUICK_FEATURE.md) · **Latest build:** 1148 (`1ed43782`) · **Total backports:** 272

## Overview

| Campaign | Source range | Triaged | Backported | Skipped | Already present | Deferred | Log |
|---|---|---:|---:|---:|---:|---:|---|
| **26.2 fixes** | `ver/26.1.2..ver/26.2` (284 commits) | 49 | 32 | 12 | 3 (+1 hunk) | 1 pair (2 commits) | [BACKPORTS-26.2.md](BACKPORTS-26.2.md) |
| **26.3 fixes** | `ver/26.2..main` (103 commits) | 50 | 42 | 7 (8 commits) | — | 1 | [BACKPORTS-26.3.md](BACKPORTS-26.3.md) |
| **26.3 optimizations** | `ver/26.2..main` (separate queue) | 14 | 14 (`846f94a9`, `458a3a18`, `7b701ef3`, `24034fe6`, `c43bd4ac`, `958848ff`, `0bfe3590`, `1d772418`, `070f3a9b`, `b679d034`, `0d51fb8c`, `0b3d2978`, `4f19441f`, `6c907c03`) | — | — | — | [26.3 optimizations](BACKPORTS-26.3.md#optimizations) |
| **Lophine selective fixes** | `LophineLabs/Lophine` `ver/26.3` (`3c738f5a`) | 7 | 5 (builds 953–957) | — | — | 2 | [BACKPORTS-LOPHINE.md](BACKPORTS-LOPHINE.md) |
| **Magnolia selective backports** | `MagnoliaLLC/Canvas` `main` (`8ae7b5e4` + post-rebase `724eb283`, complete — Batches 01-16) | 174 | 158 (builds 958-976, 978-979, 981-983, 987-991, 993, 996-1006, 1007-1032, 1034-1044, 1058-1066, 1067-1075, 1076-1088, 1092, 1096-1103, 1105-1114, 1116-1125, 1128-1139, 1141-1148) | 12 | 2 | 2 | [BACKPORTS-MAGNOLIA.md](BACKPORTS-MAGNOLIA.md) |
| **Leaf selective fixes** | [`Winds-Studio/Leaf`](https://github.com/Winds-Studio/Leaf) PR [#1002](https://github.com/Winds-Studio/Leaf/pull/1002) (`644546ba`, backport of [#965](https://github.com/Winds-Studio/Leaf/pull/965)) + Batch 08C `ver/26.3` patches (`0231`, `0176`, `0278`, `0140`, `0142`, `0205`, `0197`, `0102`) | 9 | 9 (build 1033, builds 1050–1057) | — | — | — | [BACKPORTS-LEAF.md](BACKPORTS-LEAF.md) |
| **DivineMC selective backports** | [`BX-Team/DivineMC`](https://github.com/BX-Team/DivineMC) `ver/26.3` (`b747337`, Batch 08B) | 6 | 5 (builds 1045–1049) | 1 (`0044`) | — | — | [BACKPORTS-DIVINEMC.md](BACKPORTS-DIVINEMC.md) |

## Deferred items (2)

Both require reimplementing a diverged subsystem rather than porting isolated hunks:

| Item | Upstream | Reason | Revisit when |
|---|---|---|---|
| **Bossbar thread-safety** | `a008767c` + `f3209ecb` | 26.2 rewrote `BossEvent` around an immutable record + `LockedReference`; 26.1.2 already has a concurrent set mitigation. | Concrete bossbar race appears, or rebase ≥ 26.2 ([details](BACKPORTS-26.2.md#deferred-1-pair-2-commits)) |
| **Map-holder tracking rework** | `fd6328d3` (2,337 lines) | Depends on Canvas's global map autosave (absent in 26.1.2). | Rebase ≥ 26.2 ([details](BACKPORTS-26.3.md#deferred-1)) |

## Status legend

- **`DONE`** — backported cleanly. `(adapted)` or `(partial)` notes structural adjustments for 26.1.2.
- **`SKIP`** — not applicable to 26.1.2 (policy-a: depends on ≥ 26.2 APIs/classes; cannot occur; or non-fix/revert). Evidence is collapsed under each log.
- **`ALREADY-PRESENT`** — equivalent fix already exists in 26.1.2 (via Folia base or earlier commits).
- **`DEFERRED`** — applicable in principle, but requires subsystem reimplementation.

## Contributing a backport

1. **One fix per commit:** `Backport <summary> from <source> (<upstream-hash>)`.
2. **Coverage policy:** backport every portable fix; only skip when (a) target code only exists above 26.1.2, (b) already present, or (c) not a fix (chore/undocumented revert).
3. **Never hand-write patch hunks:** edit the applied tree (`canvas-server/src/minecraft/java/` and/or `paper-server/src/main/java/`), then regenerate patches via `fixupMinecraftSourcePatches` + `rebuildMinecraftSourcePatches` (or the `PaperServer` equivalents; see `rbp.sh`).
4. **Build numbers (Scheme B):**
   ```text
   BUILD_NUMBER = 876 + count("^Backport" commits since abd7a65b)
   ```
   Build with `build.sh` on JDK 25 (`applyAllPatches` and `createPaperclipJar` must run as separate Gradle invocations). Docs/CI commits do not bump `BUILD_NUMBER`. Always pass a numeric `BUILD_NUMBER` — `local-SNAPSHOT` breaks downstream version parsers.
