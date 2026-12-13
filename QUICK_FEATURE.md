# Ringkasan Fitur & Perbaikan — Canvas `ver/26.1.2` (Build 985)

> Panduan cepat berbahasa santai untuk **admin server Minecraft** (tanpa istilah coding Java).  
> Status dokumen: **Build 985** (mencakup seluruh perbaikan dari build 877 s.d. 985).

---

## 1. Ringkasan 30 Detik

Server ini adalah versi modifikasi (*fork*) dari **Canvas 26.1.2** (berbasis Folia) yang **tetap berjalan di Minecraft 26.1.2** — jadi semua plugin Folia 26.1.2 milikmu tetap cocok tanpa perlu upgrade versi Minecraft — tetapi sudah membawa **109+ perbaikan stabilitas, anti-crash, dan optimasi performa** yang diambil dari:
- **Canvas 26.2 & 26.3** (perbaikan resmi terbaru),
- **Lophine** (perbaikan khusus Folia untuk portal, tiket chunk, dan keamanan paket), dan
- **Magnolia/Filter** (perlindungan plugin lintas-region, diagnostik hang, dan perbaikan *sleeping* mesin).

Intinya: **stabilitas & performa rasa versi baru, tanpa risiko ganti versi Minecraft.**

---

## 2. Optimasi Performa yang Sudah Masuk

- **Brewing stand, furnace, dan campfire tidur lebih cerdas (hemat CPU tanpa macet):**
  - Mesin yang sedang menganggur otomatis "tidur" agar tidak membuang CPU setiap tick.
  - Perbaikan penting: sekarang brewing stand dan furnace **tidak akan ketiduran saat masih punya bahan & bahan bakar yang siap diproses**, dan campfire/furnace/brewing stand langsung bangun begitu diubah oleh plugin.
- **Nether portal & manajemen chunk jauh lebih ringan:**
  - Ketika banyak player atau mob masuk Nether Portal bersamaan (misalnya di farm portal), permintaan load chunk tujuan digabungkan menjadi satu — mencegah *lag spike* mendadak.
  - Pembaruan tiket chunk (*chunk ticket*) yang tidak perlu kini dilewati dan tidak lagi saling mengunci (*blocking*) antar-region, sehingga TPS per region jauh lebih mulus.
- **Hopper, farm XP (`fastOrbs`), item & chest jauh lebih ringan:**
  - **Perbaikan bug `fastOrbs` (farm XP):** saat mode `fastOrbs` aktif, bola XP tidak lagi kehilangan XP berlebih dan penggabungan orb lebih stabil sehingga farm XP padat jauh lebih ringan.
  - **Hopper lebih hemat CPU:** hopper mengingat peti/wadah di sebelahnya tanpa mencari ulang terus-menerus, dan melewati pencarian item/container di area kosong per bagian chunk.
  - **Item drop & broadcast container lebih hemat:** item di tanah lebih cepat melewati jenis item lain saat menggabung, chest/GUI hanya memproses slot yang benar-benar berubah, dan peti ber-loot-table tidak memicu pengecekan sia-sia saat tidak punya loot table.
- **Desa (POI), jarak village & pekerjaan villager lebih mulus:**
  - Pembacaan jarak desa tidak lagi saling mengunci seluruh world antar-region, dan pencarian POI (titik penting desa) jauh lebih cepat.
  - Villager yang mencari meja kerja (*job site*) langsung melewati pencarian bila chunk-nya belum dimuat atau tidak ada villager lain yang bersaing.
- **Pengurangan kerja berulang di tiap tick region:**
  - Pengambilan data world, waktu tick region, dan pengecekan thread entity dipangkas pengulangannya sehingga jalur panas (*hot path*) server lebih enteng.
- **Kalkulasi biome diperbaiki:**
  - Memperbaiki bug bawaan 26.1.2 yang sebelumnya bisa membuat pengecekan biome meleset dan lebih boros.

---

## 3. Perbaikan Stabilitas & Anti-Crash (Khusus Folia)

### Perlindungan dari Plugin yang Melanggar Aturan Multi-Region
Di server Folia, setiap wilayah (*region*) berjalan di thread sendiri. Plugin yang sembarangan mengubah data player/chunk dari thread lain bisa membuat item korup, duplikasi, atau server crash. Fork ini menambahkan penjagaan di titik-titik paling rawan:
- **Inventaris & equipment player**, akses **chunk**, daftar **chunk yang sudah dikirim ke client**, **hewan di bahu** (*parrot/shoulder entity*), **scoreboard**, **advancement**, **recipe**, dan **chat interaktif plugin** (*conversation API*).
- Paket nakal dari client yang menargetkan blok/entity di luar region player (pick-item, structure/jigsaw/test block, spectate) kini langsung ditolak dengan aman.

### Teleport, Portal, Ender Pearl, Respawn Anchor & Unload World Lebih Aman
- **Tidak nyangkut / hilang player saat pindah world atau unload world:** proses unload world kini membersihkan entity dengan rapi dan menunggu semua region selesai tanpa *hang*.
- **Tidak lagi kick *"moved too quickly"* saat baru join** setelah teleport.
- **Respawn Anchor aman lintas region:** charge anchor selalu dicek ulang dan dikurangi di region milik anchor itu sendiri (tidak bisa hilang/dobel).
- **Nether Portal & Ender Pearl akurat:** tiket chunk portal selalu dipasang di titik portal sebenarnya, dan Ender Pearl tidak lagi mendarat meleset atau error saat world tujuan sudah dihapus.

### Anti-Memory Leak & Deteksi Plugin Penyebab Lag/Freeze
- **Watchdog kini langsung menyebut nama plugin penyebab freeze!** Saat suatu region macet atau proses mematikan plugin (*disablePlugins*) menggantung lebih dari 15 detik, log crash/watchdog akan menampilkan daftar lock dan **nama file `.jar` plugin** yang terlibat — jauh lebih mudah dicari pelakunya.
- **Anti-kebocoran memori:** entity yang sudah dihapus tidak lagi meninggalkan sisa task terjadwal, dan **Spark profiler** kini merekam thread region dengan lebih akurat.
- **Shutdown lebih bersih:** saat server sedang berhenti, permintaan manajemen/RPC baru langsung ditolak agar shutdown tidak nyangkut.

### Perbaikan Gameplay Vanilla
- **Raid & Ender Dragon:** timer raid berjalan konsisten; bagian tubuh Ender Dragon dan daftar player di pertarungan naga tidak lagi error/desync; peluru Shulker yang masuk portal tidak bikin error.
- **Perintah & mekanik vanilla:** `/spreadplayers` lebih akurat di koordinat negatif, `/clone` menjaga timing redstone dengan benar, reload datapack/plugin (`/mi reload all`, dsb.) tidak lagi membuat player ter-kick massal.
- **Anti salah kick & slot player:** batas kecepatan buka buku/drop item kini memakai waktu nyata (tidak ikut meleset saat TPS turun), dan hitungan batas maksimum player (`max-players`) kembali akurat seperti vanilla.

---

## 4. Pengaturan Config yang Perlu Diketahui Admin

Semua pengaturan di bawah ini berada di file konfigurasi Canvas (`config/canvas-server.yml`).

### 1) `regionScheduler.guardSeverity` — Audit Plugin Sebelum Produksi!
Karena build 958–960 menambahkan penjagaan baru untuk **inventaris player**, **chunk**, dan **sent-chunk**, plugin lama yang belum 100% ramah Folia bisa terdeteksi melanggar aturan region.
- **`LOG` (Disarankan untuk tahap uji / staging):** server tetap berjalan, tetapi mencatat peringatan lengkap di console setiap kali ada plugin yang mengakses inventaris/chunk dari thread yang salah. Pakai mode ini dulu untuk melihat plugin mana yang bermasalah.
- **`THROW` (Disarankan setelah semua plugin bersih):** langsung memblokir panggilan ilegal dengan error agar data inventaris/chunk tidak rusak diam-diam.
- **`SILENT`:** mengabaikan peringatan (tidak disarankan untuk jangka panjang).

### 2) `regionScheduler.preventExcessiveVelocityMoveOutOfRegion` (Default: `false`)
- **Fungsi:** Mencegah entity/player yang terdorong dengan kecepatan ekstrem (mis. TNT cannon raksasa atau bug knockback plugin) melompat keluar batas region dalam satu tick dan memicu crash/error region.
- **Kapan dinyalakan (`true`):** Nyalakan jika servermu punya item/skill knockback super kencang, meriam TNT besar, atau sering melihat error entity keluar region di log. Biarkan `false` untuk survival standar.

### 3) `vanillaFixes.mc261810` (Default: `false`)
- **Fungsi:** Memperbaiki bug vanilla (MC-261810) di mana roket kembang api (*firework rocket*) yang ditembakkan saat terbang dengan Elytra di bawah batas void bisa bertahan tidak semestinya.
- **Kapan dinyalakan (`true`):** Nyalakan jika ingin perilaku roket di bawah void lebih bersih/rapi (misalnya di server End/void-flying). Biarkan `false` jika ingin 100% sama persis dengan perilaku vanilla bawaan.

---

## 5. Cara Pasang & Persyaratan

1. **Wajib Java 25** (disarankan JDK 25 / GraalVM 25).
2. **Unduh JAR terbaru:** Ambil file `canvas-paperclip-26.1.2.build.<nomor>-stable.jar` dari halaman **GitHub Releases** (rilis bernomor `build-<nomor>` dengan label **Latest**).
3. **Ganti file JAR server:** Hentikan server, backup world/config, ganti file `server.jar` lama dengan JAR Paperclip baru, lalu jalankan seperti biasa.
4. **Kompatibilitas plugin:** Server ini berbasis **Folia (multi-region)**. Pastikan plugin yang dipasang memiliki dukungan **Folia** (`folia-supported: true`) — plugin Paper/Purpur biasa yang tidak mendukung Folia tidak akan berjalan di sini.
5. **Tips upgrade aman:** Uji dulu di server staging dengan `regionScheduler.guardSeverity: LOG` untuk memastikan semua pluginmu aman sebelum dipasang ke server produksi.
