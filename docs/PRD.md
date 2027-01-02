# PRD — Gempur

| Atribut | Nilai |
| --- | --- |
| Versi | 0.3 — baseline dasar, uji privat dan eksperimen AI domain lokal |
| Tanggal | 9 November 2026, WIB |
| Status | Spesifikasi dan kandidat alpha; hasil build/perangkat mengikuti readiness, bukan status dokumen ini |
| Pemilik kebutuhan | Pemilik repository Gempur |
| Fokus | Mengurangi akses judi online dan memudahkan dukungan keluarga |
| Pengguna awal | Peserta dewasa yang memakai Android dan bersedia didampingi |
| Perangkat pendamping | Browser pada versi dasar; Android native untuk polling/notifikasi uji privat |
| Pilot yang diusulkan | Satu pasangan peserta–pendamping, 14 hari setelah validasi teknis |
| Bahasa produk | Bahasa Indonesia |

> Dokumen ini menetapkan perilaku produk yang diinginkan. Angka target, durasi, stack, dan tahapan yang berlabel usulan belum merupakan hasil pengujian atau keputusan pengguna. Pinjol dan pengelolaan utang berada di luar versi ini.

## Adendum uji privat — keputusan 9 November 2026

Pemilik memilih **uji APK privat** untuk deteksi/pemblokiran tambahan, pemberitahuan temuan kepada pendamping, serta persetujuan salah blok. Adendum ini mengubah batas manual-only **hanya untuk `privateDebug`**, beridentitas `id.gempur.app.private.debug`. Default debug/release tetap manual. Server juga default menolak private monitoring; flag operator tidak dapat mengaktifkan fitur pada build biasa. Ini belum merupakan penerimaan Play atau pengecualian Play Protect. [S1][S11]

| Requirement privat | Perilaku dan batas penerimaan |
| --- | --- |
| P-FR-01 | Consent deteksi lokal dan consent berbagi otomatis terpisah, default mati. Peserta memilih scope domain/aplikasi untuk pasangan yang telah dikonfirmasi; perubahan grant memiliki versi sendiri. |
| P-FR-02 | Pisahkan known/personal/suspected/unknown. Aturan domain dikenal tetap otomatis; pola nama hanya dugaan yang ditandai tanpa blokir setelah opt-in. AI domain tambahan mengikuti adendum 0.3 di bawah, tanpa pembacaan isi HTTPS atau jaminan semua target dikenali. |
| P-FR-03 | Analisis nama/paket aplikasi bersifat lokal, terbatas pada subset launcher yang terlihat melalui query MAIN/LAUNCHER; headless/seluruh inventaris tidak tercakup dan tidak ada QUERY_ALL_PACKAGES pada varian mana pun. Accessibility opsional hanya menerima event paket dan menandai dugaan untuk ditinjau tanpa HOME; bukan suspend aplikasi, firewall, pembacaan teks layar, atau pencegahan uninstall. Aplikasi sistem/fungsi penting dikecualikan. |
| P-FR-04 | Unggah hanya temuan sesuai scope: target domain/paket, alasan/verdict, tindakan, waktu bucket dan count gabungan. Tidak mengunggah URL lengkap, general browsing history, inventaris aplikasi, atau stream foreground. Fixture diagnostik dikecualikan. |
| P-FR-19 | HTTP401 tetap kegagalan autentikasi tanpa membuka body. Body diagnostik gagal tidak boleh menghapus status HTTP error; sukses rusak/oversized tidak boleh menjadi acknowledgement. Status error sendiri bukan bukti pencabutan server. |
| P-FR-18 | Ketika consent lokal dipulihkan tanpa token consent proses yang masih hidup, hentikan grant lama secara durable sebelum memulihkan deteksi lokal. Jangan mengirim antrean lama atau menghapus penanda server-off; consent berbagi baru menunggu sinkronisasi. |
| P-FR-17 | Validasi laporan baru name_heuristic mewajibkan suspected/flagged. Server menolak seluruh batch bila satu laporan mengklaim blocked. Riwayat tersimpan tetap dibaca dengan tindakan yang tercatat. |
| P-FR-05 | Antrean lokal terenkripsi terbatas, TTL 24 jam, penggabungan target per 5 menit dan deduplikasi ID. Server menahan maksimal 500 temuan/pasangan selama 7 hari, dengan batas batch/rate dan versi grant. Tidak ada klaim pengiriman seluruh kejadian. |
| P-FR-06 | Native pendamping memakai layanan foreground yang dimulai pengguna dan polling sekitar 30 detik. Ringkasan temuan pendamping dibatasi sekali per 60 detik per layanan. Permintaan bantuan dan koreksi memakai notifikasi terpisah. Notifikasi umum pada lock screen; detail di app. Bukan FCM/Web Push, status live, jaminan 24/7, atau bukti manusia membaca. |
| P-FR-07 | Salah blok diajukan peserta untuk jenis dan target tepat satu domain/paket. Pendamping meninjau; persetujuan memiliki cooldown 10 menit dan kedaluwarsa maksimal 30 menit setelah cooldown. Peserta tetap harus menerapkan lokal dengan permit satu kali. Tidak ada global unlock. |
| P-FR-08 | Off/revoke/logout/delete menghentikan pengiriman terkait. Hapus riwayat deteksi lokal menghentikan tambahan privat dan membersihkan inbox HP, tetap menyimpan penanda penghentian server yang belum sinkron. Penghentian layanan/notifikasi bukan bukti revokasi server; re-enable ditahan sampai sinkronisasi grant yang sesuai. Saat offline, penghentian lokal segera dan revokasi server menyusul; salinan yang telah dilihat tidak dapat ditarik kembali. |
| P-FR-09 | Rilis pilot memerlukan full build/lint varian biasa dan privat, review independen, isolasi manifest release, serta bukti dua HP. Daftar aktif tetap 10 seed domain dan fixture; 480 kandidat Indonesia belum otomatis aktif. |
| P-FR-10 | Pemeriksaan offline upgrade privat memverifikasi application ID, signature, sertifikat yang sama dan versionCode meningkat. QA perangkat memeriksa data dan consent setelah upgrade. |
| P-FR-11 | Lab USB memakai server loopback dengan database akun uji tersendiri. Uji host memeriksa health, isolasi database dan konflik port. Uji perangkat memeriksa ADB reverse dan pairing dua HP. |
| P-FR-12 | Setelah backend dibuka kembali dengan database yang sama, izin yang dicabut tetap nonaktif, inbox otomatis kosong, dan laporan dengan versi izin lama ditolak, termasuk setelah peserta memberi izin baru. |
| P-FR-13 | Klien mempertahankan penghentian tertunda ketika konfirmasi tidak lengkap atau versi izin masih sama/lebih lama. Respons harus mengonfirmasi status nonaktif atau berakhirnya akses pasangan, dan penanda privat harus cocok dengan origin, profil, pasangan, versi izin dan UUID pencabutannya. |
| P-FR-14 | Dalam polling pendamping, proses bantuan dan koreksi sebelum memuat temuan. Dashboard diperiksa sebelum gate retry inbox. Retry inbox terpisah dari dashboard; HTTP401 tetap mengakhiri sesi. Dashboard gagal, I/O lambat dan lifecycle masih dapat menunda siklus. Pemuatan manual bantuan/koreksi memakai dashboard saja. |
| P-FR-15 | Pemegang kunci dapat membuat APK upgrade privat dari evidence full PASS. Output hanya dibuat bila signature cocok dengan APK lama dan versionCode lebih tinggi. APK input dan output yang sudah ada dipertahankan. |
| P-FR-16 | Pemeriksaan host lab USB melaporkan kesiapan backend privat loopback dan pemetaan ADB reverse untuk dua perangkat pilihan. Pemeriksaan tidak mengubah pemetaan, APK atau data. Hasil preflight tidak membuktikan koneksi aplikasi atau QA HP. |

Skenario dan langkah setup berada pada [PRIVATE_TEST_GUIDE.md](PRIVATE_TEST_GUIDE.md); detail antarmuka pada [kontrak privat](PRIVATE_AUTOMATION_CONTRACT.md). Bagian berikut tetap menjelaskan baseline dan kebutuhan jangka panjang; keberadaan kode tidak menandakan seluruh acceptance telah lulus.

## Adendum AI domain lokal 0.3 — 9 November 2026

Pemilik meminta AI dan pengujian akurasi yang tinggi. Implementasi memakai inferensi lokal tanpa API berbayar atau pengiriman target/konten ke penyedia AI. Batas penerimaan ditentukan oleh bukti evaluasi, bukan janji angka sebelum pengujian. [Model card](LOCAL_AI_MODEL_CARD.md) menjelaskan hasil dan keterbatasannya.

| Requirement AI privat | Perilaku dan bukti penerimaan |
| --- | --- |
| A-FR-01 | Model regresi logistik char-ngram yang dilatih dari data hanya menilai nama domain. Ia tidak menilai isi halaman, screenshot, perilaku aplikasi atau diagnosis kecanduan. |
| A-FR-02 | Pilihan AI lokal terpisah dan default mati termasuk upgrade; hanya privateDebug dengan model immutable yang lolos hash/parser. Ordinary memakai stub tanpa aset model. |
| A-FR-03 | AI hanya mengeluarkan suspected/flagged untuk ditinjau; tidak memblokir otomatis. Aturan known/personal/diagnostic/exact allowance dan heuristik lama tetap mempunyai prioritas terpisah. |
| A-FR-04 | Dataset dipin pada commit+hash dengan lisensi/atribusi; kategori publik diperlakukan sebagai proxy label. Tidak mengaktifkan domain training sebagai aturan blokir hanya karena ikut dataset. |
| A-FR-05 | Pisahkan registrable domain/keluarga merek dan source holdout; vocabulary train-only. Split/model selection dibekukan sebelum final test dan tidak diubah menggunakan hasil test. |
| A-FR-06 | Laporkan precision/recall/FPR/accuracy/PR-AUC, support/confusion matrix, coverage/abstain, confidence interval dan holdout secara terpisah untuk model, heuristik dan guard. Benchmark domain tidak membuktikan akurasi aplikasi atau dunia nyata. |
| A-FR-07 | Model/input rusak atau dukungan fitur rendah menyebabkan abstain, bukan safe verdict. Feature-support check tidak dianggap universal OOD detection. Skor belum dikalibrasi sebagai peluang. |
| A-FR-08 | Blokir otomatis AI tetap ineligible tanpa independently adjudicated real-world labels, precision lower bound satu sisi 95% ≥99%, FPR upper bound ≤0,1%, nol critical false block dan holdout relevan. Proxy feed tidak memenuhi syarat independensi. |
| A-FR-09 | Preview nama domain tidak membuka situs atau membuat laporan. Sinyal dari jalur DNS nyata hanya dibagikan jika scope domain/grant aktif; alasan ml_model hanya sah untuk domain+suspected+flagged, tanpa skor/model version/konten baru dalam payload. Backend 0.3 harus menyatakan localDomainAiSignals. |
| A-FR-10 | AI-off menghentikan penilaian baru, bukan menarik kembali antrean lama. Penghentian pengiriman tetap lewat sharing-off/revokasi dengan pending server-off yang dipertahankan. Uji HP, performa, DoH dan batas jaringan tetap gate terpisah. |

## 1. Ringkasan keputusan

Bangun aplikasi Android yang membantu pemilik HP membatasi akses judol di perangkatnya sendiri, disertai dashboard pendamping yang menerima informasi yang secara jelas dipilih untuk dibagikan peserta.

Produk memiliki tiga fungsi utama:

1. **Mengurangi akses:** memblokir domain judi yang telah masuk daftar lokal, tanpa bergantung pada dashboard pendamping.
2. **Membantu saat dorongan muncul:** menyediakan tombol meminta dukungan dan rencana kegiatan pengalihan yang ditentukan peserta.
3. **Membantu pendamping bertindak:** menampilkan permintaan bantuan, ringkasan yang dibagikan, dan permintaan koreksi blok yang keliru.

**Keputusan distribusi:** versi dasar menggunakan proteksi lokal dan pengiriman informasi yang dipicu peserta. Otomasi dewasa hanya menjadi kandidat uji privat yang dijelaskan pada adendum, bukan komitmen Play MVP. Kebijakan monitoring serta data flow tetap harus ditinjau; consent tidak menjamin penerimaan distribusi. [S1]

**Keputusan kendali:** persetujuan pendamping memberi friksi pada perubahan aturan di dalam aplikasi. Produk tidak menjanjikan tidak dapat dihapus, tidak dapat dimatikan, atau mampu mengunci seluruh Settings Android. [S2]

**Keputusan hasil:** aplikasi merupakan alat bantu pendampingan. Jumlah blok dan nihilnya laporan tidak membuktikan peserta berhenti berjudi atau pulih.

## 2. Masalah yang diselesaikan

Peserta dapat mengalami dorongan berjudi berulang melalui browser, tautan pesan, atau aplikasi. Keluarga sulit membantu pada saat yang tepat, sedangkan pemblokir biasa dapat dihentikan ketika dorongan sedang tinggi.

Permasalahan produk:

| Masalah | Kebutuhan pengguna |
| --- | --- |
| Akses ke judol mudah dan berulang | Hambatan akses yang bekerja sepanjang mekanisme proteksi lokal aktif |
| Dorongan muncul ketika sendirian | Cara cepat meminta pendampingan tanpa harus menjelaskan panjang |
| Keluarga terlambat mengetahui kebutuhan bantuan | Permintaan dukungan yang jelas, dengan status pengiriman yang jujur |
| Situs normal ikut terblokir | Koreksi terarah yang tidak membuka seluruh proteksi |
| Informasi teknis mudah disalahartikan | Status yang memisahkan kondisi perangkat, data lama, dan laporan peserta |
| Pemantauan berlebihan merusak kepercayaan | Persetujuan yang jelas, data minimal, serta kendali untuk berhenti berbagi |

Pemblokiran tidak menyelesaikan seluruh penyebab kecanduan. Layanan pemulihan dapat melibatkan konseling individu dan keluarga; produk perlu mendukung akses ke bantuan profesional tanpa mengklaim sebagai terapi. [S9]

## 3. Fakta yang dikonfirmasi dan asumsi kerja

| Jenis | Pernyataan |
| --- | --- |
| Kebutuhan produk | Membatasi akses judol dan mendukung pendampingan sukarela. |
| Platform awal | Android. |
| Prasyarat produk | Peserta dewasa memasang aplikasi dan menyepakati pendampingan secara sukarela. |
| Dikonfirmasi | Pengguna ingin PRD Markdown dengan fokus judol terlebih dahulu. |
| Asumsi | Peserta berusia 18 tahun atau lebih; dikonfirmasi saat onboarding sebelum pilot. |
| Asumsi | Versi awal mendukung satu peserta, satu HP Android, dan satu pendamping utama. |
| Asumsi | HP peserta tidak di-root dan bukan perangkat enterprise yang dikelola. |
| Baseline | Pendamping dapat membuka browser modern; notifikasi polling privat memakai APK Android native. |
| Belum diketahui | Merek HP, versi Android, browser utama, VPN lain, dan aplikasi penting peserta. |
| Dikonfirmasi | Pemilik memilih uji APK privat untuk otomasi; kelayakan rilis publik dan tanggalnya masih bersyarat. |

Informasi perangkat yang belum diketahui menjadi tugas validasi, bukan alasan menunda penyusunan PRD atau mengasumsikan semua Android kompatibel.

## 4. Tujuan dan batas cakupan

### Tujuan MVP

- Membatasi koneksi ke domain judi yang dikenali pada konfigurasi yang telah diuji.
- Membantu peserta meminta dukungan sebelum atau setelah kejadian berjudi.
- Memberi pendamping konteks yang disepakati, dengan tindakan lanjutan yang jelas.
- Menjaga fungsi HP sehari-hari dan privasi peserta.
- Menghasilkan bukti kelayakan teknis serta kegunaan melalui pilot kecil.

### Di luar MVP

- Pinjol, paylater, daftar utang, penagihan, dan restrukturisasi utang.
- Integrasi rekening, pembatasan transfer, pembatalan deposit, atau persetujuan transaksi bank.
- Pemasangan dari jarak jauh tanpa interaksi pemilik HP.
- Membaca chat, SMS, OTP, notifikasi bank, isi layar, kamera, mikrofon, atau lokasi.
- Riwayat browsing lengkap, perekaman layar, dan pemantauan tersembunyi.
- Root, jailbreak, factory reset wajib, atau enrollment Device Owner/MDM.
- Perlindungan HP kedua, perangkat pinjaman, judi offline, atau semua akun peserta.
- Aplikasi peserta untuk iOS dan pemantauan anak.
- AI pendeteksi kecanduan, diagnosis, terapi otomatis, atau skor kepatuhan.
- Pemblokiran seluruh iklan judol dan seluruh isi aplikasi media sosial.
- Membuka akses judi melalui tombol persetujuan pendamping.

Tidak ada klaim “100% anti-bypass”, “pasti berhenti judi”, atau “hari bebas judi terverifikasi”.

## 5. Pengguna dan pekerjaan utama

| Peran | Pekerjaan utama | Hak |
| --- | --- | --- |
| Peserta | Mengurangi akses judol, meminta dukungan, mengevaluasi kebiasaan | Mengaktifkan proteksi, memilih data yang dibagikan, menyetujui pairing, mencabut berbagi |
| Pendamping | Memberi dukungan yang disepakati tanpa memegang seluruh HP | Melihat data yang telah dibagikan, merespons bantuan, meninjau koreksi blok |
| Pengelola daftar blok | Menjaga relevansi dan kualitas aturan | Memverifikasi usulan domain dan menerbitkan daftar; tidak melihat catatan pribadi secara default |
| Pengelola teknis | Menjaga layanan dan menangani gangguan | Mengakses metadata operasional yang diperlukan, dengan audit akses |

Contoh user story:

- Sebagai peserta, saya ingin akses ke domain judi yang dikenali dibatasi walaupun dashboard tidak dapat dihubungi.
- Sebagai peserta, saya ingin meminta ditemani ketika dorongan berjudi naik.
- Sebagai pendamping, saya ingin tahu permintaan apa yang perlu saya tanggapi.
- Sebagai peserta, saya ingin memperbaiki blok situs normal tanpa membuka semua situs judi.
- Sebagai peserta, saya ingin menghentikan berbagi data tanpa kehilangan pilihan menggunakan pemblokir lokal.

## 6. Tahapan kemampuan produk

| Tahap | Cakupan | Syarat masuk |
| --- | --- | --- |
| Validasi awal | Prototipe filtering lokal, izin Android, konflik VPN, dan evaluasi distribusi | Perangkat nyata tersedia; daftar uji dan data flow disepakati |
| MVP dasar | Blok domain lokal, rencana dukungan, pairing, check-in, ringkasan yang dikirim peserta, koreksi blok | Validasi filtering dan model berbagi telah selesai |
| Peningkatan bersyarat | Blok jaringan aplikasi pilihan dan interupsi saat aplikasi dibuka | Mekanisme terbukti di perangkat target dan penggunaan API diterima |
| Uji privat terpisah | Temuan otomatis minimal, peninjauan nama paket, polling pendamping, koreksi typed | Pilihan pemilik; consent terpisah; validasi full build serta dua HP sebelum pilot nyata |

**Ketentuan:** jika fitur bersyarat belum lolos, dokumentasi rilis dan UI tidak boleh menampilkannya sebagai kemampuan aktif. Jalur sideload atau label parental control tidak dipakai untuk menghindari evaluasi penggunaan dewasa.

## 7. Pengalaman utama

### 7.1 Mulai menggunakan

1. Peserta membaca fungsi, batas cakupan, dan data yang diproses.
2. Peserta memilih tujuan pribadi serta tindakan pengalihan, misalnya berjalan sebentar atau menghubungi pendamping.
3. Aplikasi meminta izin sistem hanya untuk fungsi yang dipilih.
4. Aplikasi menjelaskan konflik jika VPN lain aktif.
5. Peserta menjalankan tes blok menggunakan domain uji aman milik produk.
6. Peserta membuat undangan pendamping dan melihat identitas calon pendamping sebelum menyetujui.
7. Peserta memilih kategori berbagi; default tidak mengirim aktivitas jaringan secara otomatis.
8. Kedua pihak melihat ringkasan kesepakatan, batas waktu respons, dan cara mencabut akses.

Mode lokal dapat digunakan tanpa membuat akun. Akun diperlukan ketika peserta memakai fitur pendamping.

### 7.2 Ketika akses terblokir

- Filtering menolak koneksi pada target yang cocok dengan aturan.
- Aplikasi tidak memuat konten judol untuk menjelaskan blok.
- Jika memungkinkan, aplikasi memberi notifikasi lokal berisi akses ke halaman dukungan.
- Jika browser hanya menampilkan kegagalan koneksi, aplikasi tidak menjanjikan dapat mengganti semua halaman HTTPS dengan halaman interupsi.
- Peserta dapat membuka aplikasi untuk meminta dukungan atau melaporkan blok yang keliru.
- Kejadian jaringan dicatat sebagai permintaan yang diblokir, bukan kesimpulan bahwa peserta sengaja berjudi.

### 7.3 Ketika ingin berjudi

1. Peserta menekan “Saya butuh ditemani”.
2. Peserta memilih permintaan singkat, misalnya “Bisa telepon saya?”.
3. Aplikasi menampilkan pratinjau penerima dan isi.
4. Setelah peserta mengirim, UI menampilkan status pengiriman.
5. Sambil menunggu, peserta dapat membuka rencana pengalihan yang sudah dipilih.
6. Jika pendamping belum merespons, tersedia tombol membuka dialer atau aplikasi pesan secara manual.

Produk tidak menjanjikan pendamping tersedia 24 jam atau berfungsi sebagai layanan darurat.

### 7.4 Setelah kejadian berjudi

Peserta dapat mencatat kejadian secara sukarela, memilih apakah ingin membagikannya, dan menyusun langkah berikutnya. UI tidak menghapus seluruh progres, memberi hukuman, atau menyimpulkan kegagalan pribadi.

## 8. Kebutuhan fungsional

P0 wajib sebelum pilot MVP. P1 bersyarat atau setelah fondasi stabil. Setiap batasan harus terlihat ketika relevan.

| ID | Prioritas | Kebutuhan | Kriteria penerimaan |
| --- | --- | --- | --- |
| FR-01 | P0 | Persetujuan terpisah untuk proteksi dan berbagi | Peserta dapat menolak berbagi dan tetap memakai proteksi lokal. Tidak ada kotak persetujuan yang tercentang otomatis. |
| FR-02 | P0 | Filtering domain lokal | Semua fixture domain yang diblokir ditolak di konfigurasi yang dinyatakan didukung; fixture normal tetap dapat diakses. |
| FR-03 | P0 | Proteksi independen dari backend | Ketika API produk mati, daftar lokal terakhir tetap dipakai selama layanan proteksi dan jalur DNS/jaringan yang diperlukan bekerja. |
| FR-04 | P0 | Pembaruan daftar terverifikasi | Paket aturan bertanda tangan, berversi, dan diterapkan secara atomik; paket rusak tidak menggantikan versi yang valid. |
| FR-05 | P0 | Tambah blok lokal | Peserta dapat menambah domain; normalisasi domain dan subdomain diuji; path/query tidak disimpan. |
| FR-06 | P0 | Status proteksi lokal | UI membedakan aktif pada cakupan teruji, izin perlu diperiksa, VPN tergantikan, dan kondisi belum dapat diverifikasi. |
| FR-07 | P0 | Pairing | Token undangan acak minimal 128 bit, sekali pakai, kedaluwarsa 10 menit; peserta mengonfirmasi identitas pendamping. |
| FR-08 | P0 | Ringkasan berbagi sukarela | Peserta melihat pratinjau dan menekan Kirim untuk setiap snapshot; server tidak mengunggah histori aktivitas diam-diam. |
| FR-09 | P0 | Dashboard pendamping | Menampilkan snapshot terakhir, waktu dibuat/dikirim, dan label “bukan status langsung”; tidak menampilkan data peserta lain. |
| FR-10 | P0 | Permintaan dukungan | Bedakan menunggu koneksi, diterima server, dan dibaca dalam aplikasi. Push terkirim tidak dianggap sudah dibaca manusia. |
| FR-11 | P0 | Check-in singkat | Peserta dapat mencatat dorongan 0–10 dan kejadian berjudi, melewati pertanyaan, menyimpan lokal, atau memilih membagikan. |
| FR-12 | P0 | Koreksi salah blok | Permintaan ditujukan ke satu domain yang dilaporkan bukan judi; tidak ada tombol membuka seluruh daftar judi. |
| FR-13 | P0 | Persetujuan koreksi | Persetujuan terikat peserta, target, durasi, versi aturan, dan waktu kedaluwarsa; tetap perlu konfirmasi lokal peserta. |
| FR-14 | P0 | Cabut akses pendamping | Pengiriman baru berhenti segera di perangkat peserta; setelah server menerima pencabutan, akses pendamping ditolak. Tidak perlu izin pendamping. |
| FR-15 | P0 | Hapus data/akun | Peserta dapat meminta penghapusan; aplikasi menjelaskan data yang pernah diunduh penerima tidak dapat ditarik kembali. |
| FR-16 | P0 | Laporan domain terlewat | Peserta dapat mengirim domain secara sengaja setelah pratinjau; domain masuk antrean verifikasi sebelum daftar global berubah. |
| FR-17 | P0 | Rencana dukungan | Peserta menyimpan tindakan pengalihan dan kontak pilihan secara manual; tidak perlu membaca seluruh buku kontak. |
| FR-18 | P1 bersyarat | Blok jaringan aplikasi | Uji membuktikan koneksi aplikasi pilihan dibatasi; UI menyebut pembatasan jaringan, bukan mencegah aplikasi terbuka. |
| FR-19 | P1 bersyarat | Interupsi aplikasi | Kandidat privat hanya menandai dugaan dari event paket tanpa HOME; tanpa membaca teks layar. Bukan kemampuan release dasar atau suspend aplikasi. Lihat P-FR-03. |
| FR-20 | Uji privat | Temuan otomatis minimal | Hanya privateDebug dan private server yang diopt-in; consent/grant terpisah; status bukan seluruh aktivitas atau bukti niat. Lihat P-FR-01–09. |

Usulan parameter awal adalah konfigurasi pilot, bukan terapi yang telah dibuktikan.

## 9. Koreksi blok, masa tunggu, dan penghentian proteksi

Tiga alur harus dipisahkan:

| Alur | Perilaku |
| --- | --- |
| Situs normal salah terblokir | Ajukan koreksi target tertentu, tinjau, tunggu bila disepakati, lalu terapkan pengecualian terbatas |
| Dorongan ingin mengakses judi | Arahkan ke permintaan dukungan dan rencana pengalihan; tidak membuat pengecualian judi |
| Ingin berhenti memakai aplikasi/berbagi | Sediakan kendali yang jelas; jangan memblokir pencabutan persetujuan atau mengganggu kendali OS |

Usulan pilot: koreksi yang disetujui memiliki masa tunggu 10 menit dan berlaku maksimal 30 menit sebelum evaluasi ulang. Tidak ada persetujuan otomatis ketika pendamping tidak merespons. Koreksi permanen masuk proses kurasi daftar.

Koreksi mendesak untuk layanan penting menggunakan alur pemulihan yang jelas dan dapat dibatalkan. Jika pemulihan terarah gagal, peserta tetap dapat menghentikan proteksi lokal atau mengubah pengaturan OS. Produk menjelaskan konsekuensinya tanpa menahan perangkat.

```mermaid
stateDiagram-v2
    direction TB
    [*] --> Diajukan
    Diajukan --> Ditolak: target merupakan judi atau alasan tidak sesuai
    Diajukan --> Disetujui: koreksi salah blok
    Diajukan --> Dibatalkan: peserta membatalkan
    Disetujui --> Menunggu: masa tunggu
    Menunggu --> Siap: waktu terpenuhi
    Siap --> Diterapkan: peserta konfirmasi lokal
    Siap --> Kedaluwarsa: tidak dikonfirmasi
    Menunggu --> Dibatalkan: izin dicabut
    Diterapkan --> Berakhir: batas durasi
    Berakhir --> [*]
    Ditolak --> [*]
    Dibatalkan --> [*]
    Kedaluwarsa --> [*]
```

Token koreksi sekali pakai, terikat target dan versi consent. Perubahan waktu HP tidak boleh mempersingkat masa tunggu; jika waktu tepercaya tidak tersedia, keputusan ditunda dengan status yang jelas.

## 10. Model status yang jujur

Status teknis lokal dan informasi yang dilihat pendamping adalah dua hal berbeda.

| Kondisi | Tampilan yang diizinkan | Kesimpulan yang dilarang |
| --- | --- | --- |
| Tes lokal berhasil | “Proteksi aktif pada cakupan yang diuji” | Semua judol pasti terblokir |
| Snapshot diterima | “Terakhir dilaporkan aktif, pukul …” | Proteksi pasti aktif saat ini |
| Lama tidak berbagi | “Belum ada pembaruan dari peserta” | Peserta mematikan proteksi |
| Telemetri otomatis kelak terlambat | “Status belum terverifikasi sejak …” | Peserta sengaja menghindari sistem |
| Peserta melaporkan proteksi berhenti | “Peserta melaporkan proteksi berhenti” | Peserta sedang berjudi |
| Berbagi dicabut | “Akses berbagi berakhir” | Pelanggaran atau kegagalan pemulihan |
| Ada permintaan jaringan diblokir | “Ada koneksi yang cocok dengan daftar blok” | Satu percobaan judi atau satu taruhan |
| Check-in menyebut tidak berjudi | “Menurut laporan peserta” | Bebas judi terverifikasi |

Jika telemetri otomatis ditambahkan, pembaruan jaringan dapat tertunda oleh Doze dan App Standby. Hilangnya heartbeat harus dianggap tidak pasti. [S7]

## 11. Data, privasi, dan pencabutan persetujuan

### Data minimum

| Data | Lokal | Server dan pendamping |
| --- | --- | --- |
| Daftar blok dan versinya | Ya | Server mendistribusikan aturan umum; bukan histori peserta |
| Permintaan domain yang diblokir | Agregat lokal; tanpa path/query | Tidak dikirim otomatis pada MVP |
| Snapshot ringkas | Dibuat dan dipratinjau peserta | Hanya setelah peserta mengirim |
| Check-in | Lokal sebagai default | Hanya entri/ringkasan yang dipilih |
| Permintaan dukungan | Ya | Penerima yang dipilih dan dikonfirmasi |
| Koreksi salah blok | Target yang dinormalisasi | Pendamping melihat target karena perlu meninjau |
| Izin dan consent | Ya | Versi consent, scope, penerima, dan waktu perubahan |
| Crash/diagnostik | Sanitasi | Tidak berisi domain pribadi, isi layar, atau pesan |

Tidak mengumpulkan URL lengkap, judul halaman, isi TLS, SMS, chat, OTP, lokasi, daftar seluruh aplikasi, atau transaksi. Tidak memakai iklan, penjualan data, session replay, atau SDK yang mengambil isi layar.

### Usulan retensi

- Diagnostik lokal dan agregat blok: 7 hari.
- Check-in lokal: 30 hari, dapat dihapus lebih cepat oleh peserta.
- Snapshot, permintaan dukungan, dan koreksi di server: 14 hari.
- Audit keamanan dan bukti persetujuan minimal: 90 hari, tanpa isi check-in atau histori jaringan.
- Penghapusan akun: data aktif ditangani maksimal 7 hari; backup bergulir maksimal 30 hari.
- Kebutuhan retensi final dinilai sebelum produksi dan dijelaskan dalam pemberitahuan privasi.

### Saat consent dicabut

- Hentikan pembuatan pengiriman baru dan hapus payload antrean yang scope-nya dicabut.
- Di perangkat lokal, batalkan token koreksi serta persetujuan pendamping yang masih menunggu penerapan; tindakan ini tidak menunggu koneksi server.
- Jika offline, perubahan berlaku lokal segera; server belum mengetahui perubahan sampai tersambung.
- Saat tersambung kembali, kirim pencabutan sebelum payload lain; jangan mengirim data yang dibuat ketika izin sudah dicabut.
- Setelah diterima server, cabut grant, sesi akses terkait, dan token koreksi yang belum dipakai.
- Peserta tetap dapat menggunakan proteksi lokal.
- Snapshot tidak disimpan sebagai cache offline persisten pada perangkat pendamping. Informasi yang sudah dilihat/disalin penerima tidak dapat ditarik kembali.

Batas offline ini dijelaskan; jangan menjanjikan pencabutan server seketika ketika HP tidak memiliki koneksi.

## 12. Arsitektur produk yang diusulkan

| Komponen | Tanggung jawab | Batas |
| --- | --- | --- |
| Aplikasi Android native | Onboarding, filtering lokal, status, check-in, consent, antrean pengiriman | Tidak mengendalikan rekening atau membaca isi aplikasi lain |
| Mesin aturan lokal | Pencocokan domain, versi daftar, pengecualian terbatas | Tidak menyimpulkan transaksi, niat, atau diagnosis |
| Backend API | Pairing, hak akses, data yang dibagikan, koreksi, kurasi | Tidak menerima seluruh trafik browsing |
| Dashboard web pendamping | Membaca snapshot dan merespons permintaan | Tidak melakukan remote screen control |
| Distribusi daftar blok | Paket aturan bertanda tangan dan pembaruan versi | Tidak membutuhkan pengunggahan histori peserta |
| Notifikasi | Pemberitahuan generik ada permintaan baru | Payload lock screen tidak memuat masalah pribadi |

Stack awal yang disarankan: Kotlin untuk Android, TypeScript/React untuk dashboard, API TypeScript, PostgreSQL, dan penyedia push yang sesuai perangkat. Pemilihan library VPN/filtering harus memeriksa lisensi, pemeliharaan, dan keamanan. Tidak membangun stack pemrosesan paket dari nol bila komponen terpelihara dapat memenuhi kebutuhan.

Penyimpanan lokal menggunakan proteksi OS dan kunci yang dikelola Android Keystore untuk payload sensitif yang memerlukan enkripsi. Koneksi API memakai TLS dan server mengenkripsi data tersimpan. Enkripsi end-to-end tidak diklaim sebagai fitur MVP sebelum desain kunci dan pemulihannya selesai.

### Kandidat mekanisme pemblokiran

Local VPN berbasis VpnService adalah kandidat, bukan bukti bahwa semua jalur akses teratasi. Android hanya menyediakan satu VPN aktif per user/profile; mengaktifkan VPN lain dapat menggantikan layanan yang sedang aktif. [S3]

Filtering domain memakai informasi yang tersedia pada jalur jaringan yang didukung. Tidak ada pemasangan CA untuk membuka isi HTTPS. Mesin tidak boleh mengklaim dapat membaca pesan, taruhan, atau saldo dari paket terenkripsi.

P0 mengutamakan domain filtering. Pemblokiran jaringan per aplikasi dan pencegahan peluncuran aplikasi dipisahkan secara eksplisit. UsageStats menyediakan informasi penggunaan, bukan API untuk memaksa blok aplikasi. [S6]

Tidak ada asumsi akses ke daftar seluruh aplikasi: Android membatasi package visibility dan memerlukan penilaian tambahan untuk akses luas. [S5]

## 13. Pengelolaan daftar blok

- Gunakan sumber berlisensi jelas, data resmi yang dapat dipakai, atau hasil kurasi sendiri.
- Jangan mengambil database BetBlocker, Gamban, atau vendor lain tanpa hak penggunaan.
- Setiap aturan menyimpan target, alasan kategori, sumber, waktu tinjau, status, dan versi.
- Normalisasi domain mencakup huruf besar/kecil, IDN/punycode, trailing dot, dan pencocokan subdomain yang tidak memblokir domain tetangga.
- Jangan memasukkan seluruh domain bank, marketplace, media sosial, CDN, atau hosting bersama hanya karena ada satu konten judi.
- Laporan peserta tidak langsung mengubah aturan global.
- Pembaruan diperiksa setidaknya setiap hari operasional; usulan domain diprioritaskan dalam 24 jam kerja setelah diterima. Ini target operasional, bukan jaminan setiap domain baru tertangkap.
- Paket bertanda tangan yang gagal diverifikasi ditolak; versi valid terakhir dipertahankan.
- Daftar lama tidak diam-diam berhenti berlaku. Tampilkan umur aturan dan minta pembaruan.
- Kurasi memiliki alur pemulihan cepat untuk false positive layanan penting.

Jumlah domain dalam daftar bukan ukuran keberhasilan pemulihan.

## 14. Kebutuhan nonfungsional

Diagnostik host untuk biaya komputasi primitive tersedia di [DNS_PERFORMANCE.md](DNS_PERFORMANCE.md). Ini alat pengembang, bukan fitur pemantauan peserta atau bukti batas latency Android. Gate performa perangkat/jaringan tetap memerlukan pengukuran HP.

Semua angka di bawah merupakan target awal untuk diuji.

| ID | Area | Target dan cara menilai |
| --- | --- | --- |
| NFR-01 | Kemandirian | Server produk tidak tersedia selama 24 jam tidak menghentikan filtering lokal yang sudah aktif. |
| NFR-02 | Respons lokal | Tambahan waktu keputusan aturan p95 ≤50 ms pada perangkat uji yang ditetapkan; ukur terpisah dari latensi internet. |
| NFR-03 | Baterai | Target tambahan konsumsi ≤5 poin persentase per 24 jam pada skenario yang dikontrol; ukur baseline berpasangan. |
| NFR-04 | Keandalan jaringan | Setelah restart, status belum terverifikasi sampai tes lokal lulus. Klaim trafik tidak dapat keluar saat VPN belum aktif hanya untuk konfigurasi always-on dan block-without-VPN yang telah lulus pengujian; konfigurasi biasa tidak mendapat jaminan tersebut. |
| NFR-05 | Pengiriman | Saat koneksi stabil, permintaan bantuan diterima server p95 ≤10 detik; pengiriman push dan respons manusia bukan jaminan. |
| NFR-06 | Aksesibilitas | Teks dapat diperbesar, kontrol berlabel, kontras memadai, dan status tidak hanya dibedakan dengan warna. |
| NFR-07 | Bahasa | Bahasa Indonesia yang sederhana; tanpa label memalukan atau hukuman otomatis. |
| NFR-08 | Keamanan | Tidak ada akses lintas pasangan, replay koreksi, atau pembacaan snapshot tanpa grant yang masih aktif. |
| NFR-09 | Ketersediaan fungsi penting | Tidak menghalangi telepon, autentikasi, akses bantuan, atau aplikasi penting yang masuk daftar uji. |
| NFR-10 | Observabilitas | Gangguan, versi aturan, dan antrean dapat diperiksa tanpa merekam isi browsing pribadi. |

Target awal perangkat: Android 10 atau lebih baru sebagai hipotesis dukungan. Versi final ditentukan hasil pengujian dan ketentuan target SDK saat rilis. Jangan mengklaim mendukung seluruh merek hanya dari emulator.

## 15. Kondisi offline dan kegagalan

| Keadaan | Perilaku wajib |
| --- | --- |
| API produk mati | Filtering memakai daftar lokal terakhir; dashboard dan pengiriman memberi status tertunda. |
| HP tidak tersambung | Check-in lokal tetap tersedia; permintaan dukungan belum dianggap terkirim. |
| Permintaan bantuan tertunda >15 menit | Jangan kirim otomatis pesan lama yang seolah mendesak saat ini; minta konfirmasi ulang ketika peserta kembali. |
| VPN lain diaktifkan | Tampilkan proteksi perlu diperiksa ketika dapat dideteksi; jangan terus memberi status hijau. |
| Izin dicabut | Jelaskan fungsi yang tidak lagi aktif dan cara memulihkannya; tidak mengunci OS. |
| Daftar baru rusak | Tolak paket dan gunakan versi valid terakhir. |
| Domain normal terblokir | Arahkan ke koreksi terarah serta opsi pemulihan layanan penting. |
| Aplikasi dihentikan atau dihapus | Tidak mengklaim masih melindungi; tidak menjanjikan selalu dapat mengirim pemberitahuan terakhir. |
| Pendamping tidak merespons | Proteksi tidak otomatis terbuka; peserta tetap punya rencana pengalihan dan kendali atas perangkat. |

Always-on VPN dan pemblokiran koneksi di luar VPN dapat dievaluasi bersama pemilik perangkat. Efeknya pada seluruh koneksi harus dijelaskan sebelum diaktifkan; jangan menyalakan pengaturan tersebut diam-diam. Pada konfigurasi VPN biasa, jeda startup atau pergantian layanan dapat menyisakan akses yang belum terfilter. Setelah reboot, status lokal tetap belum terverifikasi sampai pemeriksaan proteksi lulus; produk tidak menjanjikan pengamatan terhadap trafik yang terjadi ketika layanannya belum aktif.

## 16. Keamanan dan pencegahan penyalahgunaan

- Peserta memegang otoritas pairing; nomor telepon atau email saja tidak cukup untuk mengakses datanya.
- Pemeriksaan hak akses dilakukan di server pada setiap pembacaan dan tindakan.
- Undangan dan tautan sensitif kedaluwarsa, sekali pakai, serta dilindungi rate limit.
- Persetujuan koreksi tidak dapat dipakai oleh peserta, perangkat, atau target lain.
- Setiap perangkat memiliki identitas yang dapat dicabut; rahasia tidak dicatat ke log.
- Pendamping tidak dapat mengaktifkan fitur pengumpulan tambahan secara sepihak.
- Tidak ada remote shell, remote screen, keylogger, atau kendali aplikasi lain.
- Layar notifikasi pendamping memakai kalimat generik seperti “Ada permintaan baru”.
- Akses pengelola ke data pribadi hanya untuk kebutuhan dukungan yang disetujui dan tercatat.
- Pengujian keamanan sebelum pilot mencakup akses lintas pengguna, token replay, penyalahgunaan pairing, pencabutan grant, dan kontaminasi data pada log.

## 17. Layar minimum dan bahasa produk

| Layar | Isi inti |
| --- | --- |
| Penjelasan awal | Manfaat, batas, izin, dan pilihan lokal saja |
| Aktivasi proteksi | Izin VPN, konflik, tes aman, cakupan yang didukung |
| Beranda peserta | Status lokal, umur daftar, tombol dukungan, check-in |
| Rencana dukungan | Kegiatan pengalihan dan kontak yang dipilih |
| Pairing dan berbagi | Identitas pendamping, scope, pratinjau snapshot, cabut akses |
| Koreksi blok | Target, alasan, status tinjauan, durasi pengecualian |
| Dashboard pendamping | Informasi yang dibagikan dan permintaan yang perlu direspons |
| Privasi dan data | Riwayat persetujuan, retensi, ekspor, hapus akun |

Contoh bahasa:

- “Akses ini dibatasi untuk mendukung tujuan yang Anda pilih.”
- “Ingin ditemani sekarang?”
- “Ringkasan ini dikirim peserta pada pukul …; bukan status langsung.”
- “Belum ada pembaruan. Kondisi HP saat ini belum diketahui.”
- “Anda dapat berhenti berbagi dan tetap menggunakan proteksi lokal.”

Hindari “ketahuan”, “pelanggar”, “pasti kambuh”, “100% aman”, dan kesimpulan “sedang berjudi” dari satu kejadian jaringan.

## 18. Rencana validasi dan kriteria penerimaan akhir

### Matriks perangkat

Mulai dengan perangkat pilot yang disepakati, ditambah perangkat pembanding Samsung dan satu keluarga OEM dengan pengelolaan baterai berbeda, misalnya Xiaomi/OPPO. Catat versi Android, versi browser, patch OS, dan konfigurasi jaringan.

### Daftar uji teknis

| ID | Skenario | Hasil yang diharapkan |
| --- | --- | --- |
| AT-01 | Fixture 100 domain diblokir dan 100 domain normal | Seluruh hasil sesuai aturan pada konfigurasi terdukung; pengujian tidak memasang taruhan atau memerlukan konten judi langsung. |
| AT-02 | Variasi subdomain, IDN, kapital, trailing dot | Target benar diblokir; domain tetangga tidak ikut terblokir. |
| AT-03 | Chrome, Firefox, dan browser OEM yang dipakai peserta | Hasil dicatat per browser; hanya yang lulus masuk klaim dukungan. |
| AT-04 | In-app browser, Private DNS, Secure DNS/DoH, QUIC, IPv4/IPv6 | Cakupan atau celah didokumentasikan; jalur yang tidak teratasi tidak diberi klaim terlindungi. |
| AT-05 | Backend mati, restart, battery saver, Doze, Wi-Fi–seluler | Proteksi dan status mengikuti kemampuan nyata; tidak ada klaim aktif palsu. |
| AT-06 | VPN kedua dan pencabutan izin | Kondisi konflik/berhenti ditampilkan ketika diketahui; tidak mengunci perangkat. |
| AT-07 | Koreksi disetujui, ditolak, kedaluwarsa, diulang | Hanya target dan durasi yang sah diterapkan; replay dan pembukaan global gagal. |
| AT-08 | Consent dicabut dengan antrean belum terkirim | Tidak ada payload baru yang dikirim dalam scope yang dicabut; urutan sinkronisasi benar. |
| AT-09 | Akun pendamping mencoba membuka data pasangan lain | Server menolak seluruh akses. |
| AT-10 | Konten snapshot dan log diperiksa | Tidak ada URL penuh, chat, OTP, teks layar, atau data finansial. |
| AT-11 | Telepon, autentikator, komunikasi, dan aplikasi penting | Tetap dapat digunakan; masalah kritis memblokir dimulainya pilot. |
| AT-12 | Permintaan bantuan offline, push gagal, dan tidak dibaca | Status pengiriman akurat; tidak ada klaim bahwa manusia sudah menerima bantuan. |
| AT-13 | Paket aturan rusak, tidak bertanda tangan, atau versi rollback tanpa otorisasi | Paket ditolak; versi valid terakhir tetap dipakai. |
| AT-14 | Pairing kedaluwarsa, token dipakai ulang, atau identitas pendamping belum dikonfirmasi | Pairing ditolak; tidak ada hak akses baru yang dibuat. |
| AT-15 | Consent dicabut offline ketika koreksi telah disetujui tetapi belum diterapkan | Token dan persetujuan lokal dibatalkan segera; tidak dapat diterapkan melalui replay atau sebelum sinkronisasi. |

Coverage pada daftar uji bukan ukuran persentase seluruh judol Indonesia. Fixture sintetis menguji mesin; sampel domain terkurasi menguji kesesuaian daftar tanpa mengunjungi konten berjudi.

## 19. Pilot dan ukuran keberhasilan

Pilot usulan: satu pasangan keluarga selama 14 hari setelah seluruh P0 dan gate teknis terpenuhi. Peserta boleh berhenti kapan saja. Pilot bukan penelitian klinis atau bukti sebab-akibat.

Sebelum mulai, catat baseline 7 hari sebelumnya berdasarkan ingatan peserta, tanpa menunda pemasangan proteksi hanya demi mengumpulkan baseline. Tandai keterbatasan ingatan dan self-report.

| Kelompok | Metrik | Interpretasi |
| --- | --- | --- |
| Hasil perilaku | Hari/kejadian berjudi yang dilaporkan peserta per minggu | Bandingkan dengan baseline; laporan sukarela, bukan verifikasi perangkat |
| Dukungan | Jumlah permintaan dukungan dan respons pendamping | Mengukur penggunaan bantuan; bukan bukti terapi berhasil |
| Keandalan | Hasil blok pada matriks uji dan interval proteksi yang dapat diverifikasi lokal | Periode tanpa observasi diberi label tidak diketahui |
| Dampak penggunaan | False positive, gangguan aplikasi penting, baterai, crash | Menilai apakah produk layak dipakai sehari-hari |
| Pengalaman | Peserta merasa terbantu; pendamping memahami batas informasi | Wawancara singkat hari ke-3, 7, dan 14 |
| Privasi | Pengiriman setelah revokasi dan akses lintas pengguna | Target nol; satu kejadian menjadi alasan menghentikan pilot |

Keputusan lanjut pilot mensyaratkan seluruh tes kritis lulus, tidak ada gangguan akses bantuan, dan peserta tetap bersedia. Penurunan judi yang dilaporkan adalah sinyal awal, bukan persentase efektivitas yang dapat dipublikasikan.

Jangan memakai jumlah blok yang tinggi sebagai keberhasilan utama: koneksi latar belakang juga dapat memicu blok. Jangan menghitung uang terselamatkan sebagai fakta tanpa data transaksi yang memang tidak dikumpulkan MVP.

## 20. Rencana pengerjaan dan gate rilis

| Tahap | Hasil konkret | Gate selesai |
| --- | --- | --- |
| 0. Validasi | Inventaris perangkat, matriks risiko akses, prototipe filtering, evaluasi data/distribusi | Cakupan awal terbukti dan model distribusi terdokumentasi |
| 1. Fondasi lokal | Onboarding, izin, daftar bertanda tangan, status, tes aman, dukungan lokal | Filtering dan fungsi penting lulus pengujian |
| 2. Pendampingan | Pairing, snapshot sukarela, dashboard, permintaan bantuan, koreksi | Hak akses, consent, offline, dan kedaluwarsa lulus |
| 3. Kesiapan pilot | Pemeriksaan keamanan, bahasa, retensi, pemulihan gangguan | Tidak ada blocker kritis; peserta memahami keterbatasan |
| 4. Pilot | Pemakaian 14 hari dan evaluasi | Temuan kegunaan/keandalan terdokumentasi |
| 5. Perluasan | Perangkat tambahan atau fitur bersyarat | Hanya menambah kemampuan yang sudah tervalidasi |

Jadwal target bersyarat dan gate terbaru tersedia pada [RELEASE_PLAN.md](RELEASE_PLAN.md). Urutan di atas menjelaskan dependency, bukan janji tanggal.

Gate distribusi mencakup evaluasi VpnService, Accessibility bila dipakai, kebijakan monitoring dewasa, data disclosure, serta kebijakan store yang berlaku. Deklarasi atau persetujuan pengguna tidak dengan sendirinya menjamin penerimaan fitur. [S1][S2][S4]

## 21. Risiko dan keputusan mitigasi

| Risiko | Dampak | Keputusan produk |
| --- | --- | --- |
| Domain judi berganti cepat | Akses terlewat | Kurasi, laporan terarah, pembaruan versi, dan klaim cakupan terbatas |
| Jalur terenkripsi/akses lain menghindari filter | Rasa aman keliru | Uji per jalur; dokumentasikan keterbatasan, bukan inspeksi semua isi TLS |
| Pengguna menonaktifkan proteksi | Proteksi hilang | Friksi dalam aplikasi dan dukungan; kendali OS tetap milik peserta |
| Pengguna memakai perangkat lain | Tidak teramati | Cakupan satu perangkat dinyatakan sejak onboarding |
| False positive | Aktivitas penting terganggu | Koreksi terarah, kurasi ulang, dan jalur pemulihan |
| Keluarga salah memahami kejadian teknis | Konflik atau tuduhan | Bahasa netral, timestamps, dan tidak ada skor pelanggaran |
| Monitoring dewasa tidak diterima store | Fitur gagal didistribusikan | Dasar lokal; fitur berbagi dievaluasi; otomasi tetap bersyarat |
| Pendamping tidak tersedia | Bantuan terlambat | Kesepakatan waktu respons dan rencana pengalihan yang tetap tersedia |
| Data sensitif tersebar | Hilangnya privasi/kepercayaan | Data minimum, kontrol akses, retensi pendek, tanpa histori browsing |
| Aplikasi dianggap pengganti pemulihan | Kebutuhan bantuan tidak tertangani | Posisi sebagai alat bantu serta akses informasi profesional |

## 22. Keputusan yang perlu dituntaskan sebelum implementasi penuh

| Keputusan | Default kerja saat ini | Bukti untuk mengunci keputusan |
| --- | --- | --- |
| HP dan versi Android | Belum diketahui | Inventaris HP peserta |
| Cakupan browser pertama | Browser yang benar-benar dipakai peserta | Hasil matriks uji |
| Mesin filtering | Kandidat local VPN | Prototipe jaringan dan evaluasi lisensi |
| App blocking | Bukan dependency rilis dasar | Pembuktian teknis dan penerimaan penggunaan API |
| Jalur distribusi | Uji APK privat dipilih; Play belum disetujui | Validasi pilot serta penilaian distribusi publik yang terpisah |
| Berbagi otomatis | Default mati; dapat dipilih hanya pada build/server privat | Consent terpisah, scope/grant, security tests dan bukti dua HP |
| Masa tunggu koreksi | Usulan 10 menit | Uji kegunaan dan kesepakatan peserta |
| Retensi | Usulan di bagian 11 | Desain operasional dan pemberitahuan privasi final |
| Nama/identitas produk | Gempur | Dipilih pemilik repository |
| Anggaran dan jadwal | Belum ditetapkan | Kapasitas tim dan hasil validasi |

## 23. Definition of Done MVP

- [ ] Fokus hanya pada judol; tidak ada modul pinjol, utang, atau rekening.
- [ ] Peserta dapat menggunakan proteksi lokal tanpa akun pendamping.
- [ ] Filtering berfungsi pada matriks perangkat dan jaringan yang dinyatakan didukung.
- [ ] Pembaruan daftar bertanda tangan, berversi, dan dapat dipulihkan.
- [ ] Snapshot dibagikan melalui tindakan peserta yang jelas.
- [ ] Pendamping melihat waktu data dibuat dan keterbatasan status.
- [ ] Koreksi salah blok tidak membuka seluruh proteksi.
- [ ] Permintaan bantuan menampilkan status pengiriman yang benar.
- [ ] Revokasi tidak membutuhkan persetujuan pendamping dan membersihkan antrean terkait.
- [ ] Tidak ada pembacaan chat, OTP, layar, transaksi, lokasi, atau histori browsing lengkap.
- [ ] Pengujian akses lintas pengguna, token replay, retensi, dan revokasi lulus.
- [ ] Fungsi penting HP dan akses bantuan tetap tersedia.
- [ ] Klaim produk sesuai hasil uji serta model distribusi yang diterima.
- [ ] Panduan pemakaian, pemulihan gangguan, dan ringkasan privasi siap.
- [ ] Pilot serta metrik hasil dibedakan dari klaim efektivitas klinis.

## 24. Referensi dan status bukti

Diakses/ditinjau pada 9 November 2026. Referensi adalah dasar batas teknis dan desain, bukan jaminan aplikasi baru akan diterima store atau berhasil mengubah perilaku. Ketentuan platform perlu diperiksa kembali sebelum rilis.

| ID | Sumber primer | Penggunaan dalam PRD |
| --- | --- | --- |
| S1 | [Google Play — Malware, bagian Stalkerware](https://support.google.com/googleplay/android-developer/answer/9888380?hl=en) | Batas monitoring orang dewasa dan kebutuhan menilai model berbagi |
| S2 | [Google Play — Permissions and APIs that Access Sensitive Information](https://support.google.com/googleplay/android-developer/answer/16558241?hl=en) | Batas anti-disable/anti-uninstall dan penggunaan API sensitif |
| S3 | [Android Developers — VPN](https://developer.android.com/develop/connectivity/vpn) | VpnService, izin, satu VPN aktif, dan lifecycle |
| S4 | [Google Play — Understanding VpnService policy](https://support.google.com/googleplay/android-developer/answer/12564964?hl=en) | Deklarasi dan disclosure penggunaan VPN |
| S5 | [Android Developers — Package visibility](https://developer.android.com/training/package-visibility) | Batas menginventaris aplikasi terpasang |
| S6 | [Android Developers — UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager) | Perbedaan statistik penggunaan dan enforcement |
| S7 | [Android Developers — Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby) | Keterlambatan aktivitas jaringan latar belakang |
| S8 | [Google Play — AccessibilityService API](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en) | Disclosure, deklarasi, serta batas pemakaian Accessibility |
| S9 | [Kemenkes — Upaya Pemulihan untuk Pecandu Judi Online](https://kemkes.go.id/id/upaya-pemulihan-untuk-pecandu-judi-online) | Posisi dukungan keluarga dan bantuan profesional |
| S10 | [NICE NG248 — Gambling-related harms](https://www.nice.org.uk/guidance/ng248) | Konteks dukungan serta penanganan dampak judi; bukan protokol terapi aplikasi |
| S11 | [Google Play — isMonitoringTool](https://support.google.com/googleplay/android-developer/answer/12955211?hl=en) | Nilai other memerlukan penilaian pengecualian; bukan izin umum monitoring dewasa |
| S12 | [Google Play — broad package visibility](https://support.google.com/googleplay/android-developer/answer/10158779?hl=en) | Mengutamakan query terbatas; kandidat memakai MAIN/LAUNCHER tanpa QUERY_ALL_PACKAGES pada seluruh varian |

### Temuan riset produk sebelumnya

[BetBlocker](https://www.betblocker.org/) memberi contoh self-exclusion lokal; [AppBlock](https://appblock.app/tired-of-breaking-your-own-phone-rules-try-an-accountability-partner/) memberi contoh persetujuan perubahan pembatasan; [Accountable2You](https://accountable2you.com/pricing/) memberi contoh model accountability. PRD ini tidak mengasumsikan API integrasi, lisensi database, kompatibilitas antaraplikasi, atau persetujuan distribusi berdasarkan keberadaan produk tersebut.

### Status validasi

PRD ini adalah baseline kebutuhan. Status implementasi dan bukti pengujian terbaru tersedia pada [RELEASE_READINESS.md](RELEASE_READINESS.md). Keberadaan kode/CI tidak membuktikan validasi klinis, validasi HP nyata, atau persetujuan store.


P-FR-20: Respons API hanya memakai body sukses dari status200–299 dan UTF-8 valid. Status<200/redirect gagal sebelum body; diagnostik error yang rusak tidak menjadi sukses atau proof pencabutan. Acceptance JVM transport; validasi Android/live HTTP tetap pending.

DATA-01: Catatan anotasi regional berikutnya harus dapat diaudit offline untuk duplikasi target/reviewer, konflik review dan keluarga lintas split. Output tool hanya audit metadata/assertion, bukan label independen yang telah diverifikasi atau keputusan produksi. [Panduan audit](DOMAIN_REVIEW_AUDIT.md).

P-FR-21: Hasil/error HTTP diperiksa ulang terhadap8key snapshotakun. Penanganan401privat harus recheckepoch/account/instance layanan sebelumstop. Acceptanceunitpolicy terpisah dari QA heldrequest nyata; recheck bukan transaksi atomik dan stalegenericerror masih dapat mengubahstate/backoff.

P-FR-22: Jalur401 privat harus melakukan conditional local mutation yang terserial terhadap penulis akun dan aktivasi consent produksi. Selama teardown/effects pemilik belum selesai, aktivasi baru ditolak dengan pesan coba lagi setelah berhenti; tidak diterima lalu dimatikan cleanup lama. Batasnya dalam proses, bukan crash-atomic lintas vault atau seluruh jalur stop.

P-FR-23: Completion polling untuk status error/backoff, reset retry luar dan retry inbox harus terikat generasi consent,8key akun, epoch vault dan layanan hidup saat commit lokal. Perubahan/tidak terbaca menolak callback tanpa fallback status tak terikat. Uji callback/latch host terpisah dari actual vault/HTTP/lifecycle QA; bukan jaminan seluruh efek sukses/manual stop race-free.

P-FR-24: ACK unggah dan status server_received harus terikat konteks consent/akun/epoch saat mutasi lokal. Grant berbeda atau error penyimpanan tidak menerbitkan sukses. Bukti callback JVM dipisahkan dari actual vault/transport/lifecycle QA.

P-FR-25: Penolakan/ketidakcocokan grant unggah hanya boleh mengakhiri grant pada konteks consent/akun/epoch yang cocok. Cleanup allowance berjalan di luar lock dengan fence pemilik selama upaya efek lokal; grant baru tidak diterima di tengah cleanup lama. Ini bukan proof server-off atau batas universal manual stop/lifecycle.

P-FR-26: Penghentian watch karena pasangan tidak valid, respons peran/device berbeda atau pairing tidak aktif harus terikat generasi consent/akun/epoch/watch/instance. Respons stale tidak memublikasikan penghentian atau cleanup; aktivasi menunggu upaya efek dari transisi yang diterima. Commit prefs gagal tidak dilaporkan sukses; bukan rollback/crash transaction.


P-FR-27: Entry polling dan recheck dispatch/watch menolak worker yang instanceAlive=false meski RUNNING global aktif kembali. Periksa ulang setelah inspeksi izin; respons izin stale tidak memicu permissionLost pada jalur ini. Bukan atomic check-to-effect atau jaminan semua callback/manual stop/lifecycle selesai.


P-FR-28: Jalur account_required hanya mengakhiri snapshot consent/akun/epoch/watch/instance yang cocok. Vaultwrite berhasil sebelum flag/status/cleanup; matchingwritefailure mematikan localtoken dan menginvalidasi completion lama walau prefs gagal, tanpa unbound fallback pada contextreadfailure. Bukan konfirmasi revokasi server atau transaksi lintas file.


P-FR-29: Pada account_required matchingwritefailure, localtokenoff/prefsattempt diikuti fence/geninvalidate dan upaya allowancecleanup di luar lock sebelum aktivasi baru diterima. Originalwriteexception tetap diteruskan, RuntimeException prefs/cleanup sebagai suppressed. Unknowncontextread/stale tidak memicu efek; attempts bukan bukti cleanup sukses.


P-FR-30: Publikasi local_only dan sharing_ready(emptybatch) harus terikat konteks consent/akun/epoch/instance menggunakan guard completion. sharing_ready juga memerlukan localtoken+pref. Pesan menggambarkan pilihan/pemeriksaan terakhir, bukan deteksi aktif, antrean live, atau proof penerimaan/server-off.


P-FR-31: clearAllowances privat harus mencoba cleanup domain dan aplikasi secara independen/berurutan: exception domain tidak melewatkan attempt aplikasi. true hanya bila kedua panggilan kembali normal; exception tetap status/boolean gagal, bukan atomic cleanup/all-success atau server-off proof.

P-FR-32: Pemeriksaan watch sebelum polling dan dispatch notifikasi pendamping harus memakai snapshot generasi consent, delapan field akun dan epoch selain watch/instance hidup. Snapshot yang sudah usang saat guard ditolak, termasuk accepted re-opt-in akun/epoch sama. Efek notification/dedup tetap di luar context lock; bukan atomic finalcheck-to-effect atau jaminan pembatalan request berjalan.

P-FR-33: Kedua pemeriksaan dispatch unggah sebelum POST dan sebelum parsing acceptedEventIds harus memakai snapshot generasi consent, delapan field akun, epoch, expected watch, localconsenttoken+local_enabledpref dan instance hidup melalui checked guard. Guard grant existing tetap dipertahankan. Snapshot usang tidak diresnapshot untuk mengesahkannya; checked read error diteruskan ke handler terikat, bukan sukses. Bukan atomic finalcheck-to-network atau pembatalan in-flight.

P-FR-34: Facade stop privat harus tetap mencoba fase local-off, penghentian sharing, stopService dan cancelAlerts dalam urutan semula ketika fase sebelumnya melempar RuntimeException. Setelah semua attempt, kegagalan pertama tetap diteruskan dengan kegagalan berikutnya sebagai suppressed tanpa self-suppression. Boolean false tidak boleh dipasarkan sebagai durable/server-off proof; ini bukan jaminan semua efek OS/storage berhasil, penanganan Error/process kill atau serialisasi semua manual stop/restart.

P-FR-35: Ketika NotificationManager tersedia, cancelAlerts harus mencoba LOCAL_NOTIFICATION, COMPANION_NOTIFICATION dan COMPANION_REQUEST_NOTIFICATION dalam urutan semula walau salah satunya melempar RuntimeException. Exception pertama diteruskan setelah upaya ID tersisa dengan failure berikutnya sebagai suppressed tanpa self-suppression. Null-manager tetap no-op; kegagalan lookup sebelum group bukan jaminan attempt ID. Ini bukan proof OS cancellation/server-off, penanganan Error/process kill atau serialisasi semua stop/restart.

P-FR-36: Facade stop privat hanya memilih stopped/requested pada jalur tanpa exception bila local-off memberi true, disable grant kembali normal, dan cleanup allowance memberi true. Hasil false harus tetap storage_error tanpa short-circuit upaya stopService/cancelAlerts. Public disableSharing void tetap kompatibel. Boolean/normal return bukan proof rollback, hardware durability, OS completion atau server-off; exception dan race lain tetap memiliki batas tersendiri.

P-FR-37: Setelah helper disableSharing privat dimasuki, RuntimeException pada operasi atau fallback local-off/status tidak boleh melewatkan attempt cleanup allowance berikutnya. Operasi lalu cleanup tetap berurutan; false tidak short-circuit dan hasil gabungan baru dipilih setelah keduanya kembali normal. RuntimeException pertama diteruskan setelah cleanup dengan exception berikut sebagai suppressed tanpa self-suppression. Ini bukan jaminan caller mencapai helper, semua storage/OS cleanup berhasil, Error/process kill tertangani, atau durable/server-off proof.

P-FR-38: Setelah jalur off setLocalEnabled(false) atau serviceStopped dimasuki, RuntimeException local-off tidak boleh melewatkan upaya disableSharing; serviceStopped tetap mencoba cancelAlerts setelah RuntimeException sharing. Urutan local-off→sharing→alert yang relevan tetap, Boolean local-off false mempertahankan error/status setelah jalur tanpa exception, dan primary/suppressed identity existing dipertahankan dengan group bertingkat. Bukan jaminan callback lifecycle mencapai entry, seluruh teardown/OS selesai, Error/hang/process kill tertangani atau proof server-off; hasil void sharing tetap tidak menjadi hasil penyimpanan kedua caller.

P-FR-39: Setelah try teardown onDestroy dimasuki, RuntimeException pada shutdown worker tidak boleh melewatkan upaya serviceStopped dan stopForeground untuk instance pemilik; RuntimeException serviceStopped tidak boleh melewatkan upaya stopForeground pemilik. Snapshot ownership/instanceAlive/RUNNING sebelum try dan finally teardownFinished/super tetap. RuntimeException pertama diteruskan setelah attempt tersisa dengan suppression/self-guard existing. Nonowner tetap tidak melakukan cleanup consent/foreground global. Ini bukan bukti callback terjadi, Error/hang/process kill tertangani, semua OS cleanup/durability/server-off selesai, atau seluruh race ownership/queuedSTART diselesaikan.

P-FR-40: Setelah permissionLost dimasuki, RuntimeException pada stop atau penulisan status tidak boleh melewatkan upaya stopSelf. Stop dan status tetap satu blok berurutan, sehingga stop yang melempar tetap tidak menerbitkan status permission-required. RuntimeException pertama diteruskan setelah stopSelf attempt dengan suppression/self-guard existing. Copy status menyebut permintaan penghentian dan pemeriksaan penyimpanan/sinkronisasi, tanpa mengklaim antrean, grant atau efek OS selesai. Ini bukan serialisasi ownership/queuedSTART/finalcheck, allstoragefailure detection atau penanganan Error/hang/processkill.

P-FR-41: Setelah cabang pertama onStartCommand untuk build nonprivat, intent null atau setiap action selain ACTION_START dimasuki, RuntimeException pada PrivateMonitoring.stop tidak boleh melewatkan upaya stopSelf. Ini mencakup ACTION_STOP sah dari tombol dan deleteIntent notifikasi, bukan hanya input malformed. Dua callback tetap berurutan; RuntimeException pertama diteruskan setelah attempt berikut dengan suppression/self-guard existing. START_NOT_STICKY hanya dikembalikan setelah agregator kembali normal, bukan saat RuntimeException diteruskan. Predicate/stopSelf() tanpa startId/flags/ownership tetap; bukan queuedSTART atau ownership-generation fix, proof seluruh cleanup OS/server-off maupun penanganan Error/hang/processkill.

P-FR-42: serviceStopped harus mempertahankan hasil Boolean disableSharingWithResult existing bersama hasil local-off; handled false pada vault/allowance tidak boleh disamarkan sebagai callback cleanup true. serviceStopped tetap mencoba cancelAlerts sesudah sharing false atau RuntimeException melalui nested helper existing. Conjunction hanya setelah attempt relevan, urutan local-off→sharing→cancel dan RuntimeException primary/suppression/self-guard tetap. Copy kegagalan mencakup hasil pilihan lokal/sharing/allowance yang belum terkonfirmasi, bukan klaim OS berhenti. setLocalEnabled(false)/caller public void lain tetap mengabaikan handled sharing false; urutan caller UI memerlukan perbaikan terkoordinasi tersendiri. API disableSharing publik tetap void; false dapat sesudah perubahan memory/persistence dan bukan rollback, semua storagefailure detection atau matchingserveroffproof. Ownership/queuedSTART/finalstatus/finalcheck races dan Error/hang/processkill tetap di luar jaminan.

P-FR-43: Setelah group penghentian lokal disableAutomaticSharing dimasuki, RuntimeException pada satu dari lima callback tidak boleh melewatkan callback lokal berikutnya. Urutan disableSharing→app allowance clear→domain allowance clear→setLocalEnabled(false) bila localToo→stop bila localToo tetap; dua callback terakhir no-op bila localToo=false. RuntimeException primary identity dan suppression/selfguard/nested grouping existing dipertahankan sesudah semua attempt relevan. Pair lookup sebelum helper dan tail pending-pair/render/sync sesudah helper bukan bagian guarantee: tail tetap dilewatkan bila exception diteruskan, termasuk abort history-clear caller. Public void/repository Boolean false tetap ignored; bukan error presentation baru, seluruh cleanup OS/storage/server-off proof, ownership/queuedSTART/finalstatus binding atau Error/hang/processkill handling.

P-FR-44: Dua tombol langsung penghentian privat (localToo=true/false) menangkap RuntimeException sinkron dari disableAutomaticSharing yang mencapai listener dan mencoba info existing dengan judul/copy tetap yang konservatif. Shared method lima attempt, history-clear caller exception/abort dan tail sequential tetap; tidak memaksa render/sync, menambah network/status/Boolean false propagation atau mengklaim semua data/state belum berubah. Pre-pair/group/tail RTE dapat mencapai catch; async failure, Error/hang/processkill tidak termasuk. Dialog bisa tidak ditampilkan karena Activity finishing/destroyed atau info sendiri dapat melempar; bukan allcrash/display/OS/server-off guarantee. Handled false tetap ignored dan ownership/queuedSTART/finalstatus/finaleffects tetap terbuka.

P-FR-45: Pada cabang restoringConsent setLocalEnabled(true), endUnresumedSharing harus menahan langkah local_enabled=true/token baru/activationCommitted jika clearAllowances existing mengembalikan false sesudah vault.disable. Sole production caller tetap men-null-kan token sebelum helper. Vault/proof/queue/allowance dapat sudah berubah sebelum false/throw; prefs lama true dapat tersisa tetapi token branch tetap null. Targeted catch memakai copy persetujuan belum diaktifkan dengan cause, tanpa janji data tidak dihapus; global unavailable dan flow lain tetap. Bukan rollback, allstoragefailure detection/durability/server-off proof, allworkerstop atau seluruh UI recovery: startup catch cleanup dapat throw/mask feedback. Tidak menambah helper/test/writer/lock/fence/network atau mengubah history/schema/model; caller public void/handledfalse dan ownership/queuedSTART/finaleffects lain tetap terbuka.

P-FR-46: Catch pengaktifan privat dari UI harus memakai dua recovery callback berurutan: setLocalEnabled(false), lalu upaya info dengan copy tetap konservatif. RuntimeException cleanup tidak boleh melewatkan feedback attempt. Original activation Exception tetap caught/handled sesuai baseline; primary agregator adalah RuntimeException recovery pertama, original activation failure tidak otomatis dilampirkan sebagai primary/cause; objek yang sama dapat dilempar lagi. Try mencakup enable/start/render/postDelayed dan dapat gagal setelah start berhasil; bukan rollback, proof tidak aktif/off atau data/state tidak berubah. Tidak menambah full-stop operation, helper definition/testmethod/cleanup operation callsite/lock/fence/network/status/retry/forcedrender; dua recovery operation existing dikelompokkan melalui satu invokasi runAll baru. Info dapat no-op saat Activity finishing/destroyed atau throw; async delayed render, Error/hang/fatalVM/processkill di luar guarantee. Shared shutdown/history-clear abort/reopt-in guard tetap; handledfalse, UI-sync/ownership/queuedSTART/finaleffects lain tetap terbuka.

P-FR-47: Pada endUnresumedSharing, operasi konstruksi/disable vault tetap mendahului clearAllowances; checked Exception maupun RuntimeException operasi tidak boleh melewatkan cleanup attempt. Helper produksi checked-operation mempertahankan objek exception operasi; cleanup RuntimeException kemudian suppressed bila bukan primary yang sama. Jika operasi normal, cleanup RuntimeException diteruskan identik; cleanup false kembali ke guard existing sebelum publikasi local_enabled=true/token/activationCommitted. False bersama kegagalan operasi tidak mengganti primary dengan guard baru. Token null-before-helper/fixed targeted cause/caller lock/order tetap. Error/hang/processkill dan callback yang tidak kembali di luar guarantee. Attempt/true bukan semua storagefailure/allowancesgone/durability/server-off proof; status/writer/ownership/queuedSTART/finaleffect races tetap terbuka.

P-FR-48: Cabang setLocalEnabled(false) harus menggabungkan Boolean saveLocalOff dan disableSharingWithResult existing melalui runWithCleanup, bukan menyamarkan normal public void return menjadi sharing true. Setelah kedua callback normal, false apa pun menimbulkan guard IllegalStateException fixed copy yang mencakup pilihan deteksi/sharing/allowance. RuntimeException tetap primary/suppressed/selfguard existing sesudah attempts. Dua caller produksi wajib tetap memakai group existing sehingga exception dari local-off tidak melewatkan full-stop atau feedback attempt; history-clear tetap abort. Bukan allstoragefailure detection/rollback/OS completion/matchingserveroffproof; caller public void lain, ownership/queuedSTART/status/finaleffects tetap terpisah.

P-FR-48b: Shared shutdown dari UI harus tetap mencoba existing pendingAutomationOffPairing persistence sesudah inner group lima fase melempar RuntimeException. Outer runAll dua callback mempertahankan nested primary identity/suppression/selfguard, pre-pair lookup/final snapshot dan urutan linear. Pending-write Exception tetap handled dengan fixed conservative info; later info RTE tidak mengganti primary. Render/sync sesudah outer tetap normal-only, history-clear abort tetap. Marker legacy attempt bukan durable vault/matching server-off proof atau account-writer fence.

P-FR-49: Dalam stopPrivateLocally private-only, existing runAll dua callback harus mempertahankan urutan PrivateMonitoring.stop→AppRiskRepository.clearTemporaryAllowances dan tetap mencoba callback kedua sesudah RuntimeException pertama. First RuntimeException identity/later nonprimary suppressed/selfguard/nested groups existing tetap; suppression disabled bukan daftar semua failure. Tiga cache array tetap direset setelah group normal, keempat caller tetap abort tail saat RTE, tanpa falseguard baru atau mutasi pending/remote tambahan. Stop public void normal tidak membuktikan semua handledfalse/storage failure diketahui, appclear attempt bukan semua allowance hilang/OS completion/matching server-off proof. Caller lock tetap; actual Android fault/lifecycle/latency belum dibuktikan.

P-FR-50: Listener stop pada error card tab Deteksi harus catch hanya RuntimeException sinkron dari stopPrivateLocally, mencoba fixed conservative info lalu return. Normal info harus di luar try dan menyatakan penghentian diminta/periksa storage/sync, tanpa raw exception atau klaim data tetap tersimpan. Normal dialog RuntimeException tidak boleh diklasifikasi ulang sebagai cleanup failure atau dicoba dua kali. Shared helper dan tiga caller lain tetap meneruskan kegagalan; bukan semua crash ditangani/display proof/OS completion/matching server-off proof.

Ketepatan callsite26Des: satu invokasi info baru berada di failure catch listener ini; existing normal info tetap satu callsite di luar try. Tidak ada caller baru stopPrivateLocally, helper definition, cleanup operation, lock/fence atau network baru.

P-FR-51: Hanya catch persiapan deleteRemoteAccount dan catch hapus riwayat privat memakai fixed conservative copy tanpa exception message. Scope/type/order/caller existing tetap; initial account failure return sebelum DELETE dan history shutdown throw abort clear. Persiapan atau clear dapat sudah mengubah state sebelum failure, bukan rollback/hasil penghapusan selesai/dataunchanged/durable server-off. Catch feedback sendiri dapat no-op/throw; rawmessages caller lain tetap backlog, bukan global sanitization/compliance. Tidak menambah helper/testmethod/caller/operation/lock/fence/network/guard/retry/forcedrender.

Cakupan varian27Des: initial deleteRemoteAccount catch dipakai ordinary maupun private; stopPrivateLocally tetap no-op ordinary. Catch hapus riwayat deteksi berada pada UI privat. Jadi perubahan copy initial account juga berlaku ordinary, tanpa menambah monitoring/permission/model/private feature pada ordinary.

P-FR-52: Tiga existing catch info pada syncRevocation initial remoteContext read, response/postprocessing syncRevocation dan response/postprocessing deleteRemoteAccount memakai copy tetap tanpa raw exception. Tidak mengubah catchscope/Exceptiontype/order/return atau pinned DELETE/ACK/accountbinding/pendingmarker. Initialcatch tetap return sebelum request; responsecatch dapat mengikuti revoked/deleted=true, ACK, partial localwrites/render/successinfo sehingga pesan unconfirmed bukan negative serverresult/rollback/permission to delete proof. Cakupan ordinary+private tetap; generic remote/work rawpath dan callback lain terpisah. Info dapat no-op/throw, bukan display/allcrash/storage/OS/serverproof.

P-FR-53: Existing generic remote(work,done) non-401 error info memakai fixed conservative title/body tanpa e.getMessage/null-dependent message. Typed401 dan semua busy/lifecycle/worker/runOnUiThread/catchscope/proof/status/accountbinding/order tetap; work atau scheduling invocation dapat throw setelah state/server berubah. UI callback yang sudah enqueued tidak otomatis tertangkap worker catch; worker.execute rejection/toast failure sebelum try tetap di luar. Tidak menambah retry/cancellation atau klaim not-sent/rollback/server-off; info no-op/throw/display tidak dijamin. Shared ordinary/private, bukan global UI/log sanitization atau actual sentinel/Android fault proof.

P-FR-54: remote(work,done) harus menangani hanya RejectedExecutionException sinkron dari existing worker.execute: busy=false sebelum fixed conservative info tanpa raw exception. Toast masih sebelumtry; inner workertry/typed401/queued callbacks/proof/accountbinding tetap. Executor aktual final newSingleThreadExecutor/onDestroy.shutdown tidak diganti, retry/cancellation/await tidak ditambah. Reset busy bukan executor hidup kembali/display/seluruhpendingcancelled/serverunchanged/server-off proof; info dapat no-op/throw dan queuedDone/Toastfailure/Error/hang/processkill di luar catch. Shared ordinary/private, self-test submission lain tetap backlog. Actual Activity fault/lifecycle/accessibility belum dibuktikan oleh source review/full build.

P-FR-55: Kandidat **0.3.46-alpha.1/code49** menangani hanya RejectedExecutionException sinkron pada existing worker.execute tombol “Jalankan tes proteksi aman” di home: busy=false sebelum satu upaya info tetap “Penjadwalan tes lokal belum terkonfirmasi”. Callback accepted selfTest→runOnUiThread→busy=false→normalinfo tetap byte-identik. Tidak menambah retry/worker replacement/cancel/await atau mengubah tes DNS, remote helper PR54, proof/account/history/model. Shared ordinary+private tanpa monitoring/permission baru pada ordinary. Executor aktual final newSingleThreadExecutor/onDestroy.shutdown tetap; interface Executor umum dapat inline sehingga scope ini bukan semua implementasi. Penolakan submission bukan tes sudah dijalankan/seluruh task lama batal/OS-serviceoff/serveroff proof. Info dapat no-op saat finishing/destroyed atau throw; busy sudah false sebelumnya. Original rejection ditangani dan tidak otomatis cause/suppressed infofailure. Failure dalam accepted selfTest (termasuk konstruksi query sebelum internaltry), scheduling UI atau queued normalinfo tetap di luar catch submission. Error/hang/fatalVM/processkill/nocallbackOS di luar. Tidak ada helper/testmethod/caller/network/lock/fence/status/storage/schema/migration/phase relocation baru; SATU catch/info/busy assignment baru.


P-FR-56: Kandidat **0.3.47-alpha.1/code50** menangani hanya RuntimeException yang keluar dari invokasi ProtectionService.selfTest di worker yang sudah diterima. Catch menjadwalkan SATU recovery UI action; hanya bila action berjalan, busy=false dilakukan sebelum fixedinfo “Hasil tes lokal belum terkonfirmasi”. Normal result callback tetap byte-identik di luar try, outer submission-rejection PR55 tetap. Tidak mengubah selfTest DNS/proof/history/model atau menambah retry/worker replacement/cancel. Recovery runOnUiThread dipanggil di dalam blok catch selfTest, di luar try yang menangkap pemanggilan selfTest; scheduling failure tidak diklasifikasi ulang/dicoba lagi. Reset busy berada DI DALAM queued UI Runnable, bukan reset sinkron worker atau jaminan callback akan diproses. Info dapat no-op saat finishing/destroyed atau throw setelah assignment; original selfTest RuntimeException sudah handled dan tidak otomatis cause/suppressed jika feedback gagal. Error/hang/fatalVM/processkill/nocallbackOS di luar. Callback normal dan scheduling normal tetap di luar catch; bukan universal busy/UI/error recovery. Shared ordinary+private tanpa monitoring/permission/model baru ordinary; no helper/testmethod/caller/cleanup/writer/lock/fence/network/status/storage/migration/phase relocation baru.

P-FR-57: Kandidat **0.3.48-alpha.1/code51** menangani hanya RuntimeException sinkron dari existing Toast.makeText(...).show() pada awal remote(work,done). Busy guard/busy=true tetap; catch melakukan busy=false sebelum fixedinfo “Persiapan permintaan belum terkonfirmasi”, lalu return bila info normal, sebelum worker.execute. Normal worker/submission/innercatch/typed401/proof/callback tetap byte-identik. Tidak menambah retry/helper/testmethod/newworker/network atau mengubah selfTest/consent/model. Catch HANYA ekspresi Toast, bukan seluruh remote/queuedUI. Reset busy sinkron pada caller sebelum info, bukan jaminan callback/dialog terlihat. Info dapat no-op finishing/destroyed atau throw; return tidak tercapai bila info throw, tetapi worker.execute tetap tidak dicapai pada jalur ini. OriginalToastRTE ditangani dan tidak otomatis cause/suppressed infofailure. Toast dapat sudah punya partialframeworkeffects sebelumthrow; bukan proof no-sideeffects/globalnot-sent/serverunchanged. Error/hang/async/fatalVM/processkill/nocallbackOS di luar. Satu catch/info/busyassignment baru; no retry/executorreplacement/cancel/lock/fence/storage/migration/phase relocation. Ordinary+private sharedUI tanpa monitoring/permission/model baruordinary.
