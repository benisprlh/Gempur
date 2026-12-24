# Roadmap data AI domain Indonesia

Riset sumber primer: **9 November 2026**. Belum ditemukan dataset baru yang siap dipakai dengan label judol/nonjudol Indonesia, lisensi dataset yang jelas, dan evaluasi independen. Tidak ada data diimpor atau model diubah dalam riset ini.

## Baseline beku

Eksperimen `domain-ml-2026-11-09-v1`, model, ambang, split dan hasil pertama tetap dibekukan; jangan retune memakai final test atau holdout yang sudah dilihat. [Model card](LOCAL_AI_MODEL_CARD.md) menjadi sumber hasil lengkap.

- Final test: 16.006 keluarga, 4.003 proxy positif dan 12.003 proxy negatif; TP 2.552, FP 11, TN 11.992, FN 1.451.
- Holdout Indonesia arfshl: 443 proxy positif, 7 flag kebijakan acuan (**recall 1,58%**), tanpa negatif. Ini bukan accuracy, precision atau pengukuran HP nyata.
- AI tetap advisory-only; label independen yang diadjudikasi belum tersedia. Hasil tinggi paper atau proxy feed tidak membuka gate pemblokiran otomatis.

## Sumber baru dan blocker

| Sumber primer | Status dan keputusan |
| --- | --- |
| [Paper Amikom, DOI 10.47065/bulletincsr.v5i4.586](https://www.hostjournals.com/bulletincsr/article/view/586), [PDF](https://hostjournals.com/bulletincsr/article/download/586/355/2314) | Atribut URL/domain/teks/`is_gambling`; isi paper menyebut 24.336 positif dan 36.529 negatif setelah pemeriksaan manusia. Abstract tidak konsisten: 34.336 positif. Artikel CC BY 4.0 **bukan bukti lisensi dataset**; landing menyatakan data unduhan belum tersedia, dan tidak ditemukan rilis dataset. Blocker: memperoleh bytes dataset, provenance, tanggal, metode anotasi dan izin dataset eksplisit. |
| [ABPindo](https://github.com/ABPindo/indonesianadblockrules/tree/1f74f25df319c2e40403d2665e2ec87fd9d99af6), [lisensi](https://github.com/ABPindo/indonesianadblockrules/blob/1f74f25df319c2e40403d2665e2ec87fd9d99af6/LICENSE) | Pool kandidat Indonesia/Malaysia; dual GPLv3+ atau CC BY-SA 3.0+, atribusi The ABPindo authors. `src/adult/adult_thirdparty.txt` mencampur judi/dewasa/iklan/pelacak dan aturan third-party/popup/path. **Bukan ground truth judol**; jangan ubah menjadi blok seluruh domain. Perlu anotasi dan pemeriksaan kompatibilitas distribusi. |
| [Just Dork and Crawl, arXiv v1](https://arxiv.org/html/2508.19368v1) | Pengumpulan Mei 2025: 453 halaman defacement, 8.837 URL pihak ketiga/5.930 domain. Artikel CC BY 4.0; kode/sebagian besar dataset dijanjikan setelah penerimaan, tanpa tautan rilis ditemukan pada versi diperiksa. Tautan pihak ketiga tidak semuanya judol; label halaman yang diretas tidak otomatis berlaku untuk seluruh domain institusi. |
| [Skiddle-ID mirror](https://github.com/Skiddle-ID/blocklist/tree/2221d05e91d3e99220c2519d8859bf146371f1a4) | Repo MIT, tetapi `situs_judi.txt` saat diperiksa berisi literal `404: Not Found`. URL upstream tersembunyi dalam Secrets; workflow `curl` tidak memakai `--fail`. File split besar tidak membuktikan kategori/freshness. **Tidak digunakan.** |

Tidak ada kontak/email kepada penulis; pengiriman belum diotorisasi. Klaim akurasi 99–100% paper Amikom bukan hasil Gempur: split 80:20/K-fold tidak membuktikan pemisahan keluarga atau waktu; confusion matrix CNN juga masih memiliki kesalahan.

## Pemeriksaan 14 November 2026

- Halaman penerbit Amikom masih menyatakan data unduhan belum tersedia. Akses ke data, lisensi dataset, serta bukti anotasi independen masih diperlukan. [Artikel](https://hostjournals.com/bulletincsr/article/view/586)
- Dataset COMNETS UNSRI menjelaskan pengukuran lalu lintas dari tiga sesi. Berkas dibatasi akses. Metadata tidak mendokumentasikan kontrol negatif dan label keluarga hostname yang dibutuhkan evaluasi Gempur. Tidak ada impor. [Rekaman dataset](https://zenodo.org/records/15233150)
- Kasus normalisasi Wikimedia Commons setelah verifikasi manual memberi kandidat kontrol historis untuk evaluasi salah blokir. Kasus tersebut perlu ditinjau pada cakupan hostname dan waktu yang relevan sebelum dimasukkan ke evaluasi. [Komdigi](https://portal.komdigi.go.id/kanal-publik/berita-kini/10095)

## Pemeriksaan 16 November 2026

- Statistik Komdigi menjumlahkan kasus dari situs dan media sosial. Publikasi kementerian juga mencatat konten muncul di layanan bersama seperti media sosial dan berbagi berkas. Angka kasus tidak menyediakan pasangan hostname, label, waktu observasi, dan kontrol negatif yang diperlukan untuk evaluasi Gempur. Jangan blokir seluruh host bersama berdasarkan laporan konten dari satu akun atau halaman. [Statistik 2023](https://data.komdigi.go.id/publikasi/document/data-statistik-aplikasi-informatika-2023) · [Rilis Komdigi Oktober 2026](https://www.komdigi.go.id/berita/artikel/detail/dua-tahun-kemkomdigi-jaga-ruang-digital-403-juta-konten-judi-online-telah-ditangani)

## Pemeriksaan 17 November 2026

- Rekaman Universitas Bung Hatta menyebut URL bersumber dari UT1, dengan scraping dan pelabelan manual menurut penulis. Karena V1 memakai UT1, dataset ini belum memenuhi pemisahan sumber untuk holdout baru. Metadata publik belum memberi lisensi penggunaan ulang yang eksplisit. Berkas tidak diunduh. [Zenodo 21137056](https://zenodo.org/records/21137056)
- Dataset TOMCAT Indonesia mengumpulkan respons psikometrik orang dewasa. Variabel yang dipublikasikan tidak menyediakan label hostname dan kontrol negatif regional. Data peserta tidak digunakan untuk eksperimen domain. [Mendeley Data](https://data.mendeley.com/datasets/rk42nr4xsn/1)

## Pemeriksaan 18 November 2026

- Proyek gamblingdet-id menyebut sumber Trust Positif dan SimilarWeb untuk tangkapan situs. README menautkan dataset gambar. Metadata yang diperiksa belum membuktikan daftar hostname bertanggal, izin penggunaan ulang data hostname, anotasi negatif independen atau pemisahan keluarga. [Repository penelitian](https://github.com/azzandwi1/identifying-indonesian-gambling-websites-using-multimodal-late-fusion-technique)
- Dataset promosi multimodal ITS mencantumkan lisensi CC BY 4.0 pada kartu dataset dan mendeskripsikan 5.028 unggahan yang dianotasi dari media sosial. Label unggahan tidak memberi label hostname untuk layanan bersama. Berkas tidak diimpor dan tidak ada tambahan aturan. [Kartu dataset](https://huggingface.co/datasets/0xRafie/indonesian-gambling-multimodal-dataset)

## Pemeriksaan 19 November 2026

- Pool domain Indonesia menggabungkan Tranco, Common Crawl dan sumber nama domain lain. Daftar popularitas/keberadaan belum memberi label benign atau judol. Pool perlu pemeriksaan lisensi tiap sumber, tanggal observasi dan anotasi independen sebelum menjadi kontrol negatif. Tidak ada impor. [Metadata pool](https://github.com/ManaSiWibi/dataset-domain-indonesia)
- Organisasi IOG-ISPACS-25 kini mendeskripsikan kode penelitian defacement yang dibahas pada roadmap awal. Metadata mendeskripsikan halaman diretas, dengan false positives dari pencarian kata kunci. Kategori halaman tidak mengklasifikasikan keseluruhan domain institusi. Inventaris dataset bertanggal dan izin distribusi perlu diperiksa sebelum akuisisi. [Halaman penelitian](https://github.com/IOG-ISPACS-25)

## Protokol kandidat berikutnya

1. Verifikasi lisensi dataset, pin bytes/commit/hash dan provenance setiap sumber. UT1, Sinfonietta dan arfshl sudah digunakan/dicadangkan; agregator seperti Hagezi yang menggabungkannya bukan holdout independen.
2. Sebelum training, cadangkan **holdout Indonesia dan waktu baru** beserta keluarga domainnya. Data yang sudah dilihat menjadi data pengembangan saja untuk kandidat berikutnya; riwayat v1 dipertahankan.
3. Anotasi independen positif dan negatif regional yang representatif, termasuk berita/edukasi judi, pemulihan, bank, gim tanpa taruhan, nama ambigu dan defacement. Direktori pemerintah/popularitas bukan bukti benign. Catat label uncertain, tanggal dan adjudikasi; jangan mengunjungi situs judi otomatis dari proses riset harian.
4. Fit preprocessing pada train; pilih model/ambang pada validation. Bekukan kandidat sebelum sekali membuka test baru. Laporkan confusion matrix, recall termasuk abstention, precision/FPR beserta interval, coverage dan batas sumber; jalankan parity serta QA perangkat terpisah.

Riset harian berikutnya memeriksa rilis sumber dan menyelesaikan blocker nyata, bukan menjanjikan data baru, akurasi 99%, atau tanggal auto-block sebelum bukti tersedia.

## Pemeriksaan 21 November 2026

Halaman paper Amikom tidak menautkan rilis dataset hostname yang dapat diverifikasi pada pemeriksaan ini; bagian Downloads bukan bukti lisensi dataset. Rekaman COMNETS tetap Restricted, menjelaskan pengumpulan sesi lalu lintas dan belum menyediakan kontrol negatif hostname independen pada metadata publik. Tidak ada data diunduh, kontak penulis, tambahan aturan produksi atau training. [Amikom](https://hostjournals.com/bulletincsr/article/view/586) · [COMNETS](https://zenodo.org/records/15233150).

## Pemeriksaan 26 November 2026

Landing Amikom masih menyatakan download data belum tersedia; COMNETS masih restricted dan metadata sesi trafik belum menyediakan label hostname/kontrol negatif independen yang diperlukan. Tidak ada impor/kontak atau training. [Amikom](https://hostjournals.com/bulletincsr/article/view/586) · [COMNETS](https://zenodo.org/records/15233150). Tool [audit review](DOMAIN_REVIEW_AUDIT.md) kini menyiapkan pemeriksaan struktural catatan berikutnya, bukan solusi perolehan label. Lisensi artikel tidak otomatis melisensikan dataset; SPDX yang dicatat adalah assertion operator.480 kandidat tetap pending.

## Pemeriksaan 29 November 2026

[Wikidata structured data](https://www.wikidata.org/wiki/Wikidata:Licensing) memakai CC0, sehingga dapat menjadi sumber kandidat kontrol regional berikutnya. Namun[P856 official website](https://www.wikidata.org/wiki/Property:P856) mencakup URL kini atau dahulu, termasuk instruksi mempertahankan URL yang mati/dibajak. Properti itu bukan label benign, reputasi terkini atau alasan auto-allowlist. Pool Indonesia memerlukan pin revision/timestamp/hash, referensi/rank/qualifier, normalisasi hostname, review status/konten bertanggal serta pemisahan source/time/family sebelum fit. Tidak ada query dataset, impor, anotasi manusia atau training dilakukan pada run ini. Lisensi struktur Wikidata tidak melisensikan ulang konten situs yang ditautkan. V1 dan 480 kandidat tetap beku/pending; label independen0.

COMNETS tetap restricted **walau metadata Rights mencantumkan CC BY4.0**. Akses bytes, format/provenance, label hostname serta kontrol negatif independen belum tersedia untuk evaluasi Gempur. Tidak meminta akses atau menghubungi penulis. Pemeriksaan ulang Amikom timeout; dataset belum berhasil diperoleh, tanpa klaim baru mengenai isi Downloads.

## Klarifikasi 30 November 2026

Pemeriksaan ulang [landing Amikom](https://hostjournals.com/bulletincsr/article/view/586) menunjukkan kalimat pada bagian generik OJS Downloads. Kalimat itu dapat merujuk statistik unduhan artikel; jangan memakai interpretasi historis tersebut sebagai bukti tunggal ketiadaan dataset penelitian. Status operasional tetap: dataset hostname berlisensi belum diperoleh/diverifikasi. Riwayat pemeriksaan dipertahankan, tanpa impor/kontak/training. COMNETS tetap restricted walau Rights CC BY4.0. [Riset lengkap](development/2026-11-30-research.md).

## Pemeriksaan 1 Desember 2026

[Safe Browsing](https://developers.google.com/safe-browsing/reference/rest/v4/ThreatType) memuat jenis ancaman keamanan, bukan kategori judol. No-hit bukan label benign/nonjudol; threat-hit juga tidak membuktikan judi. [Syarat penggunaan](https://developers.google.com/safe-browsing/reference/Appropriate.Usage) perlu dinilai terpisah sebelum integrasi. Tidak ada API/key/query target atau impor. Wikidata tetap metadata kandidat; Amikom dataset belum diperoleh, OJS Downloads bukan bukti ketiadaan dataset. COMNETS file restricted; retry Rights hari ini kena429 sehingga klaim CC BY4.0 merujuk pemeriksaan sebelumnya. V1 dan480kandidat tetap; label independen0. [Riset lengkap](development/2026-12-01-research.md).

## Pemeriksaan 2 Desember 2026

[Citizen Lab test-lists](https://github.com/citizenlab/test-lists/blob/d7a44556dedb3433a21ecc89b2a471eb25cc9cfd/README.md) menyediakan kandidat metadata negara/kategori, dengan lisensi data CC BY-NC-SA4.0 menurut README yang dipin. Ini bukan otomatis siap penggunaan/distribusi komersial. [OONI](https://ooni.org/get-involved/contribute-test-lists/) menjelaskan testlists bukan blocklists dan hasil Probe dipublikasikan otomatis; tidak menjalankan Probe, mengunjungi URL, mengimpor korpus atau menyalin target ke repo. Kategori URL bukan label hostname independen dan tidak membenarkan blok shared host. Keputusan lisensi, provenance, review bertanggal dan holdout source/time/family baru tetap wajib sebelum fit. V1/480kandidat tetap, label independen0. [Riset lengkap](development/2026-12-02-research.md).


### Tinjauan 3 Desember 2026

[Sampe dkk. DOI10.32520/stmsi.v15i8.6457](https://sistemasi.ftik.unisi.ac.id/index.php/stmsi/article/view/6457), PDF bagian3.1, menyebut satu anotator. Korpus halaman HTML/SEO spam pada domain akademik bukan label hostname benign/judol independen, dan injeksi halaman tidak membenarkan blok seluruh host institusi. Dataset bytes/lisensi belum diperoleh/diverifikasi; tidak mengimpor/menghubungi penulis atau memindahkan metrik ke model nama domain. [Riset3Des](development/2026-12-03-research.md). COMNETS berhasil dibaca ulang hari ini: files Restricted dan Rights CC BY4.0; akses bytes tetap belum tersedia. Label independen tetap0, V1 tidak diubah.


### Tinjauan 4 Desember 2026

[CrUX methodology](https://developer.chrome.com/docs/crux/methodology) secara eksplisit menyatakan lisensi dataset CC BY4.0; [BigQuery](https://developer.chrome.com/docs/crux/bigquery) mendokumentasikan metadata bulanan origin/country/device. Ini kandidat sampling pool kontrol regional, bukan label benign/judol atau allowlist. Negara pengalaman pengguna bukan lokasi operator/.id; popularity/discoverability bukan keamanan. Tidak ada query/cloudaccount/project/API/key/impor/biaya. Perlu snapshot/hash/atribusi, normalisasi origin→hostname, review independen/uncertain/shared-host dan holdout source/time/family baru sebelumfit. V1 tetap, label independen0. [Riset4Des](development/2026-12-04-research.md).


### Tinjauan 5 Desember 2026

[Tranco](https://tranco-list.eu/) mengagregasi beberapa provider termasuk CrUX/Cloudflare; samplingTranco danholdoutCrUX tidak otomatis independen. Atribusi komponen memiliki ketentuan berbeda termasuk NC, dan atribusiCrUX padaTranco berbeda dari dokumentasi Google datasetCCBY4; jangan menyimpulkan agregat permissive dari satu komponen atau memilih lisensi dengan asumsi. Belum ada bytes/query/list/APIkey/impor/training. Popularitas bukan benign/judollabel; perlupin ID/time/hash/provider/license+review independen danholdoutsource/time/familybaru. NIST assessorindependen bukan duaIDhuman_asserted otomatis. [Riset5Des](development/2026-12-05-research.md). V1 tetap/labelindependen0.


### Tinjauan 6 Desember 2026

[Common Crawl Host Index](https://commoncrawl.org/blog/introducing-the-host-index) menyediakan kandidat metadata perhost/crawl (status/robots/nonEnglish), bukan label Indonesia/benign/judol. [Terms of Use](https://commoncrawl.org/terms-of-use) membedakan akses layanan dan hak konten pemilik; freeHTTPaccess bukan lisensi blanket konten/data turunan. Tidak ada rows/listbytes/query/SQL/API/impor/kunjungan target atau training. Sebelum penggunaan: verifikasi hak artefak metadata spesifik, snapshot/crawl/hash/provenance, grouping/sharedhost serta review independen/uncertain danholdoutsource/time/familybaru. V1 tetap, labelindependen0. [Riset6Des](development/2026-12-06-research.md).


### Tinjauan 7 Desember 2026

[Open Data Bireuen — Jumlah Portal Situs Website](https://data.bireuenkab.go.id/dataset/jumlah-portal-situs-website) mendeskripsikan jumlah portal perangkat daerah2023, bukan roster hostname berlabel independen/snapshotkonten2026. Metadata diperbarui22Mei2024, lisensi label CreativeCommonsAttribution menautkan kategori generik tanpa versi spesifik terverifikasi. Tidak ada CSVbytes/schema/hash/hostname diambil; jangan mengklaim setiap fieldCSV tidakmemuatURL atau CC BY4 tertentu. Sebelum sampling: verifikasi unitbaris/tahun/cakupan/bytes/hash/licenseversion/provenance, lalu reviewindependen/uncertain/sharedhost/newsource-time-familyholdouts. Nama instansi/pemerintah bukan benignlabel/allowlist. [Riset7Des](development/2026-12-07-research.md). V1 tetap/labelindependen0.

### Tinjauan 8 Desember 2026

[Roster website Pemerintah Kota Probolinggo](https://satudata.probolinggokota.go.id/dataset/nama-website-perangkat-daerah-di-pemerintah-kota-probolinggo) / resource2025 mendeskripsikan unit website dan schema alamat_website+alamat_email; metadata10April2026/genericCCAttribution belum membuktikan versi lisensi/bytes/hash/schema aktual/konten/label independen. CSV/preview/hostname roster tidak diambil; jangan ikutkan email/kontak jika kelak mengakuisisi. Deskripsi domain mengindikasikan risiko subdomain satu keluarga, bukan hasil inspeksi seluruh baris. Perlu lisensi artefak spesifik, snapshot/hash/provenance/time+reviewindependen/uncertain/sharedhost/holdoutsource-time-familybaru sebelumfit. Tidak ada impor/training/produksidomainbaru; V1 beku/labelindependen0/autoquarantineNO-GO. [Riset8Des](development/2026-12-08-research.md).

### Tinjauan 9 Desember 2026

Ekstrak indeks pencarian dokumen resmi [Kepgub Jawa Barat No.048/Kep.437-Diskominfo/2023](https://file.jabarprov.go.id/webdiskom/media/img/information/produk-hukum/Kepgub%20Jawa%20Barat%20No%20048_Kep.437-Diskominfo_2023.pdf) menyebut penggunaan kembali dataset Open Data dengan atribusi sumber. PDF lengkap tidak berhasil dibuka alat; bukan verifikasi seluruh syarat/lisensi komersial/redistribusi/versi CC BY tertentu. Portal metadata regional atau sindikasi katalog tidak otomatis memberi lisensi artefak maupun source holdout independen. Sebelum akuisisi, verifikasi portal asal/penerbit/teks hak yang berlaku/artefak/unit/schema/snapshot/time/hash/provenance; jangan ikutkan email/kontak. Roster Probolinggo masih pending bytes/hash/versi lisensi serta review hostname independen; metadata bukan benign/judol/allowlist. Tidak ada CSV/querytarget/impor/training/kontak atau dataset siap-fit baru. V1 tetap beku, labelindependen0/autoquarantineNO-GO; holdoutsource-time-familybaru wajib sebelumfit. [Riset9Des](development/2026-12-09-research.md).

### Tinjauan 10 Desember 2026

[Kartu primer Indonesian Online Gambling Promotion Multimodal Dataset](https://huggingface.co/datasets/0xRafie/indonesian-gambling-multimodal-dataset) mendeskripsikan unit post media sosial gambar/caption, bukan hostname/domainfamily atau paket+sertifikat. Metadata/anotasi dinyatakan CC BY-NC4.0, sementara gambar/caption tetap milik asal dan tidak dicakup. Anotasi manual oleh penulis bukan label hostname independen yang ditinjau Gempur; non-promosi perpost bukan benignhost/allowlist. Kandidat ini dikeluarkan dari akuisisi/training hostname saat ini; tidak ada rows/gambar/caption/target diambil atau screen/OCR ditambah. Tetap perlu artefak hostname berhak pakai/provenance/time/hash/schema, review regional independen positif-negatif/uncertain/sharedhost, serta holdoutsource-time-familybaru sebelumfit. Tidak ada data siap-fit baru atau training; V1 beku, labelindependen0/autoquarantineNO-GO. [Riset10Des](development/2026-12-10-research.md).

### Tinjauan 11 Desember 2026

[Paparan resmi PANDI “Judi Online”8Oktober2024](https://pandi.id/public/files/2024/10/judi-online-1728883778.pdf) membedakan41.798laporan dan9.998domain per30September2024, dengan sumber campuran kerja sama Kominfo/CleanDNS/masyarakat/crawler. Angka laporan bukan support model/jumlah label hostname independen; statistik historis bukan korpus terkini2026, kontrol negatif atau verifikasi lisensi bytes. Telusuri sourcechain sebelum menyebut feed penerbit berbeda sebagai source holdout independen. [Panduan PSL](https://publicsuffix.org/submit/) menyatakan PSL bukan indikator keamanan/trust; pinnedPSL hanya grouping/normalisasi, bukan benign/judol label atau allowlist. Tetap perlu artefak berhak pakai/time/hash/schema/provenance, review regional positif-negatif/uncertain/sharedhost/defacement dan holdoutsource-time-familybaru sebelumfit. Tidak ada korpus/rows/impor/training/kontak; V1 beku/labelindependen0/autoquarantineNO-GO. [Riset11Des](development/2026-12-11-research.md).

### Tinjauan 12 Desember 2026

[UCI PhiUSIIL Phishing URL (Website), dataset967](https://archive.ics.uci.edu/dataset/967/phiusil-phishing-url-dataset) menyatakan lisensi dataset CC BY4.0 pada metadata primer yang dibaca12Des; blocker bukan ketiadaan lisensi yang terbaca, melainkan unit URL/webpage dan label legitimate/phishing tidak menjadi hostname nonjudol/judol Indonesia/current2026 atau kontrol negatif independen. Tidak mengunduh CSV/rows atau mengimpor. Isi README [CekURL/MLPBL](https://gitlab.com/rizkiramadhanirizki12/MLPBL) hanya terbaca sebagai ekstrak indeks primer; README/LICENSE langsung gagal alat. Campuran PhiUSIIL/TrustPositif/Tranco dan relabel government/education yang disebut ekstrak bukan bukti pipeline/lisensi dataset turunan atau adjudikasi hostname manusia independen. Lisensi kode bukan izin agregat seluruh input, dan publisher berbeda/shared upstream bukan source holdout independen. Tetap perlu bytes/hash/schema/provenance/sourcechain/hak spesifik, review regional positif-negatif/uncertain/sharedhost dan holdoutsource-time-familybaru sebelumfit. Tidak ada data siap-fit/training/domain produksi baru; V1 beku/labelindependen0/auto-quarantineNO-GO. [Riset12Des](development/2026-12-12-research.md).

### Tinjauan 13 Desember 2026

[Syarat DataHub Komdigi](https://datahub.komdigi.go.id/public/syarat-dan-ketentuan) §3.2 membatasi scraping/crawling/ekstraksi massal tanpa izin; §4.2 menyatakan penelitian/pendidikan/nonkomersial dengan atribusi serta izin tertulis untuk komersial kecuali dinyatakan lain, dan §5.3 membatasi penggunaan internal data yang diterima. Ini bukan lisensi universal semua feed Komdigi/TrustPositif; tanggal tampilan13Des tidak membuktikan revisi kebijakan. Jangan membuat crawler atau memasukkan data ke korpus/APK berdasarkan akses portal/pilot privat; perlu jalur akuisisi dan hak artefak/redistribusi spesifik. Tidak mengambil listbytes atau meminta data/kontak pihak lain.

[Disclaimer Banjarnegara](https://opendata.banjarnegarakab.go.id/disclaimer) defaultCCBY4 kecuali metadata berbeda tidak menyelesaikan filter katalog SA/landing license placeholder. Dataset [jumlah desa yang memiliki website aktif](https://opendata.banjarnegarakab.go.id/dataset/jumlah-desa-yang-memiliki-website-aktif) berunit hitungan2018–2023, bukan roster hostname/currentcontent review; tidak dipilih untuk akuisisi kontrol hostname. Preview agregat sempat tampil di indeks pencarian, tanpa unduh resource/penyimpanan baris. Government/popularity/aktif bukan benign/nonjudol label. Rincian [riset13Des](development/2026-12-13-research.md).

V1/source/split/threshold/evaluation tetap beku; Indonesia7/443 proxy positif-only, label independen0,480pending dan auto-quarantineNO-GO. Tidak ada impor/fit/domain produksi/katalog sertifikat baru. Akuisisi berikutnya memerlukan authorizedbytes/rightsfull/schema/time/hash/sourcechain, independentpositive-negative review termasuk uncertain/sharedhost/defacement dan holdout source/time/family baru sebelumfit; bukan retuning pada testlama.

### Tinjauan 14 Desember 2026

[Metadata primer OKU Timur](https://satudata.okutimurkab.go.id/id/dataset/daftar-domain-desa-id-yang-dikelola-dinas-komunikasi-dan-informatika-tahun-2026) mendeskripsikan daftar domain desa.id tahun2026/update20Mei2026, resource PDF melalui Drive, dan secara eksplisit No License Provided. Unit roster lebih relevan dibanding hitungan portal/desa, tetapi belum ada artifactrights/authorizedbytes/hash/schema atau review hostname independen; PDF/Drive tidak dibuka dan kandidat tidak diakuisisi/diimpor. Tahun judul/governmentdomain bukan label benign/currentcontent/allowlist; sharedhost/kompromi/perubahan konten tetap perlu review.

[Metadata sindikasi SDI Tangerang](https://data.go.id/dataset/dataset/nama-domain-dan-sub-domain-website-resmi-pemerintah-di-kabupaten-tangerang) bertanggal16Oktober2024 masih mencatat proses pemenuhan PrinsipSDI. Terbuka bukan lisensi penggunaan/redistribusi artefak atau bukti subdomain berbeda sebagai keluarga independen; portal asal/resource belum diverifikasi pada riset ini. Jangan menganggap feed/publisher berbeda otomatis holdout independen. [Riset14Des](development/2026-12-14-research.md).

Tidak mengambil PDF/CSV/listbytes/target/kontak atau menghubungi penerbit. Akuisisi selanjutnya memerlukan rightsfull/authorizedbytes/schema/unit/time/hash/sourcechain, review positif-negatif Indonesia independen termasuk uncertain/sharedhost/defacement dan holdout source/time/family baru sebelumfit. V1/source/split/threshold/evaluation tetap beku private/default-off/advisory; labelindependen0/Indonesia7dari443proxypositif-only/480pending/auto-quarantineNO-GO. Tidak ada training/aturan produksi/katalog paket+sertifikat baru; softwaregate bukan ilmiah dan metrikdomain bukan validasiapp.

### Tinjauan 15 Desember 2026

[Metadata primer SDI PSrE Indonesia](https://data.go.id/dataset/dataset/daftar-penyelenggara-sertifikasi-elektronik-psre-indonesia-per-tahun-2023) memakai judul2023 tetapi deskripsi tahun data per2021; metadata publikasi/modifikasi2026 bukan review konten hostname2026. Unit organisasi penyelenggara sertifikasi elektronik bukan katalog package Android/APK hash/signer certificate atau label benign/nonjudol independen. Schema deskripsi memuat website serta penanggungjawab/telepon, tetapi kontak tidak disalin. Terbuka bukan teks hak artefak, dan badge resource aktif200/waktu pemeriksaan portal bukan download bytes terverifikasi. Tidak mengambil XLSX/resource atau mengimpor.

[Portal Jawa Tengah roster website desa TW1 2023/Demak](https://data.jatengprov.go.id/en/dataset/daftar-website-desa-tw-1-tahun-2023) hanya terbaca melalui ekstrak indeks primer (metadata22Juli2023/resourcePDF/genericCreativeCommonsAttribution/harvestfields). Pembukaan lengkap gagal alat, bukan404/absence atau verifikasi versiCCBY4/artifactrights. Roster lama dan field harvest belum memberi independentlabels atau sourceholdout baru; publisher sindikasi berbeda dapat satu upstream. PDF/hostname tidak diambil. [Riset15Des](development/2026-12-15-research.md).

Kedua kandidat belum diakuisisi: perlu authorizedbytes/rightsfull/schema/unit/year/time/hash/sourcechain, review positif-negatif Indonesia independen/uncertain/sharedhost/defacement dan holdout source/time/family baru sebelumfit. Tidak menghubungi penerbit atau menyalin kontak ke korpus/repo. V1 tetap beku private/default-off/advisory, Indonesia7/443 proxy positif-only/independentlabels0/480pending/auto-quarantineNO-GO; tidak ada fit, aturan produksi atau katalog paket+sertifikat baru. Government/certificateissuer/popularity bukan trust/benignlabel dan metrikdomain bukanvalidasiapp.

### Tinjauan 16 Desember 2026

[Metadata resmi roster website OPD Kalbar](https://data.kalbarprov.go.id/tr/dataset/daftar-website-organisasi-perangkat-daerah-pemprov-kalbar) hanya terbaca sebagai ekstrak indeks primer: sumber Bidang Komunikasi Publik Diskominfo Kalbar, dibuat/diperbarui4Desember2023, genericCreativeCommonsAttribution serta resource XLSX/CSV dan format lain pada locale berbeda. Direct open landing gagal alat, bukan404/absence/verifiedbytes/lisensi4.0. Banyak format/locale dari dataset sama tidak memberi sourceholdout independen; metadata2023 bukan review konten2026. Hak artefak spesifik/authorizedbytes/schema/unit/time/hash/sourcechain serta review positif-negatif/uncertain/sharedhost/defacement tetap diperlukan. Tidak mengambil resource/hostname/kontak atau menghubungi penerbit.

[Studi pengguna blocking software](https://link.springer.com/article/10.1007/s10899-026-10543-x), terbit12Agustus2026 dan dibaca pada publisher16Des, cross-sectional156 pengguna BetBlocker internasional berbahasa Inggris; persepsi manfaat bukan efek kausal pemulihan, akurasi Gempur/hostname, bukti Indonesia atau izin memakai data peserta sebagai dataset. Tidak mengambil participantrows atau menambah survei klinis. [Riset16Des](development/2026-12-16-research.md).

V1/source/split/threshold/evaluation tetap beku private/default-off/advisory; labelindependen0/Indonesia7dari443proxypositif-only/480pending/auto-quarantineNO-GO. Tidak ada fit/impor/domain produksi/katalog paket+sertifikat baru. Eksperimen baru tetap memerlukan hak artefak/provenance/time/hash, independentpositive-negative review dan holdout source/time/family baru sebelumfit; publisher/format/government/popularity bukan benign/allowlistlabel, dan metrik domain bukan validasiapp.

### Tinjauan 17 Desember 2026

[Hipo university-domains-list](https://github.com/Hipo/university-domains-list), [CONTRIBUTING](https://github.com/Hipo/university-domains-list/blob/master/CONTRIBUTING.md) dan [LICENSE.txt](https://github.com/Hipo/university-domains-list/blob/master/LICENSE.txt) terbaca pada sumber primer17Des. MIT/copyright Hipo2014–2025 dengan notice dan disclaimer adalah hak repo yang lebih eksplisit daripada badge generik kandidat portal sebelumnya; jangan menyebut repo ini tanpa lisensi. Field domains adalah primary registered domain untuk email, sementara web_pages dapat berupa root URL subdomain. Keduanya bukan inventaris seluruh hostname, label isi terkini atau lisensi konten situs rujukan.

Keputusan: kandidat metadata pool pendidikan untuk penyelidikan cakupan Indonesia saja; belum diakuisisi/dipin commit/hash, belum diverifikasi schema bytes aktual/kelengkapan Indonesia/sourcechain atau label benign/nonjudol independen. Tidak mengambil JSON/API/rows, menjalankan filter, mengunjungi target atau menambahkan domain produksi. MIT bukan label negatif judol/allowlist atau katalog APK+sertifikat; mirror/API/agregator yang sama bukan holdout independen. Perlu review positif-negatif/uncertain/sharedhost/delegasi/defacement, tanggal/provenance, authorizedbytes/hash serta overlap keluarga/upstream sebelum sampling dan pembekuan holdout source/time/family baru sebelum fit. [Riset17Des](development/2026-12-17-research.md).

V1/model/source/split/threshold/evaluation tetap beku private/default-off/advisory, Indonesia7/443 proxy recall positif-only/independentlabels0/480pending/auto-quarantineNO-GO. Tidak ada fit/impor/katalog sertifikat atau aturan baru; software gate bukan ilmiah dan metrik domain bukan validasi app. Kandidat lisensi baru tidak menyelesaikan hak/data/label kandidat lama. Inferensi tetap lokal tanpa cloudkey atau pengiriman browsing ke provider AI.

### Tinjauan 18 Desember 2026

[Dokumentasi data dump ROR](https://ror.readme.io/docs/data-dump), dibaca18Des, menyatakan identifier dan metadata ROR berlisensi CC0 1.0. [Fields schema2.1](https://ror.readme.io/docs/fields) membedakan domains organisasi/FQDN dari links bertipe website/wikipedia dan relasi parent-child. domains mengecualikan www; last_modified adalah perubahan record, bukan review konten website. Hak metadata eksplisit ini bukan lisensi isi situs yang dirujuk, label benign/nonjudol atau bukti family independence. URL terms tidak dapat dibaca alat; bukan bukti404/absen, dan tidak membatalkan observasi lisensi eksplisit pada dokumentasi dump.

Keputusan: kandidat metadata organisasi untuk penyelidikan coverage Indonesia, belum diakuisisi/dipin snapshot/hash atau diverifikasi bytes/schema aktual/coverageIndonesia/provenance per hostname. Tidak mengambil dump/API/rows, mengunjungi target atau menambah domain produksi. Relasi organisasi membantu merencanakan grouping, bukan bukti seluruh hostname/sitefamily independen; parent-child/sharedhost/delegasi/defacement/uncertain dan tanggal observasi tetap perlu review. ROR/Hipo serta pendidikan/government/popularity/reputasi bukan kontrol negatif judol atau allowlist. Bekukan hak/authorizedbytes/schema/unit/time/hash/sourcechain, review positif-negatif independen serta holdout source/time/family baru sebelum fit. [Riset18Des](development/2026-12-18-research.md).

W3C DQV dan PROV-O adalah referensi untuk mencatat kualitas/provenance, bukan sertifikasi dataset atau validasi label. V1/model/source/split/threshold/evaluation tetap beku private/default-off/advisory, Indonesia7/443 proxy positif-only/independentlabels0/480pending/auto-quarantineNO-GO. Tidak ada fit/impor/domainproduksi/katalogsertifikat baru; software gate bukan ilmiah dan metrik domain bukan validasi aplikasi. Kandidat lisensi baru tidak menyelesaikan blocker hak/bytes/label kandidat lama.

### Tinjauan 19 Desember 2026

[Updates ROR](https://ror.readme.io/docs/updates) dan [ROR Metadata Policies](https://github.com/ror-community/ror-updates/wiki/ROR-Metadata-Policies), dibaca19Des, menjelaskan review curator-lead/board/scope/metadata/schema sebelum future batch release; bukan semua request diterima. Policy page bertanggal edit20November2026 membatasi website/domain organisasi dan subunit, termasuk domain kosong ketika web hanya path di host lain; alias dapat historis/current. Aturan kurasi bukan bukti setiap record kini sesuai, hostname benign, Indonesia coverage, independensi keluarga atau lisensi isi target. Calon snapshot perlu mengikat rilis/hash/schema, revisi policy, blank/missing field dan alasan eksklusi; jangan infer domain parent atau memberi label negatif otomatis. Tidak mengambil dump/API/rows/target atau melakukan fit. [Riset19Des](development/2026-12-19-research.md).

Pernyataan CC0 metadata ROR yang dibaca ulang tidak menjadi label nonjudol atau menyelesaikan bytes/provenance/independentreview kandidat lama. V1/model/source/split/threshold/evaluation tetap beku private/default-off/advisory, Indonesia7/443 proxy positif-only/independentlabels0/480pending/auto-quarantineNO-GO. Bekukan authorizedrights/bytes/schema/unit/time/hash/sourcechain dan independentpositive-negative/uncertain/sharedhost/defacement review serta source/time/familyholdout baru sebelumfit. Software gate bukan ilmiah dan metrik domain bukan validasi app/package/certificate.

### Tinjauan 20 Desember 2026

[OpenAlex institutions](https://help.openalex.org/data/institutions/), [getting indexed](https://help.openalex.org/how-to/getting-indexed/) dan [how it is built](https://help.openalex.org/data/how-its-built/) dibaca20Des pada dokumentasi primer: metadata CC0 bukan label konten hostname. Dokumentasi menjelaskan pemetaan institusi ke ROR dan pemuatan ROR harian/inherited hierarchy. Karena itu OpenAlex dan ROR tidak boleh otomatis dihitung sebagai source holdout independen hanya karena penerbit/endpoint berbeda. Tidak mengambil API/rows/dump/target, memverifikasi coverage Indonesia atau mengakuisisi pool. [Riset20Des](development/2026-12-20-research.md).

Jika snapshot kelak diotorisasi, catat asal field, timestamp/release/hash dan chain transformasi; bedakan enrichment bibliografi dari sumber domain institusi dan observasi konten. Hak CC0 metadata bukan lisensi isi situs/benign-nonjudol/allowlist/family independence. ROR/Hipo/OpenAlex belum menjadi label independen. V1/source/model/split/threshold/evaluation tetap beku private/default-off/advisory; Indonesia7/443 proxy positif-only/independentlabels0/480pending/auto-quarantineNO-GO. Eksperimen baru masih memerlukan authorizedrights/bytes/schema/unit/time/hash/sourcechain, review positif-negatif/uncertain/sharedhost/defacement serta holdout source/time/family baru sebelumfit. Tidak ada fit/impor/domainproduksi/katalogsertifikat baru; metrik domain bukan validasi app/package/certificate.

### Tinjauan 21 Desember 2026

[Copyright OSM](https://www.openstreetmap.org/copyright), [Key:website](https://wiki.openstreetmap.org/wiki/Key:website) dan [ODbL1.0](https://opendatacommons.org/licenses/odbl/1-0/) dibaca21Des pada sumber primer. Data peta ODbL1.0 berbeda dari dokumentasi CC BY-SA2.0. website adalah URL map feature, dapat memakai path/subpage/shared brand host/social fallback; banyak fitur tidak berarti hostname/keluarga independen. Tag/category sekolah/rumah sakit/pemerintah atau konvensi no-dead-link bukan label benign/nonjudol/allowlist. [Riset21Des](development/2026-12-21-research.md).

Keputusan: kandidat metadata website regional saja, belum diakuisisi/dipin snapshot/hash, coverageIndonesia/bytes/schema/editprovenance/independentlabels belum diverifikasi. Tidak mengambil extract/Overpass/API/rows/targets atau menyalin koordinat/alamat/kontak/editor identity. Sebelum acquisition/distribution perlu artifact-specific rights/unit/sourcechain dan penilaian Derivative Database/Collective Database/Produced Work, notice/share-alike serta public/internal use yang relevan; tidak menganggap semua model pasti derivative atau semua ekstraksi kecil bebas kewajiban, tidak menyatakan CC0/MIT compatibility/model/APK approved atau pilot privat otomatis internal. Rights baru tidak menyelesaikan blocker kandidat lama.

Eksperimen baru masih memerlukan source/time/familyholdout baru sebelumfit, independentpositive-negative/uncertain/sharedhost/delegasi/defacement review serta overlap OSM/ROR/Hipo/OpenAlex/GRID/Wikidata/import chain. Jangan mengisi parent domain dari nama atau mengubah missing field menjadi negative label. V1/source/model/split/threshold/evaluation tetap beku private/default-off/advisory; Indonesia7/443proxypositif-only/independentlabels0/480pending/auto-quarantineNO-GO. Tidak ada fit/impor/domainproduksi/katalogsertifikat baru; software gate bukan ilmiah dan metrik domain bukan validasi app/package/certificate.

### Tinjauan 22 Desember 2026

[Syarat LEI Data GLEIF](https://www.gleif.org/en/meta/lei-data-terms-of-use/), [Level1](https://www.gleif.org/en/lei-data/access-and-use-lei-data/level-1-data-who-is-who) dan [Level2](https://www.gleif.org/en/lei-data/access-and-use-lei-data/level-2-data-who-owns-whom) ditinjau primer22Des: pernyataan CC0 Access Service data bukan izin melewati offered service/ketentuan akses, endorsement atau warranty akurasi pihak ketiga. Unit Level1 adalah registered entity (nama/alamat), Level2 adalah direct/ultimate accounting parent, bukan current-content hostname, DNS family atau APK+sertifikat. [Riset22Des](development/2026-12-22-research.md) memisahkan hak metadata, unit dan provenance dari label nonjudol.

Keputusan: belum diakuisisi/pin bytes/hash/schema/release; tidak mengambil API/files/rows/target atau menyalin alamat/kontak/parent inventory. Metadata legal entity tidak dipakai sebagai kontrol negatif atau allowlist; accounting relation bukan source/family independence. Perlu artifact rights/authorized bytes/time/hash/sourcechain, evidence hostname yang sesuai, review Indonesia positif-negatif independen termasuk uncertain/sharedhost/delegasi/defacement serta overlap upstream sebelum sampling dan holdout source/time/family baru sebelumfit. CC0 baru tidak menyelesaikan rights/label kandidat lama. V1/source/model/split/threshold/evaluation tetap beku private/default-off/advisory; Indonesia7/443proxypositif-only/independentlabels0/480pending/auto-quarantineNO-GO. Tidak ada fit/impor/domainproduksi/katalogsertifikat baru; software gate bukan ilmiah dan metrik domain bukan validasi app/package/certificate.

## Pemeriksaan 23 Desember 2026 — katalog aplikasi dan signer

[F-Droid APIs](https://f-droid.org/en/docs/All_our_APIs/) membedakan API badge/display dari signed index untuk penggunaan yang memerlukan verifikasi. [Metadata reference](https://f-droid.org/en/docs/Build_Metadata_Reference/) mendefinisikan AllowedAPKSigningKeys sebagai SHA256 sertifikat yang diharapkan, sedangkan field License mendeskripsikan app, bukan otomatis izin seluruh metadata. [Security model](https://f-droid.org/en/docs/Security_Model/) menjelaskan signer F-Droid dan developer dapat berbeda menurut jalur distribusi. Ini kandidat provenance package+certificate, bukan benign-judol label atau app-detector accuracy. [LICENSE repo fdroiddata](https://github.com/f-droid/fdroiddata/blob/master/LICENSE) terbaca AGPLv3 melalui GitHub; direct GitLab hanya Loading dan raw mirror inaccessible pada alat. Hak tiap metadata/index/media/teks upstream dan kompatibilitas penggunaan harus dipastikan, bukan disimpulkan CC0/MIT atau universal dari satu field/repo license.

Belum mengambil index/API/APK/metadata rows, pin snapshot/hash/fingerprint trust anchor, memverifikasi artifact/signature/update lineage/coverage Indonesia atau mengimpor katalog. Jangan gunakan nama paket, keberadaan di store atau satu sertifikat sebagai bukti isi nonjudol atau universal allowlist. Perlu package+version+artifact hash+actual signer+source/time/rights/sourcechain, multi-signer/rotation policy dan review independen kategori yang terpisah dari model domain. Mirror/signer/store berbeda tidak otomatis source/family holdout independen. [Riset23Des](development/2026-12-23-research.md). V1/480pending/independentlabels0/autoquarantineNO-GO tetap; kandidat lama rights/bytes/labels belum diselesaikan.

## Tinjauan 24 Desember 2026 — identitas signer bukan label kategori

[SigningInfo Android](https://developer.android.com/reference/android/content/pm/SigningInfo) dibaca24Des: single-signer history terverifikasi platform berbeda dari beberapa signer serentak yang identitasnya seluruh himpunan sertifikat. History dapat null pada multi-signer; API baru tidak otomatis tersedia pada minSDK29. Ini panduan verifikasi katalog/upgrade kelak, bukan bukti benign judol, lisensi konten, coverage Indonesia atau source-family independence. [Riset24Des](development/2026-12-24-research.md).

Belum mengambil API/APK/index/rows/target, membangun katalog produksi atau mencocokkan instalasi peserta. Kandidat F-Droid23Des tetap belum diakuisisi dan rights metadata/index/media perlu ditetapkan per artifact/field; jangan memakai satu signer/store/name sebagai allowlist atau label manusia. Perlu package+version+artifact hash+source/channel/time+verified signer set/history dan policy rotasi eksplisit. Model domain tidak memvalidasi app/package/certificate. V1/480pending/independentlabels0/NO-GO tetap; holdout source/time/family baru sebelumfit dan review Indonesia positif-negatif/uncertain/sharedhost/defacement tetap wajib.
