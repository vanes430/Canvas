# Why Choose This Fork Over Stock Canvas 26.1.2 / Folia?

> **Target:** Minecraft **26.1.2** · **Baseline:** Canvas `ver/26.1.2` (stock build 876 → **build 1095**, **219+ verified backports**)  
> **Drop-in compatible** with your existing 26.1.2 worlds, configs, and Folia plugins — no Minecraft version upgrade required.

Stock **Canvas 26.1.2** froze its 26.1.2 branch early, leaving dozens of Folia region-threading bugs, plugin-safety gaps, and high-impact optimizations in newer **Canvas 26.2 / 26.3**, **Lophine**, and **Magnolia**. This fork brings those proven fixes and optimizations back to **26.1.2** — one tested commit at a time.

---

## Side-by-Side Comparison

| Feature / Area | Stock Canvas 26.1.2 | This Fork (`ver/26.1.2`) |
|---|---|---|
| **Async Plugin Protection** | Missing region guards on player inventory writes, `Chunk.getHandle()`, sent-chunk API, and interactive chat | **Full `TickGuard` protection** across player inventory, chunk handles, sent-chunk API, shoulder entities, scoreboards, advancements, and recipes |
| **World Unloads & Teleports** | Can hang on world unload, lose players in transit, or kick *"moved too quickly"* on join; `/tp` can drop rotation or read stale cross-region state | **Bulletproof unloads & teleports** — clean entity cleanup, region-safe `/tp` & async teleport rotation/velocity preservation, placement re-entrancy guards, 1-tick out-of-region teleport deferral, accurate post-teleport/portal events, and region-safe respawn anchors |
| **Block-Entity Sleeping** | Brewing stands can fall asleep with fuel/items ready; API changes don't wake campfires/furnaces | **Smart sleeping** — furnaces, brewing stands, and campfires only sleep when truly idle and wake immediately on API/inventory changes |
| **Hoppers & Item Merging** | Re-searches empty sections, re-looks up adjacent containers, and re-attempts failing transfers every cooldown; slow item merge scans | **Section-aware hopper & item optimizations** — caches adjacent containers, memoizes failed hopper transfers (`TrackedStackList` + `StackHolder`), skips empty chunk sections, and filters item merge candidates by item type |
| **XP Farms (`fastOrbs`)** | `fastOrbs` drops excess XP on award and skips merges cleanly only half the time | **Fixed `fastOrbs`** — preserves full XP amounts, prevents overflow, and merges fast orbs reliably every 2 ticks |
| **Village & POI Contention** | World-wide monitor lock blocks all regions on village distance reads/ticks; slow POI scans | **Lock-free village distance reads** + non-blocking updates, fast bitset/column-cached POI searches, and unloaded/no-competitor job-site skips |
| **Nether Portal Chunk Loads** | Portal farms trigger duplicate chunk-load storms and keep portal destination chunks loaded for non-players | **Coalesced portal chunk loads** + accurate portal ticket placement + player-only portal destination tickets + non-blocking ticket updates |
| **Network & Connections** | Flushes/writes packets one by one on the event loop; blocking Netty waits on disconnect/protocol switch; single giant join tab-list packet | **Batched packet writes & flush consolidation** — non-blocking Netty protocol switches/closes, chunked join tab-list packets (200/packet), 600-tick config timeout, and keepalive burst dedup |
| **Hang & Freeze Diagnostics** | Generic watchdog stack traces without naming the culprit | **Pinpoint crash/hang reports** — prints held locks, deadlock chains, and the exact **plugin `.jar` names** behind a stuck region or shutdown hang |
| **Chunk I/O, Light & Palettes** | Saves unchanged chunks loaded from disk; allocates new LZ4 buffers per save; double-copies light packets; reads section palettes via DFU codecs; blocks on cross-region `isChunkGenerated` | **Unchanged chunk save skip** + ThreadLocal LZ4 buffer reuse, zero double-copy light packets, faster/fixed snapshot sky light, per-region light batching, direct palette reads + compact `ZeroBitStorage`, combined heightmaps, and non-blocking `isChunkGenerated` |
| **Crafting, Recipes & Items** | Uncached crafter lookups, linear recipe scans, repeated `LootContext` / max-stack-size / `hasItemMeta()` checks | **Per-region 64-entry crafter cache** + ingredient-count recipe grouping, copy-on-write `RecipeMap`, enchantment tick/effect fast-paths, cached `MAX_STACK_SIZE`, and `hasItemMeta()` fast-path |
| **Scheduled & Random Ticks** | Priority-queue overhead on scheduled ticks; full per-block random-tick rolls; unindexed game-event sections & repeated ticker lookups | **Bucketed scheduled tick queues** + geometric random-tick pick scheduling (with swapped-section & mid-loop bounds safety), cached block-entity tickers, and per-section game-event indexing |
| **Chunk Tickets & Spawning** | Scans all tickets for expiry; blocks on in-tick updates; drops save tickets on merge/split; clamps group spawns to chunk edges | **Due-tick chunk ticket expiry** + non-blocking in-tick updates, save ticket handoff across region merges/splits, and un-clamped `NaturalSpawner` group spawn chunk lookup |
| **Resting Entities & Physics** | Re-runs full travel/physics on idle mobs & dropped items, re-checks unchanged equipment/effects, and allocates `BlockPos`/`AABB`/`Optional` garbage on movement & inside-block walks | **Resting entity & allocation-free physics** — `StackHolder` equipment-check skip, resting item/mob travel skip (`RestFingerprint` + section-swap wake), frozen/empty-effect skips, and allocation-free supporting-block, `InsideBlockScan`, and intersected-block walks |
| **Vanilla & Folia Bugfixes** | Pre-26.2/26.3 baseline; vulnerable to Paper #13586/#13536 container dupes, cancelled-bow ammo loss, and MC-73719 `NoAI` Ender Dragon desync | **139+ upstream, Leaf, DivineMC & Magnolia fixes** (Paper #13586/#13536 dupes, Paper #12123 bow ammo, skeleton horse trap NPE, MC-270656 wind-charge fall distance, MC-152094 End City ship, MC-73719 `NoAI` Ender Dragon, sword-blocking leaks, stale passengers, reverted-block XP/snapshots, chained end crystals, virtual item-meta containers, region pause/sprint & double-precision tick timing, sculk/death-loot/pearl/`/spreadplayers`/criterion/anchor/wither-rose & `RegionProfiler` split fixes) |

---

## Performance Highlights

- **Network & Packet Batching:** Batches consecutive connection packet writes, consolidates Netty flushes outside reads and across region packet drains, lazily queues non-flushed packets, and splits large join player-list updates into 200-entry packets.
- **Hoppers & Item Drops:** Hoppers cache adjacent containers (including double chests), memoize failed push/pull transfers via `TrackedStackList` + `StackHolder`, reuse suck-in checks, and skip empty chunk sections for item/container-entity searches. Dropped items filter merge targets by item type before running raycasts.
- **Containers & Loot Tables:** Container broadcasts skip unchanged slots and reuse a single lazy slot copy; chests without a loot table skip unnecessary loot-table unpacking.
- **Smart Block-Entity Sleeping:** Furnaces, brewing stands (only sleeping when slot fuel is empty), and campfires only sleep when no work is possible and wake up reliably when modified by players or plugins.
- **Lock-Free Village Distance & Fast POI Searches:** Eliminates the world-wide village-distance monitor bottleneck across regions, accelerates POI lookups with bitsets and per-column caching, and skips villager job-site scans when chunks are unloaded or uncontested.
- **Coalesced Nether Portal Loads & Non-Blocking Tickets:** High-throughput portal farms share a single in-flight chunk-load request, portal destination tickets are kept loaded only for players/viewers, and non-critical ticket updates avoid blocking other regions.
- **Recipes, Crafters, Enchantments & Items:** Groups crafting recipe lookups by ingredient count, caches up to 64 crafter recipes per region (invalidating cleanly on recipe changes), skips enchantment tick/effect work and `LootContext` allocations when no matching effect components exist, caches item `MAX_STACK_SIZE`, and adds a fast-path for `CraftItemStack#hasItemMeta()`.
- **Chunk I/O, Light, Heightmaps & Palettes:** Skips saving unchanged chunks loaded from disk, reuses ThreadLocal LZ4 buffers across saves, eliminates double copies in light packets, fixes and speeds up chunk snapshot sky light, batches light updates per region tick, reuses the level palette factory, reads chunk section palettes directly without DFU codecs, compacts all-zero `PalettedContainer` reads to `ZeroBitStorage`, combines `LevelChunk` heightmap updates, caches each tick thread's last full chunk, and makes off-region `isChunkGenerated` checks non-blocking.
- **Entity AI & Block Searches:** Skips section-level block searches for mobs and sensors when a section cannot hold the target block, skips nitwit villager POI job scans, and skips baby/adult sensors on non-baby mobs.
- **Rails, Cactus & Custom Maps:** Rewrites powered/activator rail propagation up to 4× faster while keeping vanilla order, pre-checks cactus survival before growth, and skips `MapItem#update()` for custom plugin maps without `CraftMapRenderer`.
- **Scheduled Ticks, Random Ticks & Block-Entity Tickers:** Buckets scheduled ticks by trigger tick and priority in `LevelChunkTicks`, uses geometric pick-index random-tick scheduling (attaching swapped sections and safely handling mid-loop ticking-list growth/shrink), caches block-entity ticker lookups, and indexes game-event listener registries per chunk section.
- **Chunk Tickets & Group Spawning:** Expires chunk tickets on the exact tick they are due, defers non-blocking claimed chunk ticket updates to their owning tick thread, hands save tickets over cleanly across region merges/splits, and resolves `NaturalSpawner` group spawn chunks without clamping to chunk edges.
- **Resting Entities, Equipment & Allocation-Free Physics:** Skips empty effect ticks and zero frozen-tick writes, skips unchanged equipment checks via `StackHolder` in-place mutation tracking, skips resting item physics and caches sign update tags, skips resting mob travel via `RestFingerprint` (waking cleanly on section swaps/direct writes), reuses supporting-block `Optional`s and `InsideBlockEffectApplier` recorded effects, eliminates allocations in `findSupportingBlock`, `InsideBlockScan`, box-free inside-block pre-checks (`canvas$noInsideEffect`), and intersected-block walks, and trims redundant `Entity` movement/fire checks.
- **Hot-Path Cleanup & Biome Fix:** Reduces redundant per-region world-data, tick-count, and entity-thread lookups, and fixes the 26.1.2 biome pruning bound bug.

---

## Stability & Anti-Crash Highlights

- **Region-Safe Plugin API Guards:** Blocks or logs off-region calls on player inventory writes, chunk handles, sent-chunk queries, shoulder entities, scoreboards, advancements (including `CraftMagicNumbers.loadAdvancement`), `CraftOfflinePlayer#getRespawnLocation` (bypasses cross-thread block validation), and conversation input before silent data corruption occurs.
- **Safe Teleports, Portals, Pearls & World Unloads:** Prevents world-unload hangs, lost players during async teleports, cross-region respawn-anchor charge races (with corrected `moonrise$areChunksLoaded` bounds order), `PathNavigation.tick()` out-of-region lookups, `AbstractArrow` mid-tick portal continuation, and off-region client packet exploits (pick-item, structure/test/jigsaw blocks, spectate); preserves rotation/velocity on `/tp` & relative async teleports, refuses re-entrant teleports during placement, defers out-of-region plugin teleports by 1 tick, and fires post-teleport/portal events on the live placed entity.
- **Non-Blocking Netty & Connection Hardening:** Removes blocking Netty waits on protocol switches and disconnects, moves `jsonRpcServer.tick()` to the single-threaded global tick, times out stalled configuration-stage clients after 600 ticks, and deduplicates out-of-order keepalive log/kick bursts.
- **Memory-Leak & Shutdown Safety:** Clears retired entity tasks, fixes Spark region-thread profiling, rejects late management RPC tasks on shutdown, and adds a 15-second `disablePlugins` hang watcher.
- **Pinpoint Watchdog Reports:** When a region stalls, watchdog/crash logs identify the blocking locks and the exact **plugin `.jar` files** involved.
- **Cross-Region State & Gameplay Correctness:** Fixes the Paper #13586 and #13536 container/rooted-dirt item duplication bugs, preserves bow/crossbow ammo when `EntityShootBowEvent` is cancelled (Paper #12123), fixes skeleton horse trap NPE/CME, fixes MC-270656 wind-charge fall distance and MC-152094 End City ship generation, fixes MC-73719 (`NoAI` Ender Dragon part positioning and teleport/retrack sync), closes remaining cross-region gaps in sculk catalysts/shriekers, death loot, ender pearls, `/spreadplayers`, criterion triggers, respawn-anchor charge consumption, and 100-tick cross-region wither roses, fixes `RegionProfiler` split successor lookups, revalidates live chunk block state for ticking block entities, preserves region pause/sprint state across merges and splits with double-precision tick timing, makes `RecipeMap` copy-on-write and fixes shapeless recipe matching, fixes sword-blocking component leaks, cleans up stale vehicle passengers, prevents XP leaks and snapshots block entities on reverted block changes, validates chained end-crystal explosions, keeps disarmed tripwires static, marks item-meta virtual containers as non-world, restricts nearby block sounds/events to region-local players, and guards cross-region wolf anger, environment attribute sampling, goat ram targets, and full structure/test/jigsaw block areas.

---

## Admin Config Guide (`canvas-global.yml`)

1. **`regionScheduler.guardSeverity`** *(Staging tip: start with `LOG`, then switch to `THROW`)*  
   Because builds 958–960 add new region guards on **player inventory writes**, **chunk handles**, and **sent-chunk APIs**, legacy plugins that touch these off-region will be caught. Run **`LOG`** on staging first to spot offending plugins in console, then switch to **`THROW`** in production to prevent silent corruption.
2. **`regionScheduler.preventExcessiveVelocityMoveOutOfRegion`** *(Default: `false`)*  
   Enable (`true`) if your server has extreme knockback items, large TNT cannons, or plugins that launch entities across region boundaries in a single tick.
3. **`vanillaFixes.mc261810`** *(Default: `false`)*  
   Enable (`true`) to fix vanilla bug MC-261810 (firework rockets lingering when fired with an Elytra below the void). Leave `false` for strict vanilla parity.

---

## Drop-In Install & Requirements

- **Java:** **Java 25** required (JDK 25 / GraalVM 25 recommended).
- **Download:** Grab `canvas-paperclip-26.1.2.build.<N>-stable.jar` from **GitHub Releases** (numbered `build-<N>` releases; the newest build carries the **Latest** badge).
- **Upgrade:** Stop your server, back up your worlds and configs, swap the server JAR, and start normally.
- **Plugin compatibility:** Requires **Folia-compatible** plugins (`folia-supported: true`).
- **Full technical changelog:** See [BACKPORTS.md](BACKPORTS.md) for every backported commit, build number, and verification note.
