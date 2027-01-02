# Rencana Rilis Gempur

Tanggal dasar: **9 November 2026, WIB**. Status: **kandidat alpha untuk uji APK privat**, bukan rilis publik Play Store. Pemilik memilih pilot privat sebelum mengevaluasi distribusi publik berikutnya. Status aktual ada di [Release readiness](RELEASE_READINESS.md) dan [Development log](DEVELOPMENT_LOG.md).

## Tujuan rilis pertama

Gempur membantu pemilik Android membatasi akses ke domain judi yang dikenali melalui filtering DNS lokal, mencatat check-in secara sukarela, dan meminta dukungan orang tepercaya. Baseline debug/release tetap tanpa monitoring dewasa otomatis. Kandidat `privateDebug` terpisah menguji dugaan nama lokal, peninjauan dugaan nama paket opsional, serta metadata temuan yang dibagikan otomatis setelah consent terpisah. Tidak ada klaim seluruh judol terdeteksi, transaksi diketahui, isi aplikasi dibaca, atau kecanduan disembuhkan.

Mesin awal merupakan **DNS-only VPN**, bukan full-tunnel firewall. Jalur DoH/Secure DNS, DoT, direct IP, TCP DNS tertentu, aplikasi dengan resolver sendiri, VPN lain, dan perangkat lain dapat berada di luar cakupan. Always-on/lockdown tidak didukung pada mesin awal; jangan mengaktifkannya sebagai cara meningkatkan proteksi tanpa pengembangan dan pengujian baru.

## Tahap aktif: pilot privat dahulu

| Tahap | Waktu bersyarat | Hasil yang dituju | Syarat sebelum lanjut |
| --- | --- | --- | --- |
| Kandidat privat 0.2 | Setelah source final diverifikasi | APK biasa dan privat terpisah, unit/integration tests, lint, checksum, review | Full PASS pada kandidat; release manifest tidak memuat fitur/izin privat |
| Lab dua HP | Setelah APK dan dua HP uji tersedia | Pairing, dua consent, scope, notifikasi polling, salah blok, off/revoke/delete | Peserta/pendamping memahami uji. Untuk HP dengan instalasi lama, sertifikat dan versionCode lolos pemeriksaan. Gunakan launcher lab USB untuk database uji terpisah atau backend HTTPS sendiri. |
| Pilot penggunaan terbatas | Usulan 14 hari sejak lab lulus | Catatan false positive/negative, fungsi penting, jaringan, baterai dan lifecycle OEM | Tidak ada bug kritis consent/akses bantuan; server/operator dan retensi siap |
| Evaluasi distribusi publik | Setelah bukti pilot cukup | Tetapkan fitur mana yang layak dipertahankan pada produk publik | Review produk/kebijakan; tidak menganggap privat sama dengan memenuhi Play |
| Internal/closed test Play | Belum dijadwalkan ulang | Signed AAB yang sesuai jalur Play, tester dan disclosure akurat | Akun, signing, URL dan fitur yang diizinkan siap; bila berlaku ≥12 tester ≥14 hari terus opt-in |
| Production access/soft launch | Sesudah seluruh gate dan approval | Pengajuan dan rollout bertahap | Keputusan Google yang nyata; tidak ada blocker teknis/operasional |

Riwayat perencanaan awal menetapkan alpha 9–12 November, QA 12–19 November, closed test mulai 20 November, evaluasi/review paling awal 4 Desember dan soft launch 11–18 Desember 2026. **Tanggal publik tersebut tidak menjadi komitmen aktif setelah pilihan pilot privat**; jadwalkan ulang berdasarkan bukti dan keputusan distribusi. Jangan mempersingkat kewajiban tester atau menjanjikan approval Google. Untuk akun yang tidak tercakup syarat personal baru, pengujian kualitas tetap diperlukan.

Langkah dua HP, termasuk lab USB/ADB yang belum dieksekusi sebagai bukti, ada di [PRIVATE_TEST_GUIDE.md](PRIVATE_TEST_GUIDE.md). Polling sekitar 30 detik bukan notifikasi push terjamin; deteksi aplikasi hanya menandai dugaan nama paket, bukan suspend atau firewall. Daftar domain aktif belum diperluas oleh pilot ini.

Per 15 November, uji host menutup skenario pencabutan yang sudah diterima server lalu backend dibuka kembali. Tanggal mulai pilot tetap mengikuti lab dua HP, termasuk pencabutan dari HP saat jaringan terputus dan sinkronisasi setelah tersambung kembali. [Laporan uji](development/2026-11-15.md).

Kandidat 0.3.7/code 10 memperketat validasi tindakan laporan pola nama. Gunakan kandidat yang telah digabung dan diverifikasi untuk memeriksa konfirmasi penghentian, sinkronisasi dua HP, dan akses bantuan/koreksi saat temuan otomatis tidak tersedia. Periksa identitas signing dengan APK terpasang sebelum upgrade. [Panduan lab](PRIVATE_TEST_GUIDE.md).

Tool signing lokal dapat menyiapkan APK upgrade di lingkungan pemegang identitas signing lama. Untuk instalasi code 9, kandidat code 10 tetap memerlukan sertifikat asli yang cocok sebelum upgrade. Pilot tetap dimulai setelah lab dua HP lulus. [Signing upgrade](SIGNING.md#buat-apk-upgrade-privat).

Preflight host membantu menemukan pemetaan USB atau mode backend yang salah sebelum pairing. Pilot 14 hari tetap dihitung setelah QA dua HP. [Preflight lab](PRIVATE_TEST_GUIDE.md#sambungkan-server-uji).

## Kebijakan rilis

- Versi `0.x` digunakan untuk pengembangan/pilot. `1.0.0` baru ketika gate rilis terpenuhi.
- `versionCode` selalu meningkat pada setiap upload Play.
- Paket/aplikasi, sertifikat signing, dan jalur upgrade dipertahankan. Debug signing tidak menjadi signing produksi.
- Verifier mandiri menghasilkan debug APK dan release AAB **tanpa signing produksi**. Signing upload merupakan langkah lokal terpisah melalui konfigurasi terotorisasi; kunci disimpan di secret manager/Play sesuai prosedur pemilik akun. Lihat [SIGNING.md](SIGNING.md).
- PR rutin digabung setelah pemeriksaan lulus. Tidak mempublikasikan ke Play otomatis dari daily automation.
- Simpan changelog, commit SHA, checksum, hasil tes, known issues, dan keputusan go/no-go setiap kandidat.
- Data peserta tidak direset saat pembaruan. Perubahan format data memerlukan tes migrasi serta pemulihan.
- Jangan membawa privateDebug atau mengaktifkan adult telemetry melalui remote flag pada jalur biasa. APK privat tetap memerlukan evaluasi keamanan/Play Protect; tidak ada deklarasi atau approval publik yang diasumsikan.

## Pekerjaan harian

1. Periksa hasil verifikasi mandiri, bug, kualitas daftar domain, serta perubahan resmi Android/Google Play.
2. Pilih perbaikan yang dapat dibuktikan: keamanan consent, ketepatan aturan, konektivitas, konsumsi baterai, atau kegunaan.
3. Implementasi dan jalankan pemeriksaan yang relevan; jangan mencatat uji yang tidak dilakukan.
4. Perbarui log harian, status requirement, known issues, dan tanggal target bila dependency berubah.
5. Gunakan PR dan merge ketika verifikasi penuh PASS, `mergeEligible=true`, source sesuai bukti, dan review independen selesai. Tetap patuhi proteksi branch yang benar-benar berlaku; jangan mengabaikan kegagalan pada checks aktif.

## Jalur build aktif

Pemilik memilih beralih dari GitHub Actions ke build mandiri pada 9 November 2026. Jalur aktif adalah `node tools/verify.mjs`, dengan bukti mesin dan log di `out/verify/<run>/`. GitHub tetap menyimpan source code dan review PR; pemulihan billing Actions tidak menjadi dependency build.

Riwayat kegagalan Actions tetap dicatat sebagai kegagalan layanan yang tidak memulai job, bukan hasil tes kode. Mengganti jalur build tidak mengubah status uji perangkat atau kelayakan Play. Tanggal rilis tetap bersyarat pada gate produk yang sama.

## Go/no-go produksi

Produksi ditahan apabila masih ada salah satu kondisi berikut: build gagal, akses data lintas pengguna, pengiriman setelah revokasi, fungsi bantuan terhalang, klaim cakupan melampaui bukti, kunci signing tidak terkelola, URL privasi/penghapusan tidak tersedia, deklarasi kebijakan belum akurat, atau akun Play belum memenuhi syarat.

Setelah approval, usulan rollout awal adalah 5%, lalu 20%, 50%, dan 100% hanya setelah setiap tahap menunjukkan tidak ada regresi kritis. Persentase ini rencana operasional, bukan rollout yang sudah dibuat. Bila ukuran audience terlalu kecil untuk staged rollout, lakukan internal/closed verification dan evaluasi sebelum memperluas distribusi.

## Sumber resmi

Diperiksa pada 9 November 2026:

- [Target API requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en): app baru/update ponsel memerlukan target API 36 sejak 31 Agustus 2026.
- [Testing requirements for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en): akun personal yang dibuat setelah 13 November 2023 memiliki syarat closed testing dan proses permohonan production access.
- [Android app signing](https://developer.android.com/studio/publish/app-signing): bundle upload perlu ditandatangani; Play App Signing dan upload key harus dikonfigurasi dengan benar.
- [VPN policy](https://support.google.com/googleplay/android-developer/answer/12564964?hl=en): penggunaan API serta disclosure perlu sesuai implementasi dan ditinjau.


Kandidat 21 November 0.3.8/code 11 menutup jalur pemulihan consent proses baru. Target pilot tetap 14 hari setelah QA dua HP, signing upgrade asli dan lab consent/revokasi lulus; belum ada tanggal mulai kalender yang terverifikasi. Distribusi Play menunggu signing, URL privasi/penghapusan, akun dan testing sesuai akun.

Kandidat22 November0.3.9/code12 menambah isolasi retry inbox. Pilot14hari tetap dimulai setelah lab dua HP/signing asli dan QA consent/bantuan lulus; tanggal mulai belum ditetapkan karena perangkat belum tersedia. Bukan rilis Play.

23 November: perubahan tooling tidak menaikkan versi aplikasi0.3.9/code12. Diagnostik host belum membuka gate jaringan/HP, sehingga pilot14hari dan target Play tetap menunggu perangkat, signing asli, lab consent serta keputusan distribusi. Tidak ada tanggal mulai kalender yang dapat dibuktikan.

24November: kandidat0.3.10/code13 memperbaiki klasifikasi error HTTP. Pilot14hari tetap setelah QA dua HP, original signer dan skenario consent/revokasi/proxy error lulus. Tanggal mulai belum ditetapkan; gate Play/closedtesting/signing/URL operator masih belum dipenuhi.

25 November: kandidat0.3.11/code14 memperkuat validasi transport. Pilot14hari tetap dimulai hanya setelah signer upgrade cocok dan QA dua HP lulus, termasuk respons rusak, revoke saat request tertahan dan lifecycle. Tidak ada tanggal produksi yang dijanjikan; Play tetap menunggu gate akun/testing/signing/privacy/deviceQA.

26 November: tooling audit data tidak mengubah versi app0.3.11/code14. Perolehan dataset berlisensi, verifikasi reviewer/provenance, holdout source/time/family baru dan QA dua HP tetap gate; pilot14hari belum dimulai dan tanggal Play belum dapat ditetapkan.

27 November: kandidat0.3.12/code15 menambahkan completionrecheck akun/epoch/instance. Pilot14hari masih menunggu signer asli+QA2HP termasuk held401, processdeath dan interleavingfinalcheck-stop. Atomic check-to-stop isolation belum dibuktikan; tanggal pilot/Play tetap bersyarat dan belum dimulai.

28 November: kandidat0.3.13/code16 memperkuat conditional401 dan menahan reaktivasi selama teardown. Pilot14hari tetap belum dimulai; signer asli dan QA2HP harus mencakup lifecycle, storage failure, blocked activation/retry dan manual stop. Tidak ada tanggal publik/Play baru yang dijanjikan.

Per29November, kandidat0.3.14/code17 memperkuat commit status/retry polling terhadap konteks lama. Pilot14hari tetap belum dimulai: signer instalasi asli, dua HP dan QA heldrequest/consent/manualstop/lifecycle masih diperlukan. Tanggal Play tetap belum dijadwalkan; tidak ada pengajuan atau deployment publik.

30 November: kandidat0.3.15/code18 memperkuat ACK unggah. Pilot14hari tetap menunggu signer asli dan QA dua HP; tanggal Play belum dijadwalkan ulang. AAB unsigned bukan pengajuan.

1 Desember: kandidat0.3.16/code19 memperkuat penghentian grant unggah. Pilot14hari tetap menunggu signer asli dan QA dua HP, termasuk heldresponse/cleanupfailure/aktivasi tertunda. Tanggal Play belum ditetapkan; AAB unsigned bukan pengajuan.

2 Desember: kandidat0.3.17/code20 memperkuat penghentian watch pendamping. Pilot14hari tetap menunggu signer asli dan QA dua HP, termasuk held /me, reoptin dan notification/cleanup failure. Tanggal Play belum ditetapkan; tidak ada pengajuan.


Per 3 Desember2026, kandidat0.3.18/code21 menambah guard worker instance lama. Pilot14hari tetap dihitung setelah signer asli/preflight upgrade dan QA dua HP lulus; target publik belum dijadwalkan. Guard host tidak menggantikan QA lifecycle/DoH/IPv6/VPN kedua/baterai/aksesibilitas.


4Desember2026: kandidat0.3.19/code22 memperkuat account_required dan matchingwritefailure localoff. Pilot14hari tetap sesudah signer asli+QA2HP, termasuk storagefault/heldrequest/reoptin/allowanceTTL. Tidak ada tanggal Play/produksi baru; AABunsigned bukanpengajuan.


5Desember2026: kandidat0.3.20/code23 menambah fencedcleanupattempt setelah knownboundwritefailure. Pilot14hari tetap menunggu originalsigner+QA2HP/storagefault/cleanupheld+failure; tanggal Play/produksi belum ditetapkan. BuildPASS tidak menghapus gate ilmiah/perangkat/policy.


6Desember2026: kandidat0.3.21/code24 memperkuat dua status snapshot lokal/antrean. Pilot14hari tetap setelah signer asli+QA2HP termasuk stale/unreadable status/heldresponses/lifecycle/storagefailure; tanggal Play/produksi belum ditetapkan. Ordinary unsigned AAB bukan pengajuan.


7Desember2026: kandidat0.3.22/code25 memperkuat kedua attempt cleanup allowance. Pilot14hari tetap menunggu originalsigner+QA2HP, termasuk kegagalan store domain/app/keduanya dan cleanup/writerinterleaving. Tanggal Play/produksi belum ditetapkan; ordinary AABunsigned bukan pengajuan.

Kandidat8Desember0.3.23/code26 mengikat recheck watch sebelum dispatch ke snapshot consent/akun/epoch; QA heldresponses dan race sesudah finalguard tetap belum terbukti pada perangkat. Pilot14hari tetap baru dimulai setelah signer asli+QA2HP, bukan target tanggal kalender yang dijanjikan. Jalur Play tetap menunggu akun/signing/URL/deklarasi/testing sesuai akun serta keputusan Google.

9Desember2026: kandidat0.3.24/code27 memperkuat dua guard dispatch unggah memakai snapshot consent/akun/epoch/watch. Pilot14hari tetap baru dimulai setelah signer asli+QA2HP termasuk heldPOST/heldresponse, perubahan pilihan dan storagefailure; tanggal Play/produksi belum ditetapkan. Ordinary AABunsigned bukan pengajuan dan tidak ada deploy publik.

10Desember2026: kandidat0.3.25/code28 memperkuat upaya stop setelah RuntimeException tanpa menyatakan seluruh efek cleanup/OS berhasil. Pilot14hari tetap baru dimulai setelah signer asli+QA2HP termasuk fase stop gagal/false/held dan restart/queued START. Tanggal Play/produksi belum ditetapkan; AAB biasa unsigned bukan pengajuan/deploy.

11Desember2026: kandidat0.3.26/code29 memperkuat upaya cancellation tiap ID notifikasi saat RuntimeException. Pilot14hari tetap sesudah signer asli+QA2HP termasuk actual manager/null/lookup/cancel failures, held cleanup+reoptin dan queued START. Tanggal Play/produksi belum ditetapkan; naskah demo FGS tetap persiapan tanpa rekaman/pengajuan, dan AAB biasa unsigned bukan deployment.

12Desember2026: kandidat0.3.27/code30 memperkuat pelaporan hasil lokal stop tanpa menyamakan true/false dengan proof OS/server. Pilot14hari tetap sesudah signer asli+QA2HP termasuk actual storage false/throw, cleanup failures, status-save failure dan ownership/restart/queued START. Tanggal Play/produksi belum ditetapkan; AAB biasa unsigned dan naskah demo FGS tetap persiapan, bukan pengajuan/deploy.

13Desember2026: kandidat0.3.28/code31 menutup skip-cleanup pada RuntimeException fallback di dalam helper disableSharing, tanpa mengubah ownership/fence atau mengklaim seluruh cleanup sukses. Target pilot tetap14hari setelah signer asli+QAduaHP, termasuk actual storage/status failure, allowance retention/TTL dan manualstop/restart/queuedSTART. Belum ada tanggal mulai kalender yang terbukti; Play/produksi tetap bersyarat. Worksheet kini memisahkan naskah video VPN penolakan/persetujuan dari naskah FGS; keduanya belum rekaman/submission.

14Desember2026: kandidat0.3.29/code32 memperkuat attempt pada caller local-off/sharing tanpa mengklaim ownership atau semua teardown selesai. Pilot14hari tetap dimulai setelah signer asli+QAduaHP termasuk local-off/sharing/cancel failure, cleanupheld/reoptin dan lifecycle/queuedSTART; belum ada tanggal mulai kalender yang terverifikasi. Play tetap menunggu akun/testing/signing/URL/deklarasi/perangkat dan keputusan Google; naskah VPN/FGS bukan rekaman/submission.

15Desember2026: kandidat0.3.30/code33 memperkuat attempt teardown onDestroy setelah RuntimeException, tanpa mengganti ownership/fence atau mengklaim OS cleanup selesai. Pilot14hari tetap setelah signer asli+QAduaHP termasuk shutdown worker/serviceStopped/stopForeground failures, nonowner/queuedSTART dan cleanupheld/reoptin. Belum ada tanggal mulai kalender terverifikasi; ordinary unsigned AAB dan naskah VPN/FGS tetap persiapan, bukan Play/deploy.

16Desember2026: kandidat0.3.31/code34 memperkuat upaya stopSelf setelah kegagalan stop/status di jalur izin notifikasi hilang. Pilot14hari tetap setelah signer asli+QAduaHP termasuk permission loss, storage/status/stopSelf failure, held cleanup/reoptin dan lifecycle/queuedSTART; belum ada tanggal mulai kalender terverifikasi. Ordinary AABunsigned dan naskah VPN/FGS tetap persiapan, bukan Play/deploy.

17 Desember 2026: kandidat0.3.32/code35 memperkuat upaya stopSelf di cabang onStartCommand selain ACTION_START, termasuk ACTION_STOP notifikasi, tanpa mengubah ownership/startId atau menyelesaikan queuedSTART. Pilot14hari tetap setelah signer asli+QAduaHP termasuk action/dismiss notifikasi, stop/stopSelf failure, handled storage false, held cleanup/reoptin dan lifecycle. Belum ada tanggal mulai kalender terverifikasi; jadwal Play/produksi tetap menunggu perangkat/signing/akun/testing/URL/deklarasi serta keputusan Google. AAB biasa unsigned dan naskah video VPN/FGS tetap persiapan, bukan rekaman/submission/deploy.

18 Desember 2026: kandidat0.3.33/code36 mempertahankan hasil handled false sharing/allowance pada serviceStopped tanpa melewatkan alert cancellation. Pilot14hari tetap sesudah signer asli+QAduaHP termasuk false/throw storage, status-after-choice/cleanupheld-reoptin/repost/TTL dan lifecycle/queuedSTART; belum ada tanggal mulai kalender terverifikasi. Akun developer/signing/URLprivacy-deletion+kontakpublik/tester sesuaiakun/HTTPSoperator+perangkat dan keputusan Google tetap gate Play terpisah. AAB biasa unsigned serta naskah VPN/FGS tetap persiapan, bukan rekaman/submission/deploy.

19 Desember 2026: kandidat0.3.34/code37 memperkuat lima attempt penghentian lokal dari UI setelah RuntimeException tanpa mengubah tail sync, ownership atau handled false. Pilot14hari tetap sesudah signer asli+QAduaHP termasuk callback errors/localToo/history-clear abort/held cleanup-reoptin/repost/TTL dan lifecycle. Belum tanggal mulai kalender terverifikasi. Akun/signing/URLprivacy-deletion+kontakpublik/tester sesuaiakun/HTTPSoperator+perangkat serta keputusan Google tetap gate Play; AABunsigned dan naskah VPN/FGS masih persiapan, bukan rekaman/submission/deploy.

20Desember2026: kandidat0.3.35/code38 memperkuat feedback dua tombol langsung penghentian privat sesudah RuntimeException sinkron, tanpa mengubah shared shutdown/history-clear atau memaksa sinkronisasi. Pilot14hari tetap hanya setelah signer asli+QAduaHP termasuk dialog lifecycle, storage/permission/failure paths, held cleanup/reoptin dan state OS aktual. Belum tanggal mulai kalender terverifikasi. Akun/signing/URLprivacy-deletion+kontakpublik/tester sesuaiakun/HTTPSoperator+perangkat serta keputusan Google tetap gate Play; AABunsigned dan naskah VPN/FGS masih persiapan, bukan rekaman/submission/deploy.

21Desember2026: kandidat0.3.36/code39 menahan pemulihan consent proses sesudah known allowance cleanup false, tanpa menjanjikan rollback atau proof server-off. Pilot14hari tetap hanya setelah signer asli+QAduaHP termasuk coldprocess/reopt-in/vault-cleanup failure/oldprefs/token/feedback dan held cleanup-reoptin. Belum tanggal mulai kalender terverifikasi. Akun/signing/URLprivacy-deletion+kontakpublik/tester sesuaiakun/HTTPSoperator+perangkat serta keputusan Google tetap gate Play; AABunsigned dan naskah VPN/FGS masih persiapan, bukan rekaman/submission/deploy.

22Desember2026: kandidat0.3.37/code40 memperkuat upaya feedback recovery pengaktifan privat setelah cleanup RuntimeException, tanpa menambah full-stop/rollback atau proof OS/server-off. Pilot14hari tetap hanya setelah signer asli+QAduaHP termasuk failure sebelum/sesudah start, recovery cleanup/dialog lifecycle dan delayed render, held cleanup/reoptin serta state OS aktual. Belum tanggal mulai kalender terverifikasi. Akun/signing/URLprivacy-deletion+kontakpublik/tester sesuaiakun/HTTPSoperator+perangkat serta keputusan Google tetap gate Play; AABunsigned dan naskah VPN/FGS masih persiapan, bukan rekaman/submission/deploy.

23Desember2026: kandidat0.3.38-alpha.1/code41 mempersempit cleanup reopt-in yang terlewat sesudah Exception operasi vault, serta memperbarui distribusi build ke Gradle8.14.9/checksum resmi dengan gate versi/log evidence exact. Pilot14hari belum dimulai dan hanya dihitung sesudah signer asli+QAduaHP lulus, termasuk storagefault/heldcleanup/reopt-in. Jadwal Play belum ditetapkan ulang; AAB unsigned dan naskah VPN/FGS tetap persiapan, belum pengajuan/approval.

24Desember2026: kandidat0.3.39-alpha.1/code42 mempertahankan hasil sharing/allowance false pada local-off tanpa melewatkan caller stop/info attempts, serta tetap mencoba fallback pending-pair persistence setelah inner shutdown throw. Pilot14hari tetap sesudah signer asli+QAduaHP; tanggal Play/produksi belum ditetapkan. AAB unsigned dan naskah VPN/FGS tetap persiapan, bukan rekaman/submission/approval/deploy.

## Penyesuaian 25 Desember 2026

Kandidat 0.3.40-alpha.1/code43 menutup satu jalur skip app-clear sesudah stop RuntimeException. Gate software memakai fresh full source terkini dan review independen; hasil24Des historis bukan gate kandidat ini. Jadwal tetap bersyarat: lab dua HP setelah actual APK/signature upgrade preflight, dua perangkat dan backend/operator siap; pilot 14 hari baru setelah lab lulus. Target publik lama tidak diaktifkan kembali karena gate perangkat, signer asli, endpoint HTTPS operator, privacy policy domain/contact, akun developer/upload signing dan closed-testing sesuai akun belum dibuktikan. AAB unsigned, listing/privacy/Data Safety/deklarasi VPN/FGS dan naskah demo tetap persiapan, bukan submission/approval. Tidak deploy/mengundang tester/menghubungi pihak lain.

## Penyesuaian 26 Desember 2026

Kandidat0.3.41-alpha.1/code44 memperkuat feedback error card privat. Fresh full source26Des+review independen tetap gate software; hasil25Des historis. Pilot14hari hanya sesudah signer asli+QAduaHP termasuk errorcard/dialog/storagefault/lifecycle; belum ada tanggal mulai kalender. Target Play/produksi tetap bersyarat akundeveloper/uploadsigning/URLprivacy-deletion+kontakpublik/HTTPSoperator/tester sesuaiakun+perangkat dan keputusan Google. AABunsigned/listing/DataSafety/VPN-FGS scripts adalah persiapan, bukan video/submission/approval/deploy.

## Penyesuaian 27 Desember 2026

Kandidat0.3.42/code45 membatasi raw exception pada dua feedback cleanup, bukan penyelesaian lifecycle/revokasi universal. Pilot14hari belum dimulai; hanya setelah signer asli+upgradepreflight+QAduaHP. Gate endpoint HTTPSoperator/URLprivacy-deletion+kontakpublik/accountdeveloper/uploadsigning/tester sesuaiakun/keputusan Google belum dibuktikan, sehingga target publik lama tetap tidak aktif. AABunsigned/listing/DataSafety/VPN-FGS scripts/signingworkflow tetap persiapan, bukan video/submission/approval/deploy.

## Penyesuaian 28 Desember 2026

Kandidat0.3.43/code46 memperbaiki tiga feedback error tanpa mengubah proof/network. Pilot14hari tetap hanya setelah signer asli+upgrade preflight+QAduaHP dan HTTPSoperator siap. Tidak ada tanggal mulai baru; target publik lama tidak aktif. AABunsigned/signing/listing/privacy/DataSafety/VPNFGS scripts tetap persiapan; developer account/uploadkey/domain privacy-deletion+kontak/tester sesuaiakun/keputusan Google masih gate. Tidak deploy/submit/invite/contact.

## Penyesuaian 29 Desember 2026

Kandidat0.3.44/code47 mempersempit pemantulan raw exception pada generic worker non-401, bukan menyelesaikan seluruh UI/revokasi/ownership. Pilot14hari belum dimulai dan hanya setelah original signer+upgradepreflight+QAduaHP serta HTTPSoperator siap. Target publik lama tidak aktif; developeraccount/uploadsigning/domainprivacy-deletion+kontak/tester sesuaiakun dan keputusan Google masih gate. AABunsigned/listing/privacy/DataSafety/VPNFGSscripts/signingworkflow tetap persiapan, bukan video/submission/approval/deploy.

## Penyesuaian 30 Desember 2026

Kandidat0.3.45/code48 mempersempit synchronous remote worker submission rejection dengan busy-reset+fixedinfo, bukan seluruh lifecycle/queue/revokasi selesai. Fresh full source30Des+review independen wajib; hasil29Des historis. Pilot14hari hanya setelah actualinstalledAPK+signerasli/upgradepreflight+QAduaHP dan HTTPSoperator siap; belum tanggalmulai baru. Target publik lama tetap tidak aktif, menunggu developeraccount/uploadsigning/domainprivacy-deletion+kontakpublik/tester sesuaiakun dan keputusan Google. AABunsigned/listing/privacy/DataSafety/VPNFGSscripts/signingworkflow tetap persiapan, bukan video/submission/approval/deploy.

## Penyesuaian 31 Desember 2026

Kandidat0.3.46/code49 mempersempit penolakan submission self-test, bukan seluruh lifecycle/queue/DNS/revokasi selesai. Fresh fullsource31Des/review independen wajib; hasil30Des historis. Pilot14hari belum tanggalmulai: actualinstalledAPK+signerasli/upgradepreflight+QAduaHP+HTTPSoperator masih gate. Targetpubliklama tetap tidakaktif; developeraccount/uploadsigning/domainprivacy-deletion+kontakpublik/tester sesuaiakun/keputusan Google belum dibuktikan. AABunsigned/listing/privacy/DataSafety/VPNFGSscripts/signingworkflow tetap persiapan; tidak submit/deploy/purchase/contact.


## Penyesuaian 1 Januari 2027

Kandidat0.3.47/code50 mempersempit worker selfTest RuntimeException, bukan seluruh lifecycle/queue/DNS/revokasi selesai. Pilot14hari tetap setelah originalinstalledAPK+signerasli/upgradepreflight+QAduaHP+HTTPSoperator; belum tanggalmulai. Targetpubliklama tidakaktif; developeraccount/uploadsigning/domainprivacy-deletion+kontakpublik/tester sesuaiakun/keputusan Google belum dibuktikan. AABunsigned/listing/privacy/DataSafety/VPNFGSscripts/signingworkflow persiapan, bukan upload/submission/approval/deploy.

## Penyesuaian 2 Januari 2027

Kandidat0.3.48/code51 mempersempit kegagalan awal Toast remote, bukan seluruh lifecycle/queue/revokasi selesai. Freshfullsource2Jan/review wajib; hasil1Jan historis. Pilot14hari belumtanggalmulai: originalinstalledAPK+signerasli/upgradepreflight+QAduaHP+HTTPSoperator masihgate. Targetpubliklama tidakaktif; developeraccount/uploadsigning/domainprivacy-deletion+kontakpublik/tester sesuaiakun/Googleapproval belumdibuktikan. AABunsigned/listing/privacy/DataSafety/VPNFGSscripts/signingworkflow tetap persiapan; no submission/deploy/purchase/contact.
