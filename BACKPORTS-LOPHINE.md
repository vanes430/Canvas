# Backports from Lophine (`LophineLabs/Lophine`)

> **Hub:** [BACKPORTS.md](BACKPORTS.md) · **Previous campaign:** [BACKPORTS-26.3.md](BACKPORTS-26.3.md)  
> **Source:** [`LophineLabs/Lophine`](https://github.com/LophineLabs/Lophine) (`ver/26.3` @ `3c738f5a`, GPL-3.0) · **Base:** `21413a42` (build 952) · **Status:** COMPLETE (7/7 selective Folia items triaged)

| Outcome | Count |
|---|---:|
| Backported fixes & optimizations | 5 (builds 953–957) |
| Deferred / optional | 2 (`0016`, `0111`) |

---

## Backported (5)

| Build | Lophine Patch | Fork | Status | Summary |
|---:|---|---|---|---|
| **953** | `0008` | `d87c6977` | `DONE` | Fix ticket lock upper-bound calculation & iterate all spanned ticket sections in `ChunkHolderManager` |
| **954** | `0007` | `1b557872` | `DONE` | Track `FoundRectangle.foundOrigin` and place nether portal ticket on `foundOrigin` / `targetPos` |
| **955** | `0161` | `97478a53` | `DONE` (partial) | Guard 7 open off-region packet handlers in `ServerGamePacketListenerImpl` (3 sites already covered in 26.1.2) |
| **956** | `0163` | `7bd71950` | `DONE` | Add non-blocking `blockForUnacquirable` overload for periodic/drain ticket updates (preserving build 949 `846f94a9`) |
| **957** | `0027` | `351b4ed7` | `DONE` (adapted) | Coalesce in-flight nether portal search chunk loads via `PortalSearchChunkLoadCoordinator` |

> Full per-commit rationale and adaptation notes are in the git commit messages (`git show <fork-hash>`).

---

## Deferred / Optional (2)

| Lophine Patch | Status | Reason |
|---|---|---|
| `0016` | `DEFERRED` | Optional, wide scope (19 brain/memory files); partial overlap with build 938 (`AllayAi`) and Magnolia `ac49f8d6`. Audit per-file if needed later. |
| `0111` | `DEFERRED` | `RegionizedTaskQueue` queue TTL optimization (`referenceTTL` CAS); overlaps Magnolia chunk-ticket rework. Revisit only if ticket churn persists after `0163`. |

---

## License & Attribution

All items in this log are ported under **GNU General Public License v3.0 (GPL-3.0)** from [`LophineLabs/Lophine`](https://github.com/LophineLabs/Lophine) (`ver/26.3`). Patches `0007`, `0008`, `0161`, and `0163` additionally originate from the GPL-3.0 **Anonymous Object** patch series distributed in Lophine.
