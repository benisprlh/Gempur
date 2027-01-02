# Pengembangan dan riset harian

## 2 Januari 2027 — feedback persiapan permintaan

Kandidat **0.3.48-alpha.1/code51** menangani hanya RuntimeException sinkron dari existing Toast.makeText(...).show() pada awal remote(work,done). Busy guard/busy=true tetap; catch melakukan busy=false sebelum fixedinfo “Persiapan permintaan belum terkonfirmasi”, lalu return bila info normal, sebelum worker.execute. Normal worker/submission/innercatch/typed401/proof/callback tetap byte-identik. Tidak menambah retry/helper/testmethod/newworker/network atau mengubah selfTest/consent/model. [Laporan](development/2027-01-02.md), [riset](development/2027-01-02-research.md).

## 1 Januari 2027 — feedback kegagalan worker tes lokal

Kandidat **0.3.47-alpha.1/code50** menangani hanya RuntimeException yang keluar dari invokasi ProtectionService.selfTest di worker yang sudah diterima. Catch menjadwalkan SATU recovery UI action; hanya bila action berjalan, busy=false dilakukan sebelum fixedinfo “Hasil tes lokal belum terkonfirmasi”. Normal result callback tetap byte-identik di luar try, outer submission-rejection PR55 tetap. Tidak mengubah selfTest DNS/proof/history/model atau menambah retry/worker replacement/cancel. [Laporan](development/2027-01-01.md), [riset](development/2027-01-01-research.md).

## 31 Desember 2026 — penolakan penjadwalan tes lokal

Kandidat **0.3.46-alpha.1/code49** menangani hanya RejectedExecutionException sinkron pada existing worker.execute tombol “Jalankan tes proteksi aman” di home: busy=false sebelum satu upaya info tetap “Penjadwalan tes lokal belum terkonfirmasi”. Callback accepted selfTest→runOnUiThread→busy=false→normalinfo tetap byte-identik. Tidak menambah retry/worker replacement/cancel/await atau mengubah tes DNS, remote helper PR54, proof/account/history/model. Shared ordinary+private tanpa monitoring/permission baru pada ordinary. [Laporan](development/2026-12-31.md), [riset](development/2026-12-31-research.md).

## 30 Desember 2026 — pemulihan busy pada penolakan worker

Kandidat **0.3.45-alpha.1/code48** menangani hanya RejectedExecutionException sinkron dari invokasi worker.execute pada remote(work,done): busy dikembalikan false sebelum satu upaya info dengan copy tetap “Penjadwalan permintaan belum terkonfirmasi”. Inner worker try/catch, typed401 dan UI callbacks tetap. Toast masih sebelum try; tidak ada retry, executor pengganti, pembatalan task atau perubahan proof/account/history. Berlaku ordinary+private tanpa monitoring baru pada ordinary. [Laporan](development/2026-12-30.md), [riset](development/2026-12-30-research.md).

## 29 Desember 2026 — feedback worker umum tanpa raw exception

Kandidat **0.3.44-alpha.1/code47** mengganti hanya satu existing info pada cabang non-401 generic remote(work,done): title/body tetap “Hasil permintaan belum terkonfirmasi” dengan panduan koneksi, penyimpanan HP dan sinkronisasi server. e.getMessage/null fallback tidak dipantulkan pada callsite ini. Typed401, busy flags, worker/UI scheduling, catchscope, callback/proof/status/accountbinding tetap; work dapat sudah mengubah server/data sebelum throw, bukan not-sent/rollback/no-retry universal. Sharedordinary+private; bukan seluruh UI/log disanitasi atau displayproof. [Laporan](development/2026-12-29.md), [riset](development/2026-12-29-research.md).

## 28 Desember 2026 — feedback pencabutan dan penghapusan tanpa raw exception

Kandidat **0.3.43-alpha.1/code46** mengganti copy pada tiga existing catch info MainActivity: persiapan syncRevocation, response/postprocessing syncRevocation, serta response/postprocessing deleteRemoteAccount. Copy tetap konservatif tanpa e.getMessage/rawexception; catchscope/type/order/return/pinned DELETE/ACK/accountbinding/pendingmarker tetap. Response catch dapat terjadi SESUDAH server revoked/deleted=true, ACK atau sebagian local writes/render/success-info, sehingga hasil keseluruhan belum terkonfirmasi bukan bukti server tidak berubah/rollback/proof dihapus. Cakupan ordinary+private; tidak mengaktifkan monitoring biasa. Generic remote/work error path dan dialog rawmessage lain tetap backlog. [Laporan](development/2026-12-28.md), [riset primer](development/2026-12-28-research.md).

## 27 Desember 2026 — pesan kegagalan cleanup tanpa detail exception

Kandidat **0.3.42-alpha.1/code45** mengganti hanya dua pesan catch existing MainActivity: initial preparation deleteRemoteAccount dan hapus riwayat deteksi lokal kini memakai fixed conservative copy tanpa e.getMessage(). Catch scope/type, urutan stop/pending/account/DELETE dan shutdown/clear/render tetap. Initial failure masih return sebelum DELETE; shutdown throw tetap abort history-clear. History failure dapat terjadi sesudah clear/render sehingga tidak menjanjikan rollback/dataunchanged. Info dapat no-op/throw, bukan semua error/rawdetails seluruh app tersanitasi atau proof storage/OS/server-off. [Laporan](development/2026-12-27.md), [riset](development/2026-12-27-research.md).


## 26 Desember 2026 — feedback stop pada error card privat

Kandidat **0.3.41-alpha.1/code44** memperbaiki hanya listener tombol “Hentikan layanan privat” pada error card tab Deteksi. RuntimeException sinkron dari stopPrivateLocally ditangani dengan fixed conservative info “Penghentian belum terkonfirmasi” lalu return; normal info berada di luar try dan memakai “Penghentian lokal diminta”, tanpa menjanjikan pengiriman berhenti atau data tetap tersimpan. Shared helper/caller lain/proof/history tidak berubah. Info sendiri dapat no-op/throw; ini bukan allcrash/display/OS/server-off proof. [Laporan](development/2026-12-26.md), [riset](development/2026-12-26-research.md).


## 25 Desember 2026 — pencabutan koreksi aplikasi tetap dicoba saat stop melempar

Kandidat **0.3.40-alpha.1/code43** memperkuat hanya MainActivity.stopPrivateLocally: existing runAll mencoba dua callback berurutan PrivateMonitoring.stop lalu AppRiskRepository.clearTemporaryAllowances. RuntimeException stop tidak lagi melewatkan attempt app-clear; tiga array cache UI tetap direset hanya setelah group kembali normal. Keempat caller tetap abort tail pada RuntimeException; pendingRevocation/DELETE/clearRemote yang sesudah helper masih dapat dilewatkan. Public void stop normal masih dapat mengandung handledfalse. Ini bukan semua allowance hilang, layanan OS selesai atau matching server-off proof. [Laporan](development/2026-12-25.md), [riset primer](development/2026-12-25-research.md).

## 24 Desember 2026 — hasil penghentian lokal tidak mengabaikan sharing false

Kandidat **0.3.39-alpha.1/code42** memperbaiki cabang setLocalEnabled(false) agar memakai hasil Boolean disableSharingWithResult existing, bukan public void lalu true. False local-off atau sharing/allowance menimbulkan fixed IllegalStateException sesudah kedua attempt normal; false tidak short-circuit. Dua caller produksi tetap mencoba langkah berikut melalui group existing: full stop pada shared shutdown, info pada recovery aktivasi. History-clear tetap abort saat shutdown throw. Ini bukan rollback, semua allowance hilang atau matching server-off proof. [Laporan](development/2026-12-24.md).

Outer UI group kini tetap mencoba penyimpanan fallback pending pasangan setelah inner lima fase throw; render/sync tetap normal-only dan history-clear tetap abort. Marker attempt bukan matching vault/server-off proof; copy kegagalan fixed “Penghentian lokal diminta”.

## 23 Desember 2026 — cleanup reopt-in sesudah kegagalan vault

Kandidat **0.3.38-alpha.1/code41** membuat endUnresumedSharing tetap mencoba clearAllowances setelah operasi pembuatan/disable vault melempar Exception. Helper produksi baru runCheckedWithCleanup mempertahankan exception operasi sebagai objek yang sama; RuntimeException cleanup berikut menjadi suppressed bila bukan objek primary. Hasil cleanup false hanya mencapai guard existing setelah operasi dan cleanup kembali normal. Token proses tetap null sebelum helper dan aktivasi baru tetap tertahan saat false/throw. [Laporan](development/2026-12-23.md). Ini upaya cleanup, bukan rollback, semua allowance hilang, durability atau matching server-off proof.

Distribusi build juga dipin ke Gradle8.14.9/checksum resmi untuk pembaruan keamanan; validator dan check-evidence memerlukan log versi exact/fresh/hash-bound. Bootstrap JAR/scripts existing tetap. Full pertama263PASS dengan satu lintwarning versi dipertahankan sebagai riwayat, bukan gate source sesudah upgrade; full final dicatat pada laporan.

## 22 Desember 2026 — upaya feedback kegagalan pengaktifan privat

Kandidat **0.3.37-alpha.1/code40** memperkuat catch pengaktifan privat dari UI dengan dua recovery callback existing: setLocalEnabled(false), lalu info dengan copy tetap konservatif. RuntimeException cleanup tidak lagi melewatkan upaya feedback. Original activation exception tetap ditangani seperti baseline; primary agregator adalah recovery RuntimeException pertama, bukan original activation failure. Try dapat gagal sesudah start berhasil, sehingga bukan proof rollback/off. [Laporan](development/2026-12-22.md).

## 21 Desember 2026 — reopt-in menunggu konfirmasi cleanup lokal

Kandidat **0.3.36-alpha.1/code39** menahan pemulihan consent proses ketika cleanup allowance existing mengembalikan false. endUnresumedSharing tetap menjalankan vault.disable lebih dahulu, lalu memerlukan clearAllowances=true sebelum caller menerbitkan local_enabled=true/token baru/activationCommitted. Copy catch pada cabang restoringConsent kini menyatakan persetujuan belum diaktifkan tanpa klaim data tidak dihapus. Ini bukan rollback, proof server-off atau perbaikan seluruh lifecycle/UI. [Laporan](development/2026-12-21.md).

## 20 Desember 2026 — feedback kegagalan tombol penghentian privat

Kandidat **0.3.35-alpha.1/code38** menangani RuntimeException sinkron yang mencapai dua tombol langsung penghentian privat (localToo=true/false) dengan upaya menampilkan pesan tetap yang konservatif. Shared disableAutomaticSharing, lima local attempts, history-clear abort dan tail yang masih dilewatkan saat throw tetap. Ini bukan jaminan dialog terlihat, OS/server-off selesai atau seluruh crash tertangani. [Laporan](development/2026-12-20.md).

## 19 Desember 2026 — upaya penghentian privat dari UI

Kandidat **0.3.34-alpha.1/code37** memakai runAll existing pada disableAutomaticSharing agar RuntimeException satu fase lokal tidak melewatkan attempt lokal berikutnya. Lima callback tetap berurutan: disableSharing, app allowance clear, domain allowance clear, setLocalEnabled(false) bila localToo, lalu stop bila localToo. Tidak mengubah Boolean false menjadi exception atau menambah binding ownership; pending-pair/render/sync sesudah group tetap dilewatkan saat exception diteruskan. [Laporan](development/2026-12-19.md).

## 18 Desember 2026 — hasil cleanup berbagi pada serviceStopped

Kandidat **0.3.33-alpha.1/code36** mempertahankan hasil Boolean penghentian berbagi pada serviceStopped. Caller ini kini memakai disableSharingWithResult existing dan tetap mencoba cancelAlerts sesudah false atau RuntimeException melalui komposisi helper existing. Urutan local-off→sharing→cancel, lock/fence dan API publik void tetap. False bukan rollback atau proof OS/server-off; ownership/queuedSTART/status setelah pilihan baru masih terbuka. [Laporan](development/2026-12-18.md).

## 17 Desember 2026 — upaya stopSelf pada perintah selain START

Kandidat **0.3.32-alpha.1/code35** memakai agregator existing agar RuntimeException pada PrivateMonitoring.stop di cabang pertama onStartCommand tidak melewatkan upaya stopSelf. Cabang tetap mencakup build nonprivat, intent null dan setiap action selain ACTION_START, termasuk ACTION_STOP sah dari tombol/dismiss notifikasi. Dua callback stop→stopSelf mempertahankan urutan dan stopSelf() tanpa startId; START_NOT_STICKY hanya dikembalikan setelah keduanya kembali normal. Bukan perbaikan ownership/queuedSTART atau proof OS/server-off. [Laporan](development/2026-12-17.md).

## 16 Desember 2026 — upaya stopSelf saat izin notifikasi hilang

Kandidat **0.3.31-alpha.1/code34** memastikan RuntimeException pada stop atau penulisan status di permissionLost tidak melewatkan upaya stopSelf. Blok stop→status tetap berurutan, sehingga stop yang melempar tetap melewatkan status; callback stopSelf terpisah tetap dicoba melalui agregator existing. Copy status menyebut penghentian diminta dan pemeriksaan penyimpanan/sinkronisasi. Ini bukan proof queue/grant/OS selesai. [Laporan](development/2026-12-16.md).


## 15 Desember 2026 — upaya teardown layanan setelah exception

Kandidat **0.3.30-alpha.1/code33** memakai agregator produksi existing agar RuntimeException pada shutdown worker atau cleanup pemilik tidak melewatkan upaya teardown berikutnya di onDestroy. Urutan shutdown worker→serviceStopped pemilik→stopForeground pemilik tetap; snapshot ownership serta finally coordinator/super tidak diubah. Ini upaya callback, bukan bukti seluruh cleanup OS selesai atau revokasi server. [Laporan](development/2026-12-15.md).

## 14 Desember 2026 — upaya cleanup pada caller local-off

Kandidat **0.3.29-alpha.1/code32** memakai helper produksi existing agar RuntimeException local-off pada setLocalEnabled(false) dan serviceStopped tidak melewatkan upaya disableSharing; serviceStopped juga tetap mencoba cancelAlerts setelah RuntimeException sharing. Urutan dan lock caller tetap, tanpa fence/ownership baru. Ini upaya setelah entry, bukan bukti seluruh cleanup OS atau revokasi server selesai. [Laporan](development/2026-12-14.md).

## 13 Desember 2026 — cleanup tetap dicoba setelah fallback gagal

Kandidat **0.3.28-alpha.1/code31** memastikan RuntimeException pada fallback local-off/status setelah vault.disable gagal tidak melewatkan upaya cleanup allowance, setelah helper disableSharing dimasuki. Urutan operasi dan cleanup tetap; exception pertama diteruskan sesudah upaya cleanup. Ini bukan jaminan semua caller mencapai helper, seluruh allowance terhapus, atau durable/server-off proof. [Laporan](development/2026-12-13.md).

## 12 Desember 2026 — hasil penyimpanan stop tidak ditimpa sukses

Kandidat **0.3.27-alpha.1/code30** mempertahankan hasil local-off, penghentian grant dan cleanup allowance pada facade stop. False hasil lokal tidak lagi ditimpa status stopped hanya karena disableSharing kembali normal; stopService dan cancellation alert tetap dicoba tanpa short-circuit. Ini hasil operasi lokal, bukan proof OS selesai atau pencabutan server. [Laporan](development/2026-12-12.md).


## 11 Desember 2026 — upaya cancellation per ID notifikasi

Kandidat **0.3.26-alpha.1/code29** memperkuat cancelAlerts privat: ketika NotificationManager tersedia, ketiga ID notifikasi tetap dicoba dalam urutan semula meski salah satu cancel melempar RuntimeException. Helper agregasi yang sama dipakai oleh empat fase stop existing; exception pertama tetap diteruskan setelah upaya tersisa. Ini bukan bukti notifikasi OS terhapus atau penyelesaian seluruh race lifecycle. [Laporan](development/2026-12-11.md).


## 10 Desember 2026 — upaya stop tetap berjalan setelah exception

Kandidat **0.3.25-alpha.1/code28** memperkuat facade stop privat: empat fase local-off, disable sharing, stopService dan cancelAlerts tetap dicoba dalam urutan semula ketika salah satunya melempar RuntimeException. Kegagalan pertama diteruskan setelah upaya tersisa, tanpa mengklaim seluruh cleanup/OS sukses atau durable server-off. [Laporan](development/2026-12-10.md).


## 9 Desember 2026 — guard konteks dispatch unggah

Kandidat **0.3.24-alpha.1/code27** membawa generasi consent, epoch dan expected watch snapshot tick ke dua pemeriksaan dispatch unggah. Guard grant/worker/local yang ada dipertahankan, lalu helper checked completion mengikat konteks consent dan delapan field akun. Snapshot yang sudah usang saat guard ditolak sebelum POST atau parsing ACK; interval finalcheck-to-POST tetap dapat race dan request in-flight tidak dibatalkan. [Laporan](development/2026-12-09.md).


## 8 Desember 2026 — guard konteks dispatch pendamping

Kandidat **0.3.23-alpha.1/code26** membawa generasi consent dan epoch snapshot ke pemeriksaan watch sebelum polling/dispatch notifikasi pendamping. Guard memakai konteks akun lengkap dan menolak snapshot yang sudah usang, termasuk accepted re-opt-in dengan akun/epoch sama. Efek notifikasi tetap di luar context lock; interval setelah guard sampai efek masih dapat race. [Laporan](development/2026-12-08.md).


## 7 Desember 2026 — kedua store allowance tetap dicoba

Kandidat **0.3.22-alpha.1/code25** memakai helper cleanup produksi yang ada agar exception pada cleanup domain tidak melewatkan upaya cleanup aplikasi. Boolean gagal dan status error dipertahankan; ini bukan transaksi atomik atau jaminan semua cleanup sukses. [Laporan](development/2026-12-07.md).

## 6 Desember 2026 — status lokal dan antrean terikat konteks

Kandidat **0.3.21-alpha.1/code24** mengikat publikasi local_only dan sharing_ready ke konteks consent/akun/epoch/instance melalui helper yang sudah ada. Status antrean menggambarkan pemeriksaan terakhir, bukan jaminan keadaan langsung. [Laporan](development/2026-12-06.md).

## 5 Desember 2026 — cleanup allowance setelah write gagal

Kandidat **0.3.20-alpha.1/code23** menambah upaya cleanup allowance pada kegagalan write yang sudah terikat konteks, dengan fence aktivasi selama efek berjalan di luar lock. Bukan jaminan cleanup OS/storage berhasil atau transaksi crash-atomic. [Laporan](development/2026-12-05.md).

## 4 Desember 2026 — penghentian sesi akun belum siap bersyarat

Kandidat **0.3.19-alpha.1/code22** mengikat jalur account_required ke konteks consent/akun/epoch/watch/instance. Respons snapshot lama tidak boleh mengakhiri sesi baru. Bukan penyelesaian seluruh manual stop/lifecycle atau transaksi crash-atomic. [Laporan](development/2026-12-04.md).

## 3 Desember 2026 — guard worker instance lama

Kandidat **0.3.18-alpha.1/code21** memeriksa instanceAlive dan RUNNING sebelum membaca izin notifikasi serta setelah pembacaan, pada entry tick dan recheck dispatch/watch. Worker yang sudah ditandai mati tidak memakai RUNNING dari layanan pengganti untuk meneruskan jalur ini. Bukan atomic stop/restart atau jaminan seluruh efek lama dibatalkan. [Laporan](development/2026-12-03.md).

## 2 Desember 2026 — penghentian notifikasi pendamping bersyarat

Kandidat **0.3.17-alpha.1/code20** mengikat penghentian watch pendamping akibat respons pasangan/peran yang tidak sesuai ke konteks consent/akun/epoch. Fence efek menahan aktivasi selama upaya cancellation/cleanup di luar lock. Bukan perbaikan seluruh manual stop/lifecycle/notifikasi. [Laporan](development/2026-12-02.md).

## 1 Desember 2026 — penghentian grant unggah bersyarat

Kandidat **0.3.16-alpha.1/code19** mengikat penghentian grant dari jalur unggah ke konteks consent/akun/epoch. Fence efek lokal menahan aktivasi selama upaya cleanup allowance, tanpa menahan lock akun/vault saat cleanup. Bukan perbaikan seluruh manual stop atau lifecycle. [Laporan](development/2026-12-01.md).

## 30 November 2026 — konfirmasi unggah terikat konteks

Kandidat **0.3.15-alpha.1/code18** mengikat ACK lokal dan status penerimaan server ke konteks consent/akun/epoch yang masih cocok. Kesalahan simpan tidak menjadi status sukses. Lingkup ini tidak menyelesaikan seluruh manual stop, notifikasi atau lifecycle Android. [Laporan](development/2026-11-30.md).

## 29 November 2026 — hasil polling terikat konteks

Kandidat **0.3.14-alpha.1/code17** membatasi pembaruan status error/retry dan reset retry polling ke generasi consent, akun, epoch serta instance layanan yang masih cocok. Pembaruan lokal dijalankan di dalam urutan lock yang sama; callback status/retry lama dilepas bila konteks berubah/tidak terbaca. Batas ini tidak menyelesaikan seluruh jalur sukses, manual stop atau lifecycle Android. [Laporan](development/2026-11-29.md).

## 28 November 2026 — penghentian autentikasi bersyarat

Kandidat **0.3.13-alpha.1/code16** mengikat pemeriksaan dan mutasi lokal401 dengan coordinator consent, lock akun dan conditional epoch vault. Aktivasi ditolak selama fence milik layanan menunggu cleanup teardown serta efek stop selesai. Ini batas atomik antar-thread dalam proses untuk jalur401, **bukan** transaksi crash-atomic lintas file, jaminan lifecycle OS, atau penyelesaian semua race manual stop. [Laporan](development/2026-11-28.md).

## 27 November 2026 — pemeriksaan konteks respons terlambat

Kandidat **0.3.12-alpha.1/code15** memeriksa ulang snapshot akun sebelum memakai hasil/error HTTP, serta account/epoch/instance layanan sebelum menerapkan401. Ini completion recheck, bukan transaksi atomik: celah antara finalcheck dan stop serta pembaruan status/backoff dari exception umum belum dihapus. [Laporan dan batas](development/2026-11-27.md).

## 26 November 2026 — audit catatan review domain offline

Tooling audit review berbasis hash disiapkan untuk data regional berikutnya. Ia memeriksa schema, duplikasi, konflik review dan keluarga hash lintas partition; tidak membuat label manusia, membuktikan lisensi, atau mengaktifkan aturan/model. App tetap **0.3.11-alpha.1/code14**. [Laporan](development/2026-11-26.md) dan [panduan](DOMAIN_REVIEW_AUDIT.md).

## 25 November 2026 — validasi status dan encoding respons

Kandidat **0.3.11-alpha.1/code 14** menolak status non-final/tidak valid (<200, termasuk -1) dan redirect sebelum membaca body. Respons sukses hanya 200–299. UTF-8 malformed/truncated/overlong/surrogate kini gagal decoding sebelum parser JSON; karakter multibyte valid dipertahankan. Error >=400 tetap mempertahankan status saat diagnostik gagal, dan401 tetap dilempar sebelum membuka body. Tidak ada pengetatan sintaks JSON Android, perubahan schema/proof/consent, atau klaim bypass revokasi ditemukan. [Laporan dan batas pengujian](development/2026-11-25.md).

Jadwal yang diminta pemilik: setiap hari sekitar pukul **09.00 WIB**, mulai 10 November 2026. Jadwal ini memicu satu run pekerjaan, bukan proses komputasi yang terus berjalan 24 jam.

Sumber kebenaran adalah kode terbaru, PR, hasil verifier mandiri, dan bukti QA di repository. GitHub Actions tidak lagi menjadi jalur build aktif. Baca AGENTS.md serta RELEASE_READINESS.md sebelum mengubah kode.

Setiap run harus:

1. Memeriksa regresi, hasil verifikasi mandiri, dan blocker rilis terkini.
2. Meneliti sumber primer baru yang relevan lalu memilih satu gap bernilai tinggi.
3. Mengimplementasikan perubahan konkret, lalu menjalankan `node tools/verify.mjs` penuh pada source kandidat. Simpan hasil PASS/FAIL, source fingerprint, exit code, lint, dan checksum artifact dari `out/verify/<run>/evidence.json`.
4. Memperbarui changelog, readiness, backlog dan laporan bertanggal.
5. Membuat PR dan menggabungkan perubahan yang telah lolos verifikasi penuh serta review independen. `--quick` berstatus PARTIAL dan tidak cukup untuk merge. Pertahankan proteksi branch yang benar-benar berlaku; kegagalan Actions historis tidak dipalsukan sebagai sukses.
6. Melaporkan hasil nyata, keterbatasan dan dependency pengguna.

Tidak membuat perubahan sekadar untuk memenuhi kuota commit. Tidak me-reset catatan/data pengguna. Tidak menerbitkan ke Play, deploy runtime publik, atau menghubungi tester tanpa instruksi spesifik.

## Prioritas setelah fondasi

- Uji body401HTML/rusak/ditahan pada proxy lab, penghentian sesi dan pending server-off. Bandingkan error404/409 dengan fallback proof lengkap, serta sukses200rusak/oversized yang tidak boleh ACK. [Laporan](development/2026-11-24.md).

- Gunakan diagnostik [DNS_PERFORMANCE.md](DNS_PERFORMANCE.md) untuk baseline primitive host. Jangan menambahkan percentile tiap tahap sebagai estimasi DNS end-to-end. Lanjutkan pengukuran p50/p95 DNS nyata, timeout, lifecycle dan baterai pada HP ketika tersedia.

- Uji retry inbox terpisah pada lab dua HP: dashboard sehat/inbox gagal,401,429,request lambat dan pencabutan saat request tertahan. [Status](development/2026-11-22.md).

- Uji pemulihan consent setelah Task Manager/process death pada dua HP lab: deteksi lokal tidak memulihkan sharing lama. Verifikasi penanda server-off dan kegagalan penyimpanan. [Status](development/2026-11-21.md).

- Dalam lab upgrade, periksa antrean lama yang mengandung laporan pola nama berstatus blocked. Sinkronkan penghentian berbagi setelah penolakan server sebelum memilih izin baru. [Laporan](development/2026-11-20.md).
- Gunakan preflight lab USB untuk mencocokkan port reverse setiap HP dengan backend loopback. Lanjutkan pairing dan uji koneksi dari aplikasi pada dua HP yang disetujui. [Panduan lab](PRIVATE_TEST_GUIDE.md#sambungkan-server-uji).
- Untuk instalasi privat yang sudah berjalan, siapkan APK upgrade di lingkungan pemilik identitas signing lama. Simpan APK acuan yang benar-benar dipasang dan uji data setelah update pada HP yang disetujui. [Panduan signing](SIGNING.md#buat-apk-upgrade-privat).
- Uji bantuan dan koreksi melalui APK privat saat fitur deteksi backend dimatikan atau inbox temuan gagal. Catat perbedaan antara respons dashboard, permintaan notifikasi ke Android, tampilan kartu, dan akses detail setelah dibuka.
- Prioritas pertama sekarang adalah pilot APK privat yang dipilih pemilik: uji dua HP dengan HTTPS, consent terpisah, pairing, notifikasi, revokasi, dan koreksi salah blok. Baca [PRIVATE_TEST_GUIDE.md](PRIVATE_TEST_GUIDE.md) serta [kontrak implementasi](PRIVATE_AUTOMATION_CONTRACT.md).
- Pertahankan isolasi build: `privateDebug` saja yang dapat berbagi temuan otomatis; debug/release biasa tetap manual. Server privat default mati, dan grant lama tetap mati setelah upgrade.
- Pada lab dua HP, uji pencabutan berbagi saat peserta offline, lalu pulihkan jaringan dan pastikan sinkronisasi selesai sebelum izin baru diberikan. Tes backend dengan SQLite sudah mencakup penutupan normal dan pembukaan kembali.
- Pada backend lab berbasis data sintetis, verifikasi APK mempertahankan penghentian tertunda saat belum menerima konfirmasi yang lengkap. Ulangi sinkronisasi setelah koneksi pulih dengan backend yang mengembalikan izin nonaktif dan versi yang cocok.
- Uji pemisahan known/personal/suspected/unknown dan benign controls. Bedakan heuristik nama dari model AI domain lokal; keduanya tetap dugaan dan bukan bukti niat berjudi. Model domain tidak memvalidasi aplikasi; scan aplikasi dibatasi pada launcher yang terlihat melalui MAIN/LAUNCHER, tanpa QUERY_ALL_PACKAGES di seluruh varian, dan bukan inventaris yang boleh diunggah.
- Dalam lab dua HP, uji ringkasan burst temuan dengan cooldown 60 detik dan cek bahwa bantuan/koreksi tetap mendapat kartu terpisah. Catat temuan yang tertunda dan waktu kartu muncul.
- Catat polling foreground sekitar 30 detik sebagai polling, bukan FCM/push instan. Prioritaskan bukti layar terkunci, izin notifikasi, Android/OEM menghentikan layanan, jaringan putus, dan baterai sebelum klaim keandalan.
- Menutup gap coverage DoH/DoT/TCP DNS/IPv6 dan menilai mekanisme filtering lebih kuat.
- Memverifikasi subset daftar Indonesia, false positives, sumber dan lisensinya.
- Memperkuat pengujian jaringan, migrasi/pemulihan data, identitas signing dan keamanan distribusi daftar. Untuk upgrade privat, bandingkan APK aktual dengan `tools/check-private-upgrade.mjs`, lalu verifikasi data dan consent di HP uji.
- Validasi OEM/perangkat nyata, baterai, akses fungsi penting dan lifecycle.
- Menyiapkan privacy/deletion URL, akun Play, deklarasi, dan proses closed testing.
- Meningkatkan dukungan pengguna, accessibility dan operasi backend sebelum rilis stabil.

Validasi full berikutnya harus membangun/lint varian biasa dan privat, serta membuktikan manifest release tidak memuat service/izin khusus privat. Jangan membawa fitur privat ke jalur Play atau mengiklankan rilis publik sebelum gate produk dan kebijakan ditinjau. Pemilihan APK privat tidak menghapus kebutuhan evaluasi keamanan atau Play Protect.

Catat hasil setiap tanggal di `docs/development/YYYY-MM-DD.md`; retry pada tanggal sama menambahkan hasil tanpa menghapus riwayat.

## Pengembangan dan evaluasi AI domain lokal

Baca [kontrak AI](LOCAL_AI_CONTRACT.md), [model card](LOCAL_AI_MODEL_CARD.md) dan `ml/sources.lock.json` sebelum mengubah model. Inferensi tetap offline, privat, default-off, dan advisory-only; tidak membuat API key atau memindahkan data ke penyedia AI tanpa keputusan baru yang jelas.

- Pisahkan perbaikan kode/parity dari eksperimen akurasi. Jumlah unit test lulus bukan persentase ketepatan klasifikasi.
- Verifikasi hash sumber/lisensi, grouping PSL/family, konflik label dan pemisahan source holdout. Jangan memakai mirror/duplikat sebagai test independen.
- Iterasi model memakai validation. Jangan menyesuaikan vocabulary, C, threshold, grouping atau challenge setelah melihat final test lalu menyebutnya test yang tidak tersentuh. Eksperimen berikutnya perlu ID/protokol dan holdout baru yang jelas.
- Laporkan model-only, guard runtime, baseline/hybrid, false positive, missed positive, abstain/coverage dan confidence interval. Laporkan hasil rendah atau ambang yang dinonaktifkan apa adanya; jangan memaksa angka 99%.
- Pertahankan `autoQuarantineEligible=false` selama label independen dan gate statistik belum terpenuhi. Nama domain tidak memberikan bukti seluruh isi website atau aplikasi.
- Sebelum AI domain dibagikan, periksa backend 0.3 mengiklankan `localDomainAiSignals:true`. Model-off hanya menghentikan analisis baru; antrean lama mengikuti grant sampai dihentikan secara terpisah.
- Gate penuh harus memeriksa model/manifest/report/parity, isolasi aset privateDebug dan lisensi/notice. Reproduksi training/cache merupakan pemeriksaan terpisah dari klaim akurasi dan QA perangkat.

## Ketersediaan environment

Verifier memerlukan Node.js 24, JDK 17, Android SDK 36/build-tools 35.0.0 dan akses dependency pada build pertama. Gunakan distribusi Gradle wrapper 8.14.9 yang dipin, atau `GEMPUR_GRADLE` yang menunjuk instalasi tepat versi tersebut dan telah diverifikasi. Jika environment tidak tersedia, hasil tetap PARTIAL/FAIL sesuai fakta; jangan mengarang build berhasil atau menyebut runner selalu aktif. Lihat [LOCAL_BUILD.md](LOCAL_BUILD.md).

Pemulihan billing GitHub bukan dependency pengembangan. Tidak ada pendaftaran layanan CI, pembayaran, atau upload Play otomatis yang dilakukan oleh jalur ini.

- Untuk lab USB, mulai backend dengan `node tools/private-lab.mjs` dari root repo agar database baru terpisah dari data operasional. Catat hasil uji dua HP secara terpisah dari hasil health di host.
