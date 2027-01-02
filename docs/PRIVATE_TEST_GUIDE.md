# Uji Gempur Privat pada dua HP

Panduan kandidat 0.3, 9 November 2026. Pemilik memilih uji APK privat; panduan ini **bukan laporan bahwa uji dua HP sudah dilakukan**. Gunakan perangkat uji milik peserta dewasa yang memahami dan menyetujui setiap pilihan. AI domain lokal ditambahkan sebagai bantuan peninjauan; build privat belum layak dianggap perlindungan menyeluruh atau rilis Play.

## Pilih APK yang benar

Pasang artifact **privateDebug** yang tercatat dalam evidence build valid pada kedua HP Android 10+. Labelnya **Gempur Privat**, application ID `id.gempur.app.private.debug`. Ia dapat berdampingan dengan build biasa; akun dan pengaturan build lain tidak disalin otomatis.

Debug/release biasa tetap tanpa berbagi temuan otomatis dan tanpa aset model. Server yang mengizinkan private monitoring tidak dapat mengaktifkan fitur ini di build biasa. [Bukti kandidat AI 0.3](evidence/2026-11-09-local-ai-build.json) mencatat 120 eksekusi tes, kedua lint 0 issue, 69 vektor parity dan 13 tes protokol Python terpisah. Unit test tidak membuktikan akurasi model atau notifikasi dua HP; baca [model card](LOCAL_AI_MODEL_CARD.md) untuk benchmark serta kegagalan generalisasinya.

Jika HP sudah memiliki Gempur Privat, periksa APK lama dan kandidat dengan [pemeriksaan upgrade offline](SIGNING.md#pemeriksaan-sebelum-upgrade-privat) sebelum memasang. Gunakan APK lama yang benar-benar terpasang sebagai pembanding. Jika sertifikat berbeda, pertahankan instalasi lama dan siapkan build dengan identitas signing aslinya.

Pemegang identitas signing asli dapat mengikuti [alur membuat APK upgrade](SIGNING.md#buat-apk-upgrade-privat). Upgrade memerlukan versionCode yang naik. Tooling 17 November tidak menaikkan versionCode aplikasi 0.3.6.

## Sambungkan server uji

Pilih salah satu cara berikut. Tidak ada server Gempur bawaan yang telah dihosting.

**Laboratorium USB/ADB opsional:** hanya untuk dua HP uji yang dihubungkan ke komputer pemilik. Pasang Node.js 24 dan Android platform-tools. Pemilik HP harus mengizinkan USB debugging serta mempercayai komputer tersebut secara sengaja. Dari folder repository:

```sh
node tools/private-lab.mjs
```

Launcher mengikat server ke `127.0.0.1:8080` dan membuat database baru di direktori sementara yang dicetak saat mulai. Gunakan akun uji. Server mempertahankan direktori saat dihentikan supaya operator dapat memeriksa atau menghapusnya secara sadar. Jika port sudah dipakai, periksa layanan tersebut atau pilih port lain melalui argumen angka dan sesuaikan kedua sisi ADB reverse dan endpoint aplikasi.

Di terminal lain, lihat serial kedua HP dengan `adb devices`, lalu untuk masing-masing perangkat:

```sh
adb -s DEVICE_SERIAL reverse --no-rebind tcp:8080 tcp:8080
```

Ganti `DEVICE_SERIAL` dengan serial yang benar. Jika pemetaan sudah ada, periksa sebelum menggantinya. `--no-rebind` mencegah perintah menimpa pemetaan yang sudah aktif. Setelah backend berjalan, periksa konfigurasi dengan ADB lokal:

```sh
node tools/check-private-lab.mjs PARTICIPANT_SERIAL COMPANION_SERIAL 8080
```

Alat membaca status dan `reverse --list` pada dua serial yang dipilih serta mengecek `GET /api/health` pada loopback host. Exit 0 berarti konfigurasi sesuai, 1 berarti belum siap, dan 2 berarti argumen tidak valid. Output memakai label peserta dan pendamping tanpa mencetak serial atau log mentah. Serial dalam argumen tetap bisa tercatat di histori shell lokal. Pemeriksaan ini belum membaca endpoint di dalam APK atau membuktikan koneksi dari HP.

Atur endpoint kedua APK privat ke `http://127.0.0.1:8080` dan lanjutkan uji di aplikasi. ADB reverse meneruskan loopback HP ke komputer untuk lab debug. Jangan membuka HTTP mentah ke internet. Setelah uji, hapus hanya pemetaan yang Anda buat untuk lab dengan `adb -s DEVICE_SERIAL reverse --remove tcp:8080`, lalu hentikan server.

**Dua HP tanpa USB/jarak jauh:** operator harus menyediakan backend HTTPS sendiri dengan sertifikat yang dipercaya HP, reverse proxy, penyimpanan privat dan `PUBLIC_ORIGIN` sesuai origin sebenarnya. Aktifkan `GEMPUR_PRIVATE_MONITORING=true` saat memulai server. Lihat [setup server](../server/README.md). Pakai origin HTTPS yang sama pada kedua HP; jangan membuka port HTTP mentah ke internet. `GET /api/health` harus menunjukkan `privateMonitoringEnabled:true`. Hosting, domain, TLS dan keberhasilan deployment belum disediakan oleh APK.

## Pasangkan peserta dan pendamping

1. Pada kedua HP, buka tab **Deteksi → Atur server** dan masukkan endpoint sesuai cara uji tadi.
2. Pada HP peserta pilih **Saya peserta: buat profil**. Pada HP pendamping pilih **Saya pendamping: buat profil**. Gunakan nama panggilan; peran akun tidak diubah diam-diam.
3. HP peserta: **Pendamping → Buat undangan pendamping**. Berikan kode hanya kepada pendamping yang dipilih; undangan berlaku 10 menit.
4. HP pendamping: **Pendamping → Terima kode undangan**. Cocokkan identitas dan kode verifikasi melalui percakapan langsung.
5. HP peserta: **Konfirmasi kode pendamping**. Setelah itu perbarui pasangan pada kedua HP. Pairing belum memberi izin berbagi temuan otomatis.

## Aktifkan hanya pilihan yang disepakati

HP peserta:

1. Izinkan notifikasi Gempur dan kedua kanalnya. **Deteksi → Pilih deteksi tambahan lokal** menampilkan consent analisis nama dan peninjauan dugaan. Pilihan ini belum mengunggah data.
2. Aktifkan proteksi DNS dari Beranda bila ingin memfilter domain. Tes proteksi aman memeriksa jalur DNS sintetis.
3. Jika ingin deteksi dugaan aplikasi, pilih **Pengaturan aksesibilitas untuk aplikasi** dan aktifkan layanan Gempur secara sengaja. Layanan hanya menerima nama paket saat jendela berganti dan mencatat dugaan tanpa menutup aplikasi. Ia tidak membaca teks layar, menangguhkan aplikasi, atau memblokir seluruh trafiknya. Pemindaian lokal terbatas pada subset aplikasi launcher yang terlihat lewat query MAIN/LAUNCHER, bukan aplikasi headless atau seluruh inventaris. Tidak ada QUERY_ALL_PACKAGES pada varian mana pun; hasil kosong bukan jaminan semua aplikasi aman.
4. **Perbarui pasangan dan izin server**, lalu **Pilih cakupan berbagi otomatis**. Pilih temuan domain dan/atau aplikasi serta persetujuan terpisah. Hanya temuan baru dalam scope tersebut yang diantrikan; bukan seluruh histori atau inventaris aplikasi.

HP pendamping: buka **Deteksi → Mulai notifikasi pendamping**, berikan izin notifikasi, dan biarkan layanan yang terlihat berjalan. Ia memeriksa server sekitar setiap 30 detik dengan backoff saat offline. Android/OEM, jaringan atau izin dapat menghentikan/menundanya. Ini bukan FCM/Web Push atau pemantauan terjamin 24/7. Notifikasi lock screen bersifat umum; buka app untuk detail. Menjalankan polling bukan tanda sudah dibaca; gunakan **Tandai saya telah membaca** bila sesuai.

## Pilihan AI domain lokal

AI default mati, termasuk setelah upgrade. Ia mempelajari pola nama domain dari data kategori publik; tidak membaca isi website, layar, aplikasi, atau mengirim target ke penyedia AI. Model domain tidak dipakai untuk menilai akurasi aplikasi.

1. HP peserta: aktifkan deteksi lokal tambahan dengan notifikasi terlihat, lalu buka kartu **AI lokal · peninjauan domain** pada tab Deteksi.
2. Pilih **Pilih AI lokal untuk peninjauan** dan baca consent. Skor 0–1 adalah skor pola yang belum dikalibrasi, bukan persentase kepastian judol.
3. Jika berbagi otomatis sudah aktif, backend harus 0.3 dan `GET /api/health` menyatakan `localDomainAiSignals:true`. Perbarui backend terlebih dahulu; UI menolak aktivasi/sharing yang tidak kompatibel. Untuk uji lokal tanpa backend, hentikan berbagi otomatis dan sinkronkan pencabutan, lalu pilih AI lokal.
4. Pilih **Periksa domain tanpa membuka situs**. Masukkan nama domain saja. Pemeriksaan ini tidak membuka situs, tidak membuat temuan baru dan tidak mengirim laporan. Hasil abstain/di bawah ambang bukan pernyataan aman.
5. Baca [model card](LOCAL_AI_MODEL_CARD.md) untuk sumber, split, metrik dan keterbatasannya. Hasil AI `ml_model/suspected/flagged` hanya meminta tinjauan; DNS diteruskan. Aturan dikenal/pribadi/heuristik lama dapat tetap membatasi target secara terpisah.
6. **Matikan analisis AI baru** menghentikan penilaian baru. Temuan yang menunggu penyimpanan diperiksa ulang dan dilepas jika pilihan AI berubah. Temuan yang sudah tersimpan dalam antrean pengiriman tetap mengikuti grant sebelumnya. Gunakan **Hentikan berbagi otomatis** dan sinkronkan penghentian untuk menghentikan pengiriman; informasi yang sudah dibaca penerima tidak dapat ditarik kembali.

Tidak ada jaminan input yang sengaja dipilih akan menghasilkan flag. Jangan menggunakan contoh sintetis atau domain bank yang lolos sebagai bukti akurasi dunia nyata. Model/data rusak membuat analisis tidak tersedia, bukan menghapus catatan atau menganggap target aman.

## Uji aman dan koreksi salah blok

Known berarti cocok aturan dikenal; personal berarti aturan peserta; suspected dapat berasal dari heuristik nama atau sinyal AI lokal dan tetap perlu ditinjau; unknown belum diketahui. AI hanya mempelajari nama domain, bukan isi website/aplikasi. Daftar aktif tetap 10 seed domain dan fixture, sedangkan 480 kandidat Indonesia belum aktif; contoh training tidak otomatis menjadi daftar blokir.

`gempur-block.test`, domain contoh `example.com/net/org`, serta fixture diagnostik lain sengaja tidak menjadi laporan aktivitas atau notifikasi pendamping. Jangan menguji notifikasi judol dengan membuka situs judi. Untuk uji metadata, gunakan domain benign nyata yang dikendalikan penguji, pastikan dapat dibuka sebelum pengujian, lalu tambahkan sebagai aturan pribadi. Pengujian aplikasi memakai fixture jinak milik pengembang, bukan pemasangan aplikasi judi. Catat browser, Secure DNS, jaringan dan cache; DNS-only dapat dilewati DoH/DoT/direct IP/TCP DNS/VPN lain.

Untuk salah blok:

1. Peserta membuka temuan lokal/server pada tab **Deteksi**, memilih **Ajukan salah blok** dan meninjau target yang dikirim.
2. Pendamping memuat **temuan dan permintaan koreksi**, meninjau target, lalu **Setujui target ini** atau **Tolak**.
3. Setelah cooldown 10 menit, peserta membuka **Aturan → Periksa permintaan koreksi** dan mengonfirmasi penerapan lokal.
4. Izin satu kali hanya untuk domain/paket tepat itu; berakhir maksimal 30 menit setelah cooldown. Target lain tetap dibatasi. Approval bukan bukti target aman dan tidak membuka seluruh proteksi.

## Berhenti dan menghapus

Pada kandidat 0.3.7, backend menolak laporan pola nama yang mengklaim blocked. Antrean lama dengan kombinasi tersebut akan memicu penghentian berbagi lokal dan penanda penghentian server. Selesaikan sinkronisasi penghentian, tinjau pilihan lalu beri persetujuan baru bila sesuai. Riwayat lokal tetap ada, sedangkan penghentian grant mengikuti aturan penghapusan temuan server yang sudah berlaku.

Tes integrasi host memeriksa bahwa revokasi yang sudah diterima server tetap berlaku saat backend dibuka kembali dengan database SQLite yang sama. Pada lab dua HP, uji juga pencabutan dari HP peserta saat offline, lalu sambungkan lagi dan periksa status sinkronisasi serta inbox pendamping. [Skenario host](development/2026-11-15.md).

Jika penanda penghentian masih tampil setelah tersambung, periksa kembali origin dan akun peserta. Saat menyinkronkan, respons server harus membuktikan grant nonaktif dengan versi lebih baru atau pasangan sudah tidak aktif pada akun yang sesuai. Setelah konfirmasi, muat ulang inbox pendamping. [Skenario konfirmasi Android](development/2026-11-15.md#validasi-konfirmasi-pencabutan-di-android).

- **Hentikan berbagi otomatis** menghentikan antrean pengiriman lokal; selesaikan **Sinkronkan penghentian** bila offline. Deteksi lokal dapat tetap dipakai tanpa berbagi. Menghentikan layanan/notifikasi tidak membuktikan grant server sudah dicabut; banner tersimpan menunjukkan penghentian yang belum sinkron dan mencegah pengaktifan ulang sebelum sinkronisasi yang sesuai selesai.
- **Hentikan deteksi dan berbagi privat** mematikan tambahan privat di HP peserta. Proteksi DNS dasar dapat dihentikan terpisah dari Beranda. Accessibility dan notifikasi tetap dapat dimatikan melalui Android; tidak ada anti-uninstall.
- **Hapus riwayat deteksi lokal** pada tab Deteksi menghentikan layanan privat dan membersihkan inbox HP itu. Catatan check-in tetap ada; penanda pencabutan server yang belum sinkron dipertahankan. Ini tidak menggantikan penghapusan akun/server.
- **Pendamping → Berhenti berbagi/Akhiri pasangan** mencabut pairing. **Aturan → Hapus akun server** menghapus akun dan data terkait pada database aktif; catatan lokal tetap disimpan. Pengelola menangani backup/WAL sesuai kebijakan retensi. Salinan yang telah dibaca/disimpan penerima tidak dapat ditarik kembali.

Antrean lokal dibatasi 100 temuan dan 24 jam; temuan sejenis digabung per 5 menit. Server membatasi 500 temuan/pasangan, retensi 7 hari dan menolak upload saat batas penuh. Tidak ada jaminan semua alert terkirim. Jangan menyimpulkan peserta berjudi dari koneksi, atau menyimpulkan tidak berjudi ketika laporan kosong/terlambat.

## Uji antrean DNS pada perangkat uji

Gunakan domain benign yang dikendalikan penguji dan resolusi DNS yang diketahui melewati filter. Bandingkan waktu respons DNS sebelum dan selama burst permintaan dengan setelan jaringan yang sama. Catat perangkat, jaringan, jumlah kueri, p50/p95, timeout, dan jumlah temuan yang tiba. Antrean penulis hanya menampung 32 temuan menunggu, sehingga volume laporan dapat turun ketika penyimpanan lambat.

Saat ada temuan tertunda, hentikan berbagi. Sinkronkan penghentian dan konfirmasi grant baru pada pasangan uji. Periksa bahwa laporan lama tidak dikaitkan dengan grant baru dan permintaan baru mengikuti scope yang dipilih. Ulangi dengan pencabutan izin VPN dan catat bahwa pekerjaan yang masih menunggu dibuang. Gunakan emulator terisolasi untuk fixture yang mereset data.

## Uji burst notifikasi pendamping

Pada tab Deteksi pendamping, **Muat bantuan dan koreksi** memakai dashboard pasangan. **Muat temuan** meminta inbox secara terpisah. Untuk skenario backend tanpa deteksi privat, gunakan akun sintetis terpisah dan mode default server. Setelah pairing, kirim bantuan dan koreksi manual. Periksa keduanya dapat dimuat dan kartu umum dapat muncul pada layanan yang aktif. Muat temuan secara terpisah untuk mengonfirmasi bahwa capability privat sedang tidak tersedia. Gunakan konfigurasi lab lain dengan deteksi aktif untuk skenario burst di bawah.

Dengan akun uji yang sudah setuju, buat beberapa temuan dari domain benign milik penguji. Pantau dua polling yang berjarak kurang dari 60 detik. Harapkan satu ringkasan temuan. Selama jeda itu kirim satu permintaan bantuan dan satu koreksi. Periksa bahwa kartu permintaan terpisah muncul pada polling berikutnya. Temuan yang masih baru dan masuk hasil polling dapat menghasilkan ringkasan pada polling setelah jeda berakhir.

Ulangi saat layar terkunci dan setelah kartu ditutup. Periksa isi kartu publik, status baca, serta pembatalan kedua kartu saat layanan dihentikan. Catat waktu pengiriman, polling, dan kemunculan kartu secara terpisah. Jeda dihitung sejak aplikasi meminta Android menampilkan ringkasan dan dimulai ulang saat layanan baru dibuat.

## Sumber dan gate berikutnya

Ditinjau 9 November 2026: [kebijakan monitoring Google](https://support.google.com/googleplay/android-developer/answer/9888380?hl=en) dan [isMonitoringTool](https://support.google.com/googleplay/android-developer/answer/12955211?hl=en) membatasi monitoring orang lain; consent dewasa atau APK privat tidak otomatis membuktikan penerimaan Play/pengecualian Play Protect. [Accessibility policy](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en) membedakan aturan deterministik dan agen keputusan otonom; label parental tidak boleh dipakai untuk kasus dewasa.

Batas platform: [AccessibilityService/HOME](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService#performGlobalAction(int)), [izin notifikasi](https://developer.android.com/develop/ui/compose/notifications/notification-permission), [foreground service](https://developer.android.com/develop/background-work/services/fgs/launch), dan [package visibility](https://developer.android.com/training/package-visibility). Gate berikutnya adalah full build/review lalu uji dua HP, revokasi offline, false positive, fungsi penting dan baterai. Tidak ada klaim kelulusan perangkat sampai bukti aktual dicatat.

## Pemulihan setelah proses mati — kandidat 0.3.8

Pada HP lab yang disetujui, aktifkan sharing lalu hentikan aplikasi melalui Task Manager Android. Buka kembali dan pilih hanya deteksi lokal. Pastikan sharing OFF, riwayat tetap ada dan penanda penghentian server muncul; sinkronkan sebelum memberi izin berbagi baru. Uji juga crash/restart, storage error dan rotasi layar saat layanan masih hidup. Jangan reset/uninstall atau menjalankan fixture destructive pada HP. Ini langkah QA yang belum dieksekusi; fixture vault hanya dikompilasi.

## Uji inbox gagal — kandidat 0.3.9

Pada backend lab sintetis, pertahankan dashboard sehat dan buat request inbox temuan gagal503/429/403. Kirim bantuan dan koreksi; pastikan dashboard tetap diminta sebelum gate retry inbox dan kartu permintaan dapat muncul. Catat waktu request/response, retry, OS request dan tampilan kartu. Setelah inbox pulih, pastikan retry direset dan dedup/cooldown60s tetap berlaku. HTTP401 harus mengakhiri sesi. Ulangi stop/revoke/perubahan akun saat request ditahan. Ini skenario QA perangkat belum dijalankan; request lambat masih dapat memperpanjang satu tick. Jangan mengubah layanan produksi atau data peserta.

## Diagnostik host dan pengukuran perangkat

[DNS_PERFORMANCE.md](DNS_PERFORMANCE.md) memberi baseline primitive pada JVM host. Gunakan hanya untuk memahami biaya komputasi terisolasi; jangan mengubah hasilnya menjadi latency DNS, klaim baterai atau akurasi. Pengukuran HP pada bagian antrean DNS tetap harus dicatat dengan resolver, koneksi, perangkat dan izin yang benar-benar dipakai.

## Uji body error HTTP — kandidat0.3.10

Pada backend/proxy lab sintetis, kembalikan401 dengan HTML, JSON rusak, body besar atau body yang ditahan. Periksa sesi privat berhenti tanpa menunggu body401; riwayat dan pending server-off tetap ada. Bandingkan400/403/404/409/429/500 dengan body rusak: status tetap error dan tidak mengonfirmasi revokasi.200 dengan body terpotong/oversized/JSON rusak harus gagal, bukan ACK. Uji sinkronisasi ulang memakai identitas dan proof yang cocok. Ini QA perangkat/network belum dieksekusi; jangan mengubah proxy produksi atau reset HP.

## Tambahan QA kandidat0.3.11

Pada proxy lab terisolasi, uji respons200 dengan byte UTF-8 truncated/overlong/surrogate dan status non-final/tidak valid. Pastikan tidak ada body sukses/ACK dipakai; pending server-off tetap sampai proof valid yang terikat diterima. Uji karakter multibyte valid,429 rusak,401 tanpa body dibaca dan respons200 normal. Fixture JVM hanya menguji reader/status; belum membuktikan transport Android. Jangan reset/uninstall HP peserta.

Audit catatan regional pada [DOMAIN_REVIEW_AUDIT.md](DOMAIN_REVIEW_AUDIT.md) adalah workflow host terpisah; jangan memakai histori peserta untuk mengisi fixture atau menganggap output audit membuktikan QA APK/dua HP.

## QA respons terlambat kandidat0.3.12

Dengan proxy lab dan akun sintetis, tahan request lalu ganti token/akun/pair; lepaskan respons401 dan sukses. Pastikan hasil lama tidak diterapkan sebagai hasil akunbaru. Ulangi pada akun sama dengan consentoff/syncserveroff/regrant dan instance layananstop/restart;401lama harus melewati epoch/instance recheck. Pertahankan current401 yang memang masihmatching agar tetap stoplokal dan pendingserveroff dibuat sesuaiflow. Simulasikan vaultreadfailure. Uji juga mutasi tepat di antara finalcheck danstop: celah tersebut belum dikunci atomik. Stalegenericerror masih dapat memperbarui state/backoff. Tes JVM hanya kebijakan nilai, bukan bukti transport/serviceAndroid; jangan resetdata peserta.

## QA conditional401 kandidat0.3.13

Di lab sintetis, tahan401 lalu ubah akun/token, epoch grant, atau pilih consent baru pada akun dan epoch yang sama. Completion lama harus tidak mematikan pilihan baru yang sudah diterima. Untuk401 yang masih current, periksa local off, history tetap ada, upload binding cleared dan proof pending server-off terikat. Coba aktivasi saat stop belum selesai: harus ditolak sementara, bukan diterima lalu hilang. Uji kedua urutan cleanup-onDestroy/effects worker, queued START yang ditolak, null/vault/prefs failure dan kegagalan notification/stopService. Tanpa callback teardown, gate tidak boleh melepas sendiri memakai timer. Ulangi UI retry setelah teardown selesai. Lima tes coordinator host bukan bukti wiring Android; dua fixture vault/account hanya dikompilasi dan tetap memakai disposable-emulator opt-in. Jalur manual stop dan generic state/backoff tetap perlu QA terpisah. Jangan reset/uninstall data peserta.

## Uji completion polling lama — kandidat0.3.14

Pada lab sintetis, tahan dashboard/inbox request lalu ubah akun/token, consent lokal/watch/sharing pada akun yang sama, atau revoke epoch. Lepaskan request dengan500/429/IOException serta sukses inbox. Periksa status pilihan baru tidak ditimpa error lama dan retry lama tidak menunda pilihan baru. Ulangi setelah stop/destroy/restart serta ketika vault tidak terbaca; HTTP401 tetap jalur conditionalstop terpisah. Catat waktu tiap tahap dan status grant/proof; status HTTP tidak menggantikan acknowledgement server-off. Tes ini belum dijalankan di HP/emulator. Jangan reset/uninstall atau menjalankan fixture destructive pada HP fisik.

## Uji ACK tertahan — kandidat0.3.15

Pada lab sintetis, tahan respons unggah lalu ubah token/akun, pilih consent baru pada akun sama, atau revoke epoch. Lepaskan sukses dan periksa ACK/status lama ditolak. Ulangi dengan kegagalan simpan vault; jangan menampilkan server_received bila ACK lokal gagal. Uji tetap perlu HP/emulator yang disetujui; fixture destructive hanya emulator disposable dengan opt-in, tanpa uninstall/reset HP.

## Uji grant unggah berakhir — kandidat0.3.16

Pada lab sintetis, tahan respons unggah400/403/404/409 lalu ubah token/akun/consent atau epoch. Pastikan respons lama tidak mematikan grant baru atau menimpa statusnya. Pada konteks cocok, periksa pending server-off dan riwayat tetap ada; coba aktivasi selama cleanup allowance tertahan, lalu ulangi setelah upaya selesai. Uji writer/cleanup/status failure terpisah dan catat hasil sebenarnya; tidak ada klaim pencabutan server hanya dari HTTP error. Langkah ini belum dijalankan pada HP/emulator. Jangan uninstall/reset; fixture destructive hanya emulator disposable yang diopt-in.

## Uji watch pendamping berakhir — kandidat0.3.17

Pada lab sintetis, tahan respons /api/me lalu ganti token/akun, aktifkan ulang watch pada akun sama atau ubah epoch. Lepaskan respons role/device mismatch atau daftar pairing tanpa pasangan aktif; pastikan watch baru/status tidak dimatikan oleh respons lama. Pada konteks cocok, periksa watchOFF dan cancellation/allowance cleanup sesuai cabang, aktivasi ditolak selama upaya efek tertahan lalu dapat dicoba lagi. Uji commitprefsfalse, cancellationexception dan storagefailure terpisah. Belum dieksekusi pada HP/emulator; jangan uninstall/reset atau fixture destructive pada HP fisik.


QA tambahan3Desember (PENDING): tahan request worker lama, hentikan service tanpa reset data, aktifkan service pengganti secara eksplisit, lalu lepas request lama dengan izin/kanal on maupun off. Pastikan worker lama tidak memulai tick/recheck baru atau memicu permissionLost setelah instance ditandai mati. Uji race setelah finalcheck secara terpisah: helper JVM bukan bukti lifecycle OS atau transport. Tidak menjalankan fixture destructive pada HP nyata.


QA4Desember PENDING: tahan tick account_required saat akun/pendingoff/reoptin/epoch/watch berubah; hasil lama tak mematikan sesi baru. Fault vaultwrite setelahcontextmatched harus menullocaltoken meski prefscommitfalse/throw, tanpa klaim durablegrantoff/status/cleanup. Bacaaccount/epochgagal harus tidak fallbackoff sesi lain. Uji allowanceTTL/cleanuptertunda pada failedwrite, publicationfailure setelahdurableoff, storage recovery+coldprocess, dan aktivasi saatcleanup. HelperJVM bukan actualvault/service/HP; fixture destructive hanya emulatordisposableoptin.


QA5Desember PENDING: tahan cleanup setelah matchingvaultwritefailure dengan prefscommitfalse/throw; reoptin/start/sharing/completion harus ditolak selama effectfence. Setelahattempt selesai, exceptionwriteasli dan geninvalid tetap; uji cleanupthrow/returnfalse/allowanceTTL/writerinterleaving/coldprocess tanpa menghapusdata. Unknownaccount/epochread/stale tidakrunoff/cleanup. HelperJVM bukan actualvault/service/framework; fixturedestructive hanyaemulatordisposableoptin.


QA6Desember PENDING: tahan tick sebelum publikasi local_only atau sharing_ready(emptybatch), ubah akun/token/epoch/watch/localoptin/stop-restart, lalu lepas hasil lama. Status lama tidak boleh menimpa pilihan baru; unknownaccount harus menahan local_only. Tambahkan event saat epoch tetap untuk memastikan teks pemeriksaan tidak dibaca sebagai antrean live kosong. Host helper tests bukan actual service/prefs/transport/HP; tidak menjalankan fixture destructive di HP peserta.


QA7Desember PENDING: fault domainclear saja/appclear saja/keduanya pada stop/revoke/auth/conditionalcleanup; pastikan kedua attempt dilakukan dan true tidak dilaporkan saat exception. Uji prefsfalse/statuswritefail/cleanupheld/writerinterleaving/TTL/coldprocess pada perangkat yang disetujui tanpa resetdata. Existing helper JVM firstthrows-secondattempt bukan actualrepository/prefs/HP. Fixturedestructive hanya emulatordisposableoptin.

QA8Desember PENDING: tahan /me/dashboard/inbox sebelum watch guard, lakukan same-account/same-epoch accepted re-opt-in serta perubahan consentVersion/pendingAutomationOffPairing/token/akun/epoch/watch/stop-restart, lalu lepas respons. Snapshot yang sudah usang saat guard tidak boleh dispatch. Uji storage read failure, izin notifikasi berubah, markNotified/cooldown/cleanup berselang dan teardown setelah finalguard secara terpisah; interval terakhir belum atomik. Host helper tests/source review bukan actual service/notification/HP. Jangan reset data HP peserta.

QA9Desember PENDING: tahan upload sesudah batch dipilih tetapi sebelum dispatch guard; lakukan accepted local/watch/sharing re-opt-in dengan akun/epoch sama, perubahan token/consentVersion/pendingoff/account/epoch/watch/stop-restart lalu lepas. Snapshot yang sudah usang saat guard tidak boleh POST; tahan respons sukses sebelum guard kedua dan pastikan ACK lama tidak diproses. Uji unknown/unreadable account/vault dan checked exception, worker/permission loss, serta perubahan sesudah finalguard secara terpisah: request in-flight tidak dibatalkan dan interval finalcheck-to-POST belum atomik. Existing helper JVM bukan actual transport/service/HP. Pertahankan data peserta; fixture destructive hanya emulator disposable opt-in.

QA10Desember PENDING: inject RuntimeException separately at saveLocalOff/prefs, disableSharing/status, stopService and cancelAlerts; verify four attempts stay ordered, the first runtime failure is rethrown after later attempts and same-object exceptions cannot self-suppress. Test prefs commit false, stopService false, cancel failure, allowance cleanup false/throw and final status write failure separately. Attempts are not proof that service/notification/allowances or server consent actually ended. Test held cleanup/re-opt-in/queued START/coldprocess/data preservation on approved devices; JVM helper tests are not actual vault/prefs/framework fault injection. Never reset participant phones; destructive fixture only disposable emulator opt-in.

QA11Desember PENDING: dengan tiga ID sintetis milik Gempur, inject RuntimeException pada cancel LOCAL/COMPANION/REQUEST secara terpisah dan kombinasi; periksa ketiganya tetap dicoba berurutan dan exception pertama/suppressed/self-suppression tetap. Uji null/lookup failure NotificationManager, cancellation tertahan + stop/reoptin, caller stop/auth/watch-off/serviceStopped, status-save failure dan notification re-post sesudah cleanup. Bedakan group failure cancellation dengan group empat fase stop; exception bukan daftar datar atau proof semua notifikasi hilang. Helper JVM bukan actual NotificationManager/framework/HP. Jangan reset data peserta; fixture destructive hanya emulator disposable opt-in.

QA12Desember PENDING: inject true/false dan RuntimeException pada saveLocalOff serta sharing result (vault.disable normal/throw dan clearAllowances true/false); pastikan false tidak melewatkan stopService/cancelAlerts dan status stopped tidak diterbitkan untuk false result pada jalur normal. Bedakan false, perubahan memory, actual persistence, normal API return dan durable/server proof; jangan mengklaim rollback dari commit false. Uji internal error-status write gagal sebelum allowance cleanup, final status write gagal/overwrite, stopService false, pendingproof/history preservation dan cleanupheld/re-optin/queuedSTART terpisah. Production helper matrix bukan actual prefs/vault/framework/HP. Pertahankan data peserta; fixture destructive hanya emulator disposable opt-in.

QA13Desember PENDING: setelah masuk disableSharing, inject vault.disable Exception lalu fallback saveLocalOff/prefs atau state/status RuntimeException, dengan clearAllowances true/false/throw. Periksa operasi diikuti attempt cleanup, Boolean false tidak short-circuit, primary exception identity/suppressed order/self-suppression tetap, dan tidak ada klaim durable vault-off/server-off saat mutation gagal. Uji caller serviceStopped/setLocalEnabled(false) gagal sebelum helper secara terpisah: guarantee baru tidak meliputi entry yang belum tercapai. Tahan cleanup lalu re-opt-in/queued START/writer lain, cek allowance aktual/TTL/pendingproof/history dan status lama/final status failure. Uji AtomicFile sync/close/rename failure, read-back dan coldprocess sebagai bukti terpisah. Existing sync+encodedreadback vault pada epoch berubah tetap; tidak ada readback/fsync baru pada ACKsameepoch. Read-back bukan hardware durability atau transaksi lintas file. JVM helper matrix bukan actual prefs/vault/status/repository/framework/HP fault injection. Pertahankan data peserta; fixture destructive hanya emulator disposable opt-in.

QA14Desember PENDING: inject local-off RuntimeException/Boolean false at setLocalEnabled(false) and serviceStopped, then sharing RuntimeException/handled failure/false and cancelAlerts RuntimeException. Verify ordered attempts, local-off false error/status only after normal completion, primary identity/suppressed nesting/self-guard and retention of pendingproof/history. Test onDestroy shutdownNow failure before serviceStopped and stopForeground skipped after propagated failure separately; ordered callbacks do not prove every lifecycle/framework phase ran or OS cleanup succeeded. Hold cleanup while re-opt-in/queued START/account/allowance writers run, observe actual allowance/TTL/status without resetting participant data. JVM nested-composition tests are not actual prefs/vault/service/NotificationManager/OS fault injection. Destructive fixtures only isolated disposable emulator with explicit opt-in, never participant HP.

QA15Desember PENDING: pada lab sintetis/perangkat terotorisasi, inject RuntimeException pada worker.shutdownNow, owner serviceStopped dan stopForeground secara terpisah/kombinasi; periksa urutan tiga attempt, primary/suppressed identity/self-guard dan nested groups. Ulangi worker null, activated owner serta rejected/nonowning instance: nonowner tidak boleh membersihkan consent global atau menghapus foreground instance lain melalui cabang owner. Bedakan try entry, coordinator teardownFinished attempt, super callback dan efek OS aktual; kegagalan sebelum try, Error/hang/processkill atau teardownFinished throw masih di luar jaminan. Tahan cleanup sambil explicit re-opt-in/queuedSTART/account/allowance writer berjalan, ukur lock/Binder/ANR dan periksa history/pendingproof/TTL tanpa reset data. Existing helper tests/source review bukan actual executor/service/NotificationManager/OS fault injection; fixture destructive hanya emulator disposable opt-in, bukan HP peserta.

Predicate ownsCleanup tetap flag activated existing, bukan proof ownership generasi eksklusif baru. Tambahan attempt failure-path dapat memperpanjang onDestroy/mainthread; ukur ANR/Binder/baterai pada QA, tanpa menambahkan blocking wait sebagai quick fix.

QA16Desember PENDING: pada lab sintetis/perangkat terotorisasi, hilangkan izin/kanal notifikasi lalu inject RuntimeException pada PrivateMonitoring.stop, state/status dan stopSelf secara terpisah/kombinasi. Periksa stop→status tetap satu blok (status tidak dijalankan bila stop melempar), stopSelf tetap dicoba sesudah stop/status RuntimeException, dan primary/suppressed identity/self-guard/nested groups tetap. Ulangi stop normal dengan handled false/storage_error dan periksa status permission-required tidak ditafsirkan sebagai queue/grant/OS sudah off. Tahan callback sambil reoptin/queuedSTART/account/allowance writers berjalan; periksa status lama, pendingproof/history/TTL dan efek OS aktual. Existing aggregator tests/callsite review bukan actual prefs/vault/NotificationManager/service/framework/HP fault injection. Error/hang/processkill, permission-query/finalcheck race, onDestroy/finally dan ownership tetap perlu QA terpisah. Fixture destructive hanya emulator disposable opt-in, bukan HP peserta; pertahankan data/instalasi.

Include permissionLost before activation and while watch recheck holds the existing NOTIFICATION_LOCK; this is not a newly generation-bound/startId-bound stop or proof every cleanup caller runs outside context locks. Measure extra failure-path latency separately, without assuming zero StrictMode violations means no ANR.

QA17Desember PENDING: pada lab sintetis/perangkat terotorisasi, periksa cabang onStartCommand untuk ACTION_STOP sah dari tombol dan deleteIntent/dismiss notifikasi, intent null, action null/unknown serta predicate nonprivate melalui source/isolation review. Jangan menganggap semua non-START malformed. Inject RuntimeException stop dan stopSelf secara terpisah/kombinasi; periksa dua attempt berurutan, primary identity/non-primary suppressed/self-guard/nested groups dan suppression-disabled diagnostics. START_NOT_STICKY hanya diharapkan saat kedua callback kembali normal; throw tidak mengembalikan nilai itu. Ulangi stop normal dengan handled false/storage_error dan bedakan callback return, actual service/notification state, durable grant serta matching server proof.

stopSelf() tetap tanpa startId; tahan callback sambil queuedSTART/reoptin/account/allowance writers berjalan untuk menilai ownership/finalstatus/repost/TTL secara terpisah. Tidak ada jaminan perintah lama tak mempengaruhi generasi baru. Ukur main-thread/lock/Binder/ANR/baterai; existing helper tests/callsite review bukan actual prefs/vault/service/NotificationManager/framework/HP fault injection. Error/hang/processkill, permissionLost dan onDestroy/finally tetap memerlukan skenario tersendiri. Pertahankan data/instalasi peserta dan signer asli; fixture destructive hanya emulator disposable dengan opt-in, bukan HP peserta.

QA18Desember PENDING: pada lab sintetis/perangkat terotorisasi, uji serviceStopped dengan local-off true/false/RuntimeException, vault.disable normal/handled Exception, clearAllowances true/false/throw dan fallback-status failure. False sharing/allowance harus ikut hasil caller; cancelAlerts tetap dicoba sesudah sharing false/RuntimeException, tanpa mengubah urutan local-off→sharing→cancel. setLocalEnabled(false)/caller public void lain tetap baseline dan memerlukan skenario UI sequencing tersendiri. Periksa false tanpa short-circuit, RuntimeException primary/suppressed/self-guard/nested groups dan suppression-disabled diagnostics. Uji error copy yang mencakup pilihan/sharing/allowance, status lama atau setelah pilihan lebih baru, serta cancel failure/repost/TTL tanpa menafsirkan normal return sebagai seluruh OS/storage/server-off selesai.

Satu testmethod produksi nested Boolean matrix (4Boolean×8failuremask×2identitymode=64kasus) per varian menguji komposisi helper, bukan actual prefs/vault/service/NotificationManager/OS fault injection. Tahan cleanup sambil reoptin/queuedSTART/account/allowance writer; ukur lock/main-thread/Binder/ANR/baterai dan periksa history/pendingproof tanpa reset. Manualstop-restartownership/finaleffects dan Error/hang/processkill tetap skenario terpisah. Gunakan data sintetis dan signer asli; fixture destructive hanya emulator disposable opt-in, bukan HP peserta.

QA19Desember PENDING: pada lab sintetis/perangkat terotorisasi, uji disableAutomaticSharing localToo=true/false dengan RuntimeException tiap fase disableSharing/appclear/domainclear/setLocalfalse/stop serta kombinasi primary/reused/selfguard/nested/suppression-disabled. Periksa lima callback tetap berurutan, dua terakhir no-op untuk localToo=false, dan semua attempt setelah exception dilakukan sebelum primary diteruskan. Pair lookup sebelum helper dapat menggagalkan entry; publicvoid/repository false tetap tidak menjadi exception. Tail pending-pair/render/sync harus tetap dilewatkan saat group throw dan history-clear caller tidak melanjutkan penghapusan. Direct stop UI presentation dan retry/sync recovery tetap perlu review terpisah.

Existing helper tests dan callsite review bukan actual Activity/prefs/vault/repository/service/NotificationManager/framework/OS fault injection. Periksa state OS, status setelah pilihan baru, pending matching proof/history, allowanceTTL/repost dan cleanupheld/reoptin/queuedSTART secara terpisah dari callback return. Ukur main-thread/lock/Binder/ANR/battery; tidak ada blocking awaitTermination. Pertahankan data/instalasi dan signer asli. Fixture destructive hanya emulator disposable opt-in, bukan HP peserta; Error/hang/processkill di luar jaminan RuntimeException.

QA20Desember PENDING: pada lab sintetis/perangkat terotorisasi, tekan masing-masing tombol langsung penghentian (localToo=true/false) dan inject RuntimeException sinkron pada pair lookup, local attempt group serta tail pending-pair/render/sync. Periksa catch listener mencoba info dengan judul “Penghentian belum terkonfirmasi” dan copy tetap konservatif tanpa interpolasi exception. Jangan menganggap handled false/normal return ikut terdeteksi; tidak ada forced render/sync/retry. Tetap periksa bahwa shared lima attempt dan history-clear caller abort saat throw tidak berubah. Dialog bukan proof data tidak berubah, service/notification OS sudah off atau matching server revocation.

Ulangi Activity rotation/back/finishing/destroyed, info no-op atau throw, dialog lifecycle dan accessibility/TalkBack/fontbesar. Catch hanya synchronous RuntimeException yang mencapai listener, bukan async failure/Error/hang/processkill atau jaminan semua crash tertangani/dialog terlihat. Ukur latency mainthread/lock/Binder/battery; source review dan helper JVM tests bukan actual Activity/prefs/vault/NotificationManager/OS fault injection. Preserve instalasi/data dan signer asli; fixture destructive hanya emulator disposable opt-in, bukan HP peserta. Pending proof/history/TTL/repost/heldcleanup-reoptin/queuedSTART tetap gate terpisah.

QA21Desember PENDING: pada lab sintetis/perangkat terotorisasi, lakukan cold-process/reopt-in dengan token proses null dan prefs lama false/true. Inject vault.disable normal/throw serta clearAllowances true/false/throw; periksa local_enabled=true/token baru/activationCommitted tidak dicapai sesudah known cleanup false. Verifikasi urutan vault→cleanup, sole production caller null-token sebelum helper, targeted fixed copy/cause serta pending proof/history/allowance TTL tanpa menganggap false sebagai rollback. Jika vault disable melempar, jangan mengklaim cleanup sesudahnya tetap dicoba. Ulangi existing-live-token branch secara terpisah; ini bukan guard semua reopt-in atau worker lifecycle.

Periksa startup catch yang memanggil off cleanup: cleanup dapat throw/mask feedback, sehingga message bukan visible-dialog proof atau seluruh UI recovery. Tahan cleanup sambil reoptin/account/allowance writers berjalan, periksa status-after-choice/repost/TTL/queuedSTART/finaleffects. Existing helper JVM/source review bukan actual prefs/vault/repository/Activity/OS fault injection, durability/readback/fsync atau server-off proof. Pertahankan instalasi/data dan signer asli; fixture destructive hanya emulator disposable opt-in, bukan HP peserta. Error/hang/processkill dan pengukuran mainthread/lock/Binder/battery tetap gate terpisah.

QA22Desember PENDING: pada lab sintetis/perangkat terotorisasi, injeksi activation failure sebelum enable/start dan setelah start berhasil pada render/postDelayed scheduling. Uji recovery setLocalEnabled(false) normal/handledfalse/RuntimeException dan info normal/no-op/throw, termasuk kombinasi/reused exception/suppression-disabled. Periksa dua recovery attempt off-cleanup→info, primary recovery exception serta suppressed/self-guard existing; original activation Exception tetap handled dan bukan primary recovery. Copy harus tetap konservatif tanpa raw failure message, off/rollback/data-unchanged claim. Tidak ada full-stop call baru atau jaminan service belum pernah aktif.

Uji Activity rotation/Back/finishing/destroyed, TalkBack/fontbesar dan delayed render async secara terpisah: info attempt bukan visible-dialog/all-crash proof. Existing helper regressions/source review bukan actual Activity/prefs/vault/dialog/OS fault injection. Shared five-phase shutdown/history-clear abort/reopt-in known-false guard, pending proof/history, handledfalse/publicvoid, heldcleanup/reoptin/TTL/repost/status-after-choice/queuedSTART/finaleffects tetap perlu skenario sendiri. Pertahankan data/instalasi dan signer asli; fixture destructive hanya emulator disposable opt-in, bukan HP peserta. Error/hang/processkill, main-thread/lock/Binder/ANR/battery serta durable storage/server-off proof tidak diklaim.

## QA reopt-in setelah kegagalan vault — 23 Desember 2026

PENDING actual Android fault injection: pada emulator disposable opt-in, uji restoringConsent dengan token null pada cold process dan reopt-in proses sama, prefs lama true/false. Inject konstruktor vault/disable checked Exception/RuntimeException, lalu cleanup true/false/RuntimeException; periksa attempt vault→cleanup, primary identity/immediate cause wrapper, later suppressed/selfguard serta suppression-disabled. Cleanup false setelah operasi normal harus menahan pref true/token baru/activationCommitted; false sesudah operasi melempar harus mempertahankan failure operasi, bukan guard baru. Error/hang/processkill tidak dijanjikan cleanup.

Dua metode JVM baru menguji helper produksi (12 matriks + reused primary), bukan actual prefs/vault/repository/Activity/service/OS. Instrumentation hanya dikompilasi. Tahan cleanup sambil pilihan/account/writer lain berubah dan ukur lock/main-thread/Binder/ANR/battery secara terpisah. Periksa pending proof/history/TTL/repost tanpa menganggap false sebagai rollback atau true sebagai server-off/hardware durability. Jangan menjalankan fixture destructive pada HP peserta atau menghapus instalasi/data/signing lama.

## QA hasil local-off — 24 Desember 2026

PENDING actual fault injection pada emulator disposable opt-in: uji local-off true/false/RuntimeException dan disableSharingWithResult normaltrue/handledfalse/RuntimeException. Pastikan urutan local-off→sharing tetap, hasil false baru menjadi guard setelah normal attempts; fallback vault Exception tetap handledfalse dan primary/suppressed nested/selfguard existing dipertahankan bila RTE. Copy harus mencakup pilihan/sharing/allowance tanpa rawdetails atau janji rollback/OS/server-off.

Pada shared five-phase UI shutdown, guard local-off baru tetap diikuti attempt callback5 PrivateMonitoring.stop; history-clear harus abort bila shutdown group throw dan render/sync tetap dapat dilewatkan. Pada activation recovery, local-off guard tetap diikuti info attempt dengan fixed conservative copy; original activation exception tetap handled. Uji dialog no-op/throw, finishing/destroyed/rotation/Back/TalkBack/fontbesar terpisah. Helper JVM/source review bukan actual prefs/vault/repository/Activity/service/OS fault injection. Pertahankan data/instalasi; jangan jalankan fixture destructive pada HP peserta. Held cleanup/reoptin/writer/status-after-choice/TTL/repost/queuedSTART/ANR/battery masih gate sendiri.


Koordinasi UI: MainActivity.disableAutomaticSharing kini memakai outer runAll dua callback: callback1 adalah existing inner runAll lima fase, callback2 existing try/catch penyimpanan pendingAutomationOffPairing. Pair lookup tetap sebelum group; final String snapshot mempertahankan pasangan yang sama tanpa resnapshot. Callback marker tetap dicoba setelah inner group melempar RuntimeException; actual store.put hanya bila snapshot pendingPairing nonempty. Persistence tetap satu callsite dan berurutan sesudah lima attempt, termasuk guard false baru saat vault gagal. Pair lookup failure sebelum outer entry serta Error/hang/processkill tidak dicakup. Pending-write Exception masih ditangani catch existing; info dapat no-op/throw. Copy markerfailure kini “Penghentian lokal diminta; catat pasangan server yang masih perlu dinonaktifkan.” Later info RuntimeException mengikuti primary/suppressed/selfguard nested existing. Ini attempt marker fallback legacy, bukan matching durable vault/server-off proof, atomic account binding atau semua storagefailure detection. Render/sync tetap sesudah outer group dan hanya pada jalur normal; history-clear tetap abort ketika outer group throw.

## QA stop lokal dan koreksi aplikasi — 25 Desember 2026

PENDING actual fault injection pada emulator disposable opt-in: stop normal/RuntimeException dan app-clear normal/RuntimeException, termasuk first/later identity reuse, suppression disabled dan nested exception. Pastikan stop→app-clear attempt, first identity retained, arrays reset hanya kedua callback normal; Error/hang tidak digeneralisasi. Review keempat caller: tombol error dapat melewatkan info; revokePairing tetap dapat abort pendingRevocation/pair-clear dalam store lock; deleteRemoteAccount tidak mengirim DELETE sesudah RTE; local disconnect tidak meneruskan clearRemote/tail. Stop normal handledfalse belum menjadi failure baru pada caller ini. Existing helper JVM regressions/source review bukan actual prefs/vault/AppRisk/Activity/framework/OS fault injection.

Uji preserve-data upgrade dengan actual APK+signer asli/versionCode43 dan preflight offline, lalu permission/notifikasi/lifecycle/rotation/Back/TalkBack/fontbesar. Held stop/app-clear/reoptin/account-writers/status-after-choice/TTL/repost/queuedSTART/lock-I/O/ANR/battery memerlukan bukti sendiri. HP peserta tidak menjalankan fixture destructive; jangan uninstall/reset untuk menghindari mismatch signer.

## QA feedback error card privat — 26 Desember 2026

PENDING actual Activity fault injection pada emulator disposable opt-in: privateAutomation render failure→error card→tap stop, stop normal/handledfalse/RuntimeException, inner app-clear normal/throw/reused primary. Pastikan catch hanya stop; failure info satu attempt lalu return, normal info tidak dijalankan pada stopthrow. Normal info di luar try: bila dialog normal melempar, jangan muncul retry/failure dialog karena catch stop. Info finishing/destroyed no-op, show throw, Back/rotation/TalkBack/fontbesar dan pesan tidak terlihat perlu bukti perangkat tersendiri. Existing helper JVM regressions/source review bukan Activity/dialog/prefs/vault/service/OS fault injection.

Tiga caller shared helper lain tetap abort tails/pendingRevocation/DELETE/clearRemote saat RuntimeException; history-clear abort dan markerproof tidak dihapus tanpa matching proof. Normal publicvoid stop dapat menyembunyikan handledfalse/storage_error; dialog bukan status OS/storage/server-off. Preserve-data upgrade membutuhkan actualAPK+signer asli/versionCode44/offlinepreflight, tanpa uninstall/reset HP peserta.

## QA pesan cleanup — 27 Desember 2026

PENDING actual disposable emulator opt-in: suntik sentinel sintetis pada stop/sharing/clear/render/account-read Exception untuk dua catch dan pastikan UI tetap fixed copy tanpa raw sentinel. Initial delete account tetap return sebelum DELETE; history stop failure tidak menjalankan clear, clear/render failure tidak menjanjikan rollback. Info finishing/destroyed no-op/throw, rotation/Back/TalkBack/fontbesar tetap perlu QA; source review bukan actual Activity/dialog/fault injection. Other rawmessage callbacks belum seluruhnya diubah. Upgrade preserve-data membutuhkan actual APK+signer asli/versionCode45/offline preflight; jangan uninstall/reset HP peserta. Matching server-off proof/pending markers tidak dihapus dari status/dialog saja.

## Feedback pencabutan dan penghapusan — 28 Desember 2026

P-FR-52: Tiga existing catch info pada syncRevocation initial remoteContext read, response/postprocessing syncRevocation dan response/postprocessing deleteRemoteAccount memakai copy tetap tanpa raw exception. Tidak mengubah catchscope/Exceptiontype/order/return atau pinned DELETE/ACK/accountbinding/pendingmarker. Initialcatch tetap return sebelum request; responsecatch dapat mengikuti revoked/deleted=true, ACK, partial localwrites/render/successinfo sehingga pesan unconfirmed bukan negative serverresult/rollback/permission to delete proof. Cakupan ordinary+private tetap; generic remote/work rawpath dan callback lain terpisah. Info dapat no-op/throw, bukan display/allcrash/storage/OS/serverproof.

QA PENDING actual Activity/dialog sentinel: remoteContext throw sebelum request; response revoked/deleted missing/false; ACK throws/false, stale account earlyreturn, partial localwrites/clearRemote/render/successinfo throw setelah servertrue. Pertahankan exactproof matching dan marker cleanup predicates, initial return/no request, fixedcopy tanpa sentinel. Generic worker/request failure path tetap dapat rawmessage; catch tersebut tidak mencakup seluruh async failure. Dialog no-op/throw, rotation/Back/TalkBack/fontbesar perlu bukti perangkat. Existing helper JVM regressions/source review bukan UI sentinel/fault injection. Destructive fixtures hanya disposable emulator opt-in, bukan HP peserta.

## QA generic remote feedback — 29 Desember 2026

PENDING disposable emulator opt-in: sintetis null/non-null/sentinel Exception, checked/RTE/ApiException non401 dan401; cocokkan satu fixed non401 message tanpa endpoint/token/target/message echo. Uji work fails sebelum/sesudah server mutation/localwrite dan runOnUiThread scheduling; jangan simpulkan not-sent/rollback. Typed401 dialog/localdisconnect branch dan busy=false/lifecycle guards tetap. done callback yang queued lalu throw, worker.execute rejection, toast failure, Error/hang/processkill di luar klaim catch ini. Info no-op/throw/rotation/Back/TalkBack/fontbesar memerlukan QA nyata. Existing helper JVM/full build dan source review bukan actual generic-worker/dialog/sentinel/OS fault injection. HP peserta tidak menjalankan fixture destructive atau reset data; preserve actualAPK/signerasli/versionCode47/offlinepreflight.

## QA penolakan worker — 30 Desember 2026

PENDING actual Activity pada disposable emulator opt-in: shutdown executor aktual lalu panggil remote dengan busy awal false; pastikan targeted rejection mengembalikan busy=false sebelum fixedinfo dan tidak memantulkan sentinel. Uji normal accepted task, busy awal true, typed401/non401, failure work dan scheduling, queued done throw, Toast failure sebelumtry, info no-op/throw/rotation/Back/TalkBack/fontbesar. Pastikan tidak ada retry/executor replacement dan task lama/inflight tidak diasumsikan batal. Self-test submission terpisah tetap backlog. JVM/helper regressions dan source/full build bukan actual Activity/executor-injection/framework/OS QA. Tidak reset/menjalankan fixture destructive pada HP peserta; actualAPK/signerasli/versionCode48/offlinepreflight tetap gate upgrade.

## QA penolakan self-test worker — 31 Desember 2026

PENDING actual Activity pada disposable emulator opt-in: actualexecutor shutdown→tap selftest dengan busyawalfalse, pastikan reset sebelum fixedinfo dan sentinel tidak dipantulkan; busyawaltrue tetapreturn, acceptedtrue/false dan acceptedquery/work/schedulingfailure/queuedinfo throw tetap diuji terpisah. Uji info no-op/throw/rotation/Back/TalkBack/fontbesar dan tasklama/inflight. Source/helper JVM/full build bukan Activity fault atau DNS/battery/ANR benchmark. Tidak reset/fixture destructive pada HP peserta; originalinstalledAPK+signerasli/versionCode49/offlinepreflight tetap gate upgrade.


## QA accepted self-test failure — 1 Januari 2027

PENDING actual Activity pada disposable emulator opt-in: inject RuntimeException dari selfTest sebelum/selama query, lalu tahan UIqueue dan buktikan busy belum diasumsikan reset sampai recovery action berjalan; cocokkan fixedinfo tanpa sentinel/rawdetails. Uji normal true/false callback unchanged, submission rejected branch PR55, scheduling recovery throw/queuedinfo no-op-throw/rotation-Back/TalkBack-fontbesar. Tidak retry atau mengganti executor. Source/full/helper JVM bukan Activity/OS/DNSlatency/battery/ANR proof. HP peserta tidak reset/destructivefixture; originalinstalledAPK/signerasli/versionCode50/offlinepreflight tetap gate.

## QA persiapan remote — 2 Januari 2027

PENDING disposableemulator opt-in: syntheticToastmake/show RuntimeException/null-sentinel/partialframeworkeffects; pastikan busyfalse sebelum fixedinfo dan worker.execute tidakdicapai; info no-op/throw tidakretry/recatch. Busyawaltrue return; normalToast→worker submission/typed401/non401/queuedDone/selfTestPR56 tetap. Error/hang/async/nocallbackOS di luar. Source/helperJVM/fullbuild bukan actualActivity/Toastfault injection. QArotationBack/TalkBack/fontbesar/performance pending. HP peserta preserveAPK/data/signerasli/versionCode51/offlinepreflight, tidakreset/destructivefixture.
