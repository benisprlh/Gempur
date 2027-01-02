# Changelog

## 0.3.48-alpha.1 — 2 Januari 2027

- Remote: kegagalan sinkron Toast awal memulihkan busy sebelum fixedinfo dan abort sebelum submission. Normal worker/401/proof tetap; bukan all-UI recovery. [Laporan](docs/development/2027-01-02.md).

## 0.3.47-alpha.1 — 1 Januari 2027

- Tes lokal: RuntimeException dari selfTest yang sudah diterima kini menjadwalkan feedback tetap; reset busy terjadi hanya bila action UI berjalan. Normal callback dan submission catch tetap. [Laporan](docs/development/2027-01-01.md).

## 0.3.46-alpha.1 — 31 Desember 2026

- Tes proteksi aman: penolakan sinkron submission worker mengembalikan busy sebelum feedback tetap. Callback DNS accepted tetap; bukan DNS berhasil/worker pulih/seluruh task batal. [Laporan](docs/development/2026-12-31.md).

## 0.3.45-alpha.1 — 30 Desember 2026

- Remote request: penolakan sinkron worker mengembalikan busy sebelum feedback tetap tanpa raw exception. Inner401/proof tetap; task lama/inflight tidak dibatalkan dan reset bukan server-off proof. [Laporan30Des](docs/development/2026-12-30.md).

## 0.3.44-alpha.1 — 29 Desember 2026

- Generic worker non-401: fixed conservative request-result feedback tanpa raw exception. Jalur401/scheduling/proof tetap; work dapat sudah mengubah state/server dan dialog bukan konfirmasi rollback/off. [Laporan29Des](docs/development/2026-12-29.md).

## 0.3.43-alpha.1 — 28 Desember 2026

- Tiga dialog kegagalan persiapan/hasil pencabutan dan hasil penghapusan akun memakai copy tetap tanpa detail exception. Alur/proof/return tetap; bukan global sanitization, rollback atau server-off proof. [Laporan28Des](docs/development/2026-12-28.md).

## 0.3.42-alpha.1 — 27 Desember 2026

- Dua dialog kegagalan cleanup/account preparation memakai pesan tetap konservatif, tanpa raw exception message; abort penghapusan tetap. [Laporan27Des](docs/development/2026-12-27.md).

## 0.3.41-alpha.1 — 26 Desember 2026

- Privat: tombol stop di error card menampilkan feedback tetap saat stop melempar RuntimeException; normal copy kini penghentian diminta, bukan klaim pengiriman/durability terkonfirmasi. Shared cleanup/history-clear abort tetap. [Laporan26Des](docs/development/2026-12-26.md).


## 0.3.40-alpha.1 — 25 Desember 2026

- Privat: stopPrivateLocally tetap mencoba pencabutan koreksi sementara aplikasi setelah RuntimeException stop. Primary/suppressed existing dipertahankan; cache UI dan tail revoke/logout/delete tetap normal-only. Bukan konfirmasi seluruh cleanup atau server-off. [Laporan25Des](docs/development/2026-12-25.md).

## 0.3.39-alpha.1 — 24 Desember 2026

- Privat: setLocalEnabled(false) mempertahankan handled sharing/allowance false dan menampilkan failure melalui guard dengan copy tetap yang mencakup hasil penghentian. Urutan local-off→sharing/caller groups tetap; bukan rollback atau server-off proof. [Laporan24Des](docs/development/2026-12-24.md).

- UI privat: fallback penanda pasangan pending tetap dicoba sesudah lima fase shutdown melempar; render/sync tetap dilewatkan pada exception dan history-clear tetap abort. Upaya penyimpanan bukan proof server-off.

## 0.3.38-alpha.1 — 23 Desember 2026

- Privat: reopt-in tetap mencoba pencabutan koreksi lokal sesudah Exception operasi vault. Kegagalan awal dipertahankan; known cleanup false tetap menahan token/aktivasi baru. Helper produksi memiliki tes checked/runtime/Boolean/selfguard. [Laporan23Des](docs/development/2026-12-23.md) mencatat bukti dan batasnya.

- Build: distribusi Gradle8.14.9/checksum resmi menggantikan8.11.1; gate build/evidence memvalidasi satu versi exact dengan log fresh/hash-bound dan tes penolakan evidence lama/rusak. Bootstrap wrapper existing tetap; bukan klaim semua dependency aman.

## 0.3.37-alpha.1 — 22 Desember 2026

- Privat: catch pengaktifan tetap mencoba feedback konservatif sesudah cleanup RuntimeException, melalui dua recovery callback existing. Original activation failure tetap handled; bukan rollback/off atau visible-dialog proof. [Laporan22Des](docs/development/2026-12-22.md) mencatat gate aktual dan batasnya.

## 0.3.36-alpha.1 — 21 Desember 2026

- Privat: pemulihan consent proses kini memerlukan hasil cleanup allowance true setelah vault disable sebelum token/aktivasi baru. Copy error cabang ini tidak lagi menjanjikan data belum dihapus. Proof/history/model dan alur lain tetap; [laporan21Des](docs/development/2026-12-21.md) mencatat gate dan batas.

## 0.3.35-alpha.1 — 20 Desember 2026

- Privat: dua tombol penghentian langsung kini mencoba menampilkan pesan konservatif ketika RuntimeException sinkron mencapai listener. Tidak memaksa render/sync atau mengubah shared shutdown/history-clear flow; dialog bukan bukti OS/server-off. [Laporan20Des](docs/development/2026-12-20.md) mencatat gate dan batas aktual.

## 0.3.34-alpha.1 — 19 Desember 2026

- Privat: lima fase penghentian lokal dari UI tetap dicoba sesudah RuntimeException pada fase awal, melalui agregator existing. Urutan/localToo/primary-suppressed tetap; tail pending/render/sync tidak diteruskan saat throw. Tidak menyatakan handled false atau OS/server-off selesai. [Laporan19Des](docs/development/2026-12-19.md).

## 0.3.33-alpha.1 — 18 Desember 2026

- Privat: serviceStopped kini memperhitungkan hasil penghentian berbagi/cleanup allowance yang false; cancellation alert tetap dicoba. Error copy mencakup hasil pilihan/sharing/allowance yang belum terkonfirmasi. Urutan/lock/fence/API publik/proof/history tetap; [laporan18Des](docs/development/2026-12-18.md) memisahkan hasil lokal dari bukti OS/server.

## 0.3.32-alpha.1 — 17 Desember 2026

- Privat: cabang onStartCommand selain ACTION_START tetap mencoba stopSelf setelah RuntimeException pada stop, termasuk ACTION_STOP dari notifikasi. Predicate, urutan, identity exception, history/proof dan ownership tetap; return START_NOT_STICKY hanya pada jalur normal. [Laporan17Des](docs/development/2026-12-17.md) mencatat gate dan batas aktual.

## 0.3.31-alpha.1 — 16 Desember 2026

- Privat: permissionLost tetap mencoba stopSelf setelah RuntimeException pada stop/status melalui agregator existing. Copy status menyatakan permintaan penghentian, tanpa klaim antrean/grant/OS selesai. Urutan, guard dan proof/history tetap; [laporan16Des](docs/development/2026-12-16.md) memuat gate dan batas aktual.


## 0.3.30-alpha.1 — 15 Desember 2026

- Privat: onDestroy tetap mencoba shutdown worker dan cleanup/stopForeground milik instance yang eligible setelah RuntimeException pada fase sebelumnya, memakai helper existing. Ownership/finally/history/proof tetap; attempt bukan cleanup OS atau server-off proof. Full gate mengikuti [laporan15Des](docs/development/2026-12-15.md).

## 0.3.29-alpha.1 — 14 Desember 2026

- Privat: local-off RuntimeException pada dua caller tidak melewatkan sharing cleanup; serviceStopped tetap mencoba cancellation alert setelah sharing RuntimeException. Helper/urutan existing dipakai tanpa lock/fence/ownership baru; belum proof seluruh teardown atau OS sukses. [Laporan](docs/development/2026-12-14.md).

## 0.3.28-alpha.1 — 13 Desember 2026

- Privat: upaya cleanup allowance tetap dijalankan setelah RuntimeException fallback local-off/status di disableSharing. Hasil false dan exception pertama dipertahankan; tidak ada perubahan history/proof/format/lock/fence atau klaim cleanup OS selesai. Full gate kandidat mengikuti [laporan13Des](docs/development/2026-12-13.md).

## 0.3.27-alpha.1 — 12 Desember 2026

- Stop privat kini mempertahankan hasil penyimpanan local-off, penghentian grant dan cleanup allowance sehingga hasil false tidak ditimpa status stopped. Fase stop/cancel tetap dicoba; bukan proof seluruh cleanup/OS/server berhasil.

## 0.3.26-alpha.1 — 11 Desember 2026

- Cancellation tiga ID notifikasi privat tetap dicoba ketika salah satu cancel melempar RuntimeException; exception pertama dipertahankan. Empat fase stop memakai agregator yang sama tanpa perubahan urutan. Bukan jaminan seluruh notifikasi OS terhapus atau penyelesaian race restart.

## 0.3.25-alpha.1 — 10 Desember 2026

- Stop privat tetap mencoba penghentian berbagi, stopService dan cancellation notifikasi ketika fase sebelumnya melempar RuntimeException; kegagalan pertama dipertahankan. Bukan jaminan seluruh efek OS/storage berhasil atau penyelesaian race restart.

## 0.3.24-alpha.1 — 9 Desember 2026

- Pemeriksaan dispatch unggah sebelum POST dan sebelum parsing ACK kini terikat snapshot generasi consent/akun/epoch/watch lewat helper checked yang ada; bukan atomic network dispatch atau pembatalan in-flight.

## 0.3.23-alpha.1 — 8 Desember 2026

- Pemeriksaan watch sebelum polling/dispatch notifikasi pendamping kini terikat generasi consent, delapan field akun dan epoch. Respons lama yang sudah usang saat guard ditolak; bukan pembatalan in-flight atau atomic finalcheck-to-notify.

## 0.3.22-alpha.1 — 7 Desember 2026

- Exception cleanup allowance domain tidak lagi melewatkan upaya cleanup allowance aplikasi; failure status/boolean dan isolasi biasa tetap.

## 0.3.21-alpha.1 — 6 Desember 2026

- Publikasi local_only dan sharing_ready memakai guard completion yang ada; pesan tidak mengklaim deteksi aktif atau antrean live.

## 0.3.20-alpha.1 — 5 Desember 2026

- Account-required matching-writefailure kini mencoba cleanup allowance di luar lock dengan fence aktivasi; original write error dan local consent-off dipertahankan.

## 0.3.19-alpha.1 — 4 Desember 2026

- Penghentian account_required terikat konteks consent/akun/epoch; batas storage failure dan QA lifecycle dicatat pada laporan harian.

## 0.3.18-alpha.1 — 3 Desember 2026

- Guard worker instance lama sebelum polling/recheck dispatch/watch dan efek kehilangan izin; tes helper host terpisah dari QA lifecycle Android.

## 0.3.17-alpha.1 — 2 Desember 2026

- Respons polling pendamping yang stale tidak boleh mematikan watch baru. Penghentian watch yang cocok memakai commit prefs diperiksa dan fence upaya cancellation/cleanup di luar lock; bukan jaminan seluruh lifecycle atau efek OS berhasil.

## 0.3.16-alpha.1 — 1 Desember 2026

- Penghentian grant pada jalur unggah terikat konteks consent/akun/epoch; aktivasi menunggu upaya cleanup allowance selesai. Riwayat dan bukti server-off dipertahankan; bukan jaminan seluruh lifecycle atau cleanup OS.

## 0.3.15-alpha.1 — 30 November 2026

- Konfirmasi unggah lokal dan status penerimaan server hanya diterapkan pada konteks consent/akun/epoch yang masih cocok. Kegagalan simpan ACK tidak boleh memublikasikan sukses; bukan bukti notifikasi dibaca atau revokasi server.

## 0.3.14-alpha.1 — 29 November 2026

- Status error dan retry polling/inbox hanya diperbarui bila generasi consent, akun, epoch serta instance layanan tetap cocok pada commit lokal. Hasil lama tidak boleh mengubah retry pilihan baru. Manual stop dan seluruh efek sukses/lifecycle tetap memerlukan review dan QA.

## 0.3.13-alpha.1 — 28 November 2026

- Conditional401 stop mengikat akun, epoch dan generasi consent; fence pemilik menahan aktivasi sampai cleanup dan efek stop selesai. Rejected instance tidak memiliki cleanup consent. Tidak mengklaim crash atomicity atau QA lifecycle HP.

## 0.3.12-alpha.1 — 27 November 2026

- Recheck konteks akun untuk hasil/error client, serta epoch/account/instance sebelum401 menghentikan sesi privat. Tidak mengklaim atomic isolation; generic state/backoff dan QA heldrequest masih perlu ditinjau.

## Tooling — 26 November 2026

- Audit offline catatan review domain berbasis hash; validasi metadata/duplikasi/split dan ringkasan kesepakatan yang masih berupa assertion. Tidak ada data regional baru, training atau perubahan APK runtime.

## 0.3.11-alpha.1 — 25 November 2026

- Tolak status HTTP non-final/tidak valid dan UTF-8 rusak sebelum parsing body sukses; pertahankan status error,401, batas ukuran dan proof pencabutan. Tiga tes transport JVM baru per varian; bukan bukti live HTTP atau QA HP.

## 0.3.10-alpha.1 — kandidat 24 November 2026

- HTTP401 mengakhiri request sebelum body error dibuka/diurai. HTTP error lain mempertahankan status ketika body diagnostik rusak, tidak terbaca atau terlalu besar; respons sukses tetap ketat terhadap error I/O dan batas262144byte. Tidak mengubah protokol consent atau data pengguna.

## Tooling — 23 November 2026

- Diagnostik waktu offline untuk parser DNS, lookup aturan dan inferensi model mentah pada JVM host. Fixture sintetis, batas workload, hash source/model dan laporan JSON. Bukan bukti latensi DNS Android, baterai atau akurasi. Versi aplikasi tetap0.3.9-alpha.1/code12.

## 0.3.9-alpha.1 — kandidat 22 November 2026

- Retry inbox temuan dipisahkan dari dashboard bantuan/koreksi. Inbox gagal memakai backoff tersendiri; HTTP401 tetap mengakhiri sesi. Ini tidak menjamin interval/performa notifikasi pada HP.

## 0.3.8-alpha.1 — kandidat 21 November 2026

- Pemulihan consent lokal setelah proses mati memutus grant berbagi lama secara durable sebelum deteksi lokal dapat diaktifkan. Riwayat tetap disimpan, binding unggah dibersihkan, dan penanda server-off harus disinkronkan sebelum consent berbagi baru.

## 0.3.7-alpha.1 — kandidat 20 November 2026

- Validasi laporan pola nama hanya menerima tindakan ditandai untuk tinjauan. Riwayat server lama tetap terbaca.
- [Laporan pengujian](docs/development/2026-11-19.md).

## Tooling lab privat — 18 November 2026

- Tambah preflight yang membaca status ADB reverse untuk kedua HP dan capability backend loopback tanpa menggunakan proxy.
- [Laporan pengujian](docs/development/2026-11-18.md).

## Tooling upgrade privat — 17 November 2026

- Tambah tool signing lokal untuk APK privat dari evidence penuh. Output dibuat hanya jika sertifikat cocok dengan APK lama dan versionCode naik.
- [Laporan pengujian](docs/development/2026-11-17.md).

## 0.3.6-alpha.1 — kandidat 16 November 2026

- Prioritaskan polling bantuan dan koreksi sebelum inbox temuan. Lewati inbox saat grant berbagi nonaktif atau cooldown ringkasan masih berjalan.
- Sediakan tombol terpisah untuk memuat bantuan dan koreksi di aplikasi. Waktu tunggu retry memakai jam monoton Android.
- [Laporan pengujian](docs/development/2026-11-16.md).

## 0.3.5-alpha.1 — kandidat 15 November 2026

- Pertahankan penanda penghentian berbagi saat konfirmasi server kosong, masih aktif, atau membawa versi izin lama. Cocokkan penanda yang tersimpan sebelum menampilkan penghentian diterima.
- [Laporan pengujian](docs/development/2026-11-15.md#validasi-konfirmasi-pencabutan-di-android).

## Pengujian backend · 15 November 2026

- Tambah tes integrasi SQLite untuk memastikan pencabutan berbagi bertahan setelah backend dibuka kembali dan laporan dengan versi izin lama tetap ditolak.
- [Laporan pengujian](docs/development/2026-11-15.md).

## Perangkat uji · 14 November 2026

- Tambah launcher lab USB yang mengikat backend privat ke loopback dan menyediakan database uji terpisah.
- [Laporan pengujian](docs/development/2026-11-14.md).


## Perangkat uji · 13 November 2026

- Tambah pemeriksaan offline untuk membandingkan signature, application ID privat dan versionCode sebelum upgrade.
- [Laporan pengujian](docs/development/2026-11-13.md).


## 0.3.4-alpha.1 — kandidat 12 November 2026

- Ringkas temuan pendamping dengan jeda 60 detik. Tampilkan permintaan bantuan dan koreksi pada kartu terpisah.
- [Laporan pengujian](docs/development/2026-11-12.md).


## 0.3.3-alpha.1 — kandidat 11 November 2026

- Pindahkan penulisan temuan privat dari jalur respons DNS ke antrean terbatas. Periksa kembali persetujuan sebelum menyimpan temuan tertunda.
- [Laporan pengujian](docs/development/2026-11-11.md).


## 0.3.2-alpha.1 — kandidat 10 November 2026

- Dugaan nama domain/aplikasi ditandai untuk ditinjau, tanpa blokir koneksi atau HOME.
- Konteks berita, edukasi, bantuan dan pemulihan menekan dugaan heuristik; aturan eksplisit tetap berlaku.
- Validasi/release gate: [laporan harian](docs/development/2026-11-10.md). Model V1 tetap beku.


## 0.3.0-alpha.1 — eksperimen AI domain lokal, 2026-11-09

- Model char-ngram regresi logistik yang dilatih dari kategori domain publik dan berjalan offline di APK privat, dengan pilihan AI terpisah yang default mati.
- Sinyal model advisory-only: suspected/flagged, tidak otomatis memblokir. Aturan blokir yang ada tetap berlaku; aplikasi tetap memakai heuristik terpisah.
- Parser bounded, integritas hash manifest, dukungan fitur/abstention dan Python–Java parity; kegagalan model tidak menjadi safe verdict atau reset data.
- Dataset/pin/lisensi, split family/source holdout, selection validation-only, evaluasi final terpisah, serta model card yang memisahkan proxy accuracy dari klaim real-world.
- Backend menerima ml_model hanya untuk domain+suspected+flagged dan mengiklankan localDomainAiSignals; UI menahan sharing pada backend lama. Payload tidak menambahkan skor, isi halaman atau inventaris.
- Preview domain lokal tidak membuka situs atau membuat laporan. Mematikan analisis baru tidak menghapus antrean yang telah disetujui; penghentian sharing tetap terpisah.

Benchmark beku dan perhitungan ulang independen tersedia: test 16.006, precision 99,57%, recall 63,75%, accuracy 90,87%, FPR 0,0916%; source holdout Indonesia pada simulasi kebijakan acuan 7/443 (1,58%), bukan pengukuran HP. Batas atas FPR95 0,1516% dan ketiadaan label independen membuat auto-quarantine tetap ineligible. [Model card](docs/LOCAL_AI_MODEL_CARD.md) menjelaskan kegagalan generalisasi serta tradeoff. [Gate source AI](docs/evidence/2026-11-09-local-ai-build.json) lulus 120 eksekusi tes, kedua lint 0 issue, 69 vektor parity dan 13 tes protokol Python terpisah. Tidak ada klaim AI sangat akurat pada seluruh judol, aplikasi, semua browser, atau HP nyata.

Verifikasi kandidat 0.2 pada 9 November 2026: 100 tes PASS, lint biasa/privat 0 issue, kedua APK terverifikasi, AAB biasa unsigned, instrumentation dikompilasi. Source dan evidence cocok; uji emulator/HP/dua perangkat/baterai belum dilakukan. Lihat [bukti](docs/evidence/2026-11-09-private-build.json).

## 0.2.0-alpha.1 — kandidat uji privat, 2026-11-09

- Varian `privateDebug` dan identitas aplikasi terpisah; debug/release biasa tetap tanpa monitoring dewasa otomatis.
- Pilihan deteksi tambahan lokal dan persetujuan berbagi temuan otomatis yang terpisah, terikat pasangan serta cakupan domain/aplikasi.
- Deteksi berbasis aturan/nama dengan status dugaan yang jelas, antrean terenkripsi terbatas, penggabungan temuan, expiry dan penolakan domain diagnostik.
- Penjaga aplikasi opsional berbasis nama paket Accessibility; aksi HOME, tanpa pembacaan teks layar, suspend aplikasi atau uninstall blocking.
- Pemindaian aplikasi dibatasi query MAIN/LAUNCHER; tidak meminta QUERY_ALL_PACKAGES pada varian mana pun dan tidak mengklaim cakupan headless/seluruh inventaris.
- Kotak temuan dan tinjauan koreksi native pendamping; polling foreground sekitar 30 detik dengan notifikasi umum, bukan FCM/Web Push.
- Koreksi salah blok tepat domain/paket, satu kali izin, cooldown 10 menit dan TTL maksimum 30 menit; peserta menerapkan lokal.
- Server privat default mati, versi grant/scope terpisah, deduplikasi, retensi dan pembersihan pada revoke/logout/delete.
- Hapus riwayat deteksi lokal mempertahankan catatan check-in dan penanda penghentian server tertunda; penghentian lokal tidak disajikan sebagai bukti revokasi server.

Verifikasi penuh 0.2 tercatat pada bukti historis di atas. Tidak ada klaim uji HP, operasi 24/7, seluruh website/aplikasi terdeteksi, hosting siap, atau persetujuan Play. Daftar 10 seed domain dan 480 kandidat Indonesia pending review belum diperluas oleh fitur ini.

## 0.1.0-alpha.1 — 2026-11-09

### Implementasi awal

- Aplikasi Android Java native dengan proteksi DNS lokal yang terlihat.
- Catatan check-in terenkripsi dan rencana pengalihan lokal.
- Pairing sukarela, snapshot manual, permintaan dukungan, koreksi domain terarah, revokasi.
- Backend Node.js 24/SQLite dan dashboard pendamping responsif, tanpa SDK analytics.
- Parser DNS/IPv4/UDP defensif dan aturan domain berlisensi/provenance.
- Verifikasi paket aturan RSA; distribusi pembaruan belum aktif sampai release public key diprovisikan.
- Verifier mandiri untuk tes, lint, APK debug, AAB unsigned dan kompilasi instrumentation APK; workflow Actions awal dihentikan atas pilihan pemilik.
- Dokumen rilis, privasi, deklarasi Play dan rencana pengembangan.

### Penggantian jalur build

- Full gate dengan evidence source/report/artifact, hash, freshness dan penolakan PARTIAL/FAIL.
- Pengemas ZIP yang hanya menerima evidence penuh yang cocok dengan source saat ini.
- 14 tes verifier ditambahkan; run penuh 55 tes PASS dan lint 0 issue.
- Environment build membatasi credential yang diteruskan; log menyamarkan secret termasuk JVM options.
- Fixture reset instrumentasi memerlukan emulator terisolasi dan opt-in eksplisit; tidak ada tes perangkat otomatis.

### Batas rilis

Ini alpha pengembangan. Coverage DNS tidak mencakup semua browser/jalur, daftar Indonesia belum dipromosikan, tidak ada hosting bawaan atau persetujuan Play. Lihat matriks readiness untuk hasil aktual tiap gate.

