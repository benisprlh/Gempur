# Development Log

## 2 Januari 2027 — feedback persiapan permintaan

Kandidat **0.3.48-alpha.1/code51** menangani hanya RuntimeException sinkron dari existing Toast.makeText(...).show() pada awal remote(work,done). Busy guard/busy=true tetap; catch melakukan busy=false sebelum fixedinfo “Persiapan permintaan belum terkonfirmasi”, lalu return bila info normal, sebelum worker.execute. Normal worker/submission/innercatch/typed401/proof/callback tetap byte-identik. Tidak menambah retry/helper/testmethod/newworker/network atau mengubah selfTest/consent/model. [Laporan](development/2027-01-02.md), [riset](development/2027-01-02-research.md).

## 1 Januari 2027 — feedback kegagalan worker tes lokal

Kandidat **0.3.47-alpha.1/code50** menangani hanya RuntimeException yang keluar dari invokasi ProtectionService.selfTest di worker yang sudah diterima. Catch menjadwalkan SATU recovery UI action; hanya bila action berjalan, busy=false dilakukan sebelum fixedinfo “Hasil tes lokal belum terkonfirmasi”. Normal result callback tetap byte-identik di luar try, outer submission-rejection PR55 tetap. Tidak mengubah selfTest DNS/proof/history/model atau menambah retry/worker replacement/cancel. [Laporan](development/2027-01-01.md), [riset](development/2027-01-01-research.md).

## 31 Desember 2026 — penolakan penjadwalan tes lokal

Kandidat **0.3.46-alpha.1/code49** menangani hanya RejectedExecutionException sinkron pada existing worker.execute tombol “Jalankan tes proteksi aman” di home: busy=false sebelum satu upaya info tetap “Penjadwalan tes lokal belum terkonfirmasi”. Callback accepted selfTest→runOnUiThread→busy=false→normalinfo tetap byte-identik. Tidak menambah retry/worker replacement/cancel/await atau mengubah tes DNS, remote helper PR54, proof/account/history/model. Shared ordinary+private tanpa monitoring/permission baru pada ordinary. [Laporan](development/2026-12-31.md), [riset](development/2026-12-31-research.md).

## 30 Desember 2026 — penolakan worker tidak meninggalkan busy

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

Backlog23Des: actual vault constructor/disable checked-RTE/cleanup false-throw/cold-sameprocess reopt-in/prefs lama/held cleanup, status-after-choice/TTL/repost; publicvoid handledfalse/UI-sync/history-clear abort dan ownership/queuedSTART/account-allowance writers/notifdedup/finaleffects tetap perlu bukti. Signer asli+QAduaHP dan label regional independen tetap gate.

Distribusi build juga dipin ke Gradle8.14.9/checksum resmi untuk pembaruan keamanan; validator dan check-evidence memerlukan log versi exact/fresh/hash-bound. Bootstrap JAR/scripts existing tetap. Full pertama263PASS dengan satu lintwarning versi dipertahankan sebagai riwayat, bukan gate source sesudah upgrade; full final dicatat pada laporan.

## 22 Desember 2026 — upaya feedback kegagalan pengaktifan privat

Kandidat **0.3.37-alpha.1/code40** memperkuat catch pengaktifan privat dari UI dengan dua recovery callback existing: setLocalEnabled(false), lalu info dengan copy tetap konservatif. RuntimeException cleanup tidak lagi melewatkan upaya feedback. Original activation exception tetap ditangani seperti baseline; primary agregator adalah recovery RuntimeException pertama, bukan original activation failure. Try dapat gagal sesudah start berhasil, sehingga bukan proof rollback/off. [Laporan](development/2026-12-22.md).

Backlog22Des: actual activation try failure sebelum/sesudah start, cleanup false/RuntimeException, feedback no-op/throw/Activity lifecycle, original-vs-recovery exception semantics dan delayed render; publicvoid/handledfalse/UI-sync recovery, held cleanup/reoptin/TTL/repost/status-after-choice/ownership/queuedSTART/finaleffects tetap PENDING. Signer asli+QAduaHP dan label regional independen tetap gate.

## 21 Desember 2026 — reopt-in menunggu konfirmasi cleanup lokal

Kandidat **0.3.36-alpha.1/code39** menahan pemulihan consent proses ketika cleanup allowance existing mengembalikan false. endUnresumedSharing tetap menjalankan vault.disable lebih dahulu, lalu memerlukan clearAllowances=true sebelum caller menerbitkan local_enabled=true/token baru/activationCommitted. Copy catch pada cabang restoringConsent kini menyatakan persetujuan belum diaktifkan tanpa klaim data tidak dihapus. Ini bukan rollback, proof server-off atau perbaikan seluruh lifecycle/UI. [Laporan](development/2026-12-21.md).

Backlog21Des: actual reopt-in/coldprocess dengan vaultdisable throw/cleanupfalse-throw/token null/prefs lama true, caller feedback dan startup cleanup yang dapat throw, held cleanup/reoptin/account-allowancewriters/TTL/repost/status-after-choice/ownership/queuedSTART/finaleffects tetap perlu bukti. Signer asli+QAduaHP dan label regional independen tetap gate.

## 20 Desember 2026 — feedback kegagalan tombol penghentian privat

Kandidat **0.3.35-alpha.1/code38** menangani RuntimeException sinkron yang mencapai dua tombol langsung penghentian privat (localToo=true/false) dengan upaya menampilkan pesan tetap yang konservatif. Shared disableAutomaticSharing, lima local attempts, history-clear abort dan tail yang masih dilewatkan saat throw tetap. Ini bukan jaminan dialog terlihat, OS/server-off selesai atau seluruh crash tertangani. [Laporan](development/2026-12-20.md).

Backlog20Des: actual direct-button RTE sebelum/saat/sesudah local attempts, dialog lifecycle/permission/storage failure dan handled false; recovery sync/render sesudah error, history-clear abort, ownership/queuedSTART/account-allowancewriters/notifdedup/finaleffects masih perlu bukti. Signer asli+QAduaHP dan label regional independen tetap gate.

## 19 Desember 2026 — upaya penghentian privat dari UI

Kandidat **0.3.34-alpha.1/code37** memakai runAll existing pada disableAutomaticSharing agar RuntimeException satu fase lokal tidak melewatkan attempt lokal berikutnya. Lima callback tetap berurutan: disableSharing, app allowance clear, domain allowance clear, setLocalEnabled(false) bila localToo, lalu stop bila localToo. Tidak mengubah Boolean false menjadi exception atau menambah binding ownership; pending-pair/render/sync sesudah group tetap dilewatkan saat exception diteruskan. [Laporan](development/2026-12-19.md).

Backlog19Des: gap early RuntimeException melewatkan local shutdown dipersempit, bukan semua UI/error recovery. Pair lookup sebelum helper, handled false dari public void/repository, tail pending/render/sync setelah throw, direct stop error presentation, finalstatus/newchoice, cleanupheld/reoptin/repost/TTL, ownership/queuedSTART/accountallowancewriters/notifdedup/finaleffects tetap perlu bukti. Signer asli+QA2HP dan independent regional labels tetap gate.

## 18 Desember 2026 — hasil cleanup berbagi pada serviceStopped

Kandidat **0.3.33-alpha.1/code36** mempertahankan hasil Boolean penghentian berbagi pada serviceStopped. Caller ini kini memakai disableSharingWithResult existing dan tetap mencoba cancelAlerts sesudah false atau RuntimeException melalui komposisi helper existing. Urutan local-off→sharing→cancel, lock/fence dan API publik void tetap. False bukan rollback atau proof OS/server-off; ownership/queuedSTART/status setelah pilihan baru masih terbuka. [Laporan](development/2026-12-18.md).

Backlog18Des: hasil handled false serviceStopped kini diperhitungkan; setLocalEnabled(false)/caller public void lain masih mengabaikan handled sharing false dan memerlukan review UI sequencing terpadu; actual prefs/vault/allowance/status/cancel failure, held cleanup/reoptin/repost/TTL, finalstatusafterchoice/manualstop-restartownership/queuedSTART/account-allowancewriters/notif-dedup/finaleffects masih PENDING. Signer asli+QA2HP dan label regional independen tetap gate.

## 17 Desember 2026 — upaya stopSelf pada perintah selain START

Kandidat **0.3.32-alpha.1/code35** memakai agregator existing agar RuntimeException pada PrivateMonitoring.stop di cabang pertama onStartCommand tidak melewatkan upaya stopSelf. Cabang tetap mencakup build nonprivat, intent null dan setiap action selain ACTION_START, termasuk ACTION_STOP sah dari tombol/dismiss notifikasi. Dua callback stop→stopSelf mempertahankan urutan dan stopSelf() tanpa startId; START_NOT_STICKY hanya dikembalikan setelah keduanya kembali normal. Bukan perbaikan ownership/queuedSTART atau proof OS/server-off. [Laporan](development/2026-12-17.md).

Backlog17Des: gap stop-RuntimeException melewatkan stopSelf pada cabang non-START kini dipersempit, bukan seluruh lifecycle/ownership. Actual ACTION_STOP/action null-unknown/intent null, stop/stopSelf failure dan handled false, status setelah pilihan baru, cleanupheld/reoptin/repost/TTL, manualstop-restartownership/queuedSTART/account-allowancewriters/notif-dedup/finaleffects masih PENDING. Signer asli+QA2HP dan label regional independen tetap gate.

## 16 Desember 2026 — upaya stopSelf saat izin notifikasi hilang

Kandidat **0.3.31-alpha.1/code34** memastikan RuntimeException pada stop atau penulisan status di permissionLost tidak melewatkan upaya stopSelf. Blok stop→status tetap berurutan, sehingga stop yang melempar tetap melewatkan status; callback stopSelf terpisah tetap dicoba melalui agregator existing. Copy status menyebut penghentian diminta dan pemeriksaan penyimpanan/sinkronisasi. Ini bukan proof queue/grant/OS selesai. [Laporan](development/2026-12-16.md).

Backlog16Des: onStartCommand invalid/null/nonprivate/action branch masih sequential stop→stopSelf dan stop RTE dapat melewatkan stopSelf (di luar patch permissionLost); actual stop/status/stopSelf RuntimeException, handledfalse/statusoverwrite, permission query/finalcheck/statusafternewchoice, ownership/restart/queuedSTART/account-allowancewriters/notif-dedup/finaleffects tetap PENDING. Signer asli+QA2HP dan label regional independen masih gate.


## 15 Desember 2026 — upaya teardown layanan setelah exception

Kandidat **0.3.30-alpha.1/code33** memakai agregator produksi existing agar RuntimeException pada shutdown worker atau cleanup pemilik tidak melewatkan upaya teardown berikutnya di onDestroy. Urutan shutdown worker→serviceStopped pemilik→stopForeground pemilik tetap; snapshot ownership serta finally coordinator/super tidak diubah. Ini upaya callback, bukan bukti seluruh cleanup OS selesai atau revokasi server. [Laporan](development/2026-12-15.md).

Backlog15Des: actual shutdownNow/serviceStopped/stopForeground failures, nonowning teardown, cleanup held/re-opt-in, failure sebelum try/finally dan teardownFinished yang dapat melewatkan super, ownership/restart/queuedSTART/account-allowancewriters/notif-dedup/finalcheckeffects tetap PENDING. Signer asli+QA2HP dan label regional independen masih gate.

## 14 Desember 2026 — upaya cleanup pada caller local-off

Kandidat **0.3.29-alpha.1/code32** memakai helper produksi existing agar RuntimeException local-off pada setLocalEnabled(false) dan serviceStopped tidak melewatkan upaya disableSharing; serviceStopped juga tetap mencoba cancelAlerts setelah RuntimeException sharing. Urutan dan lock caller tetap, tanpa fence/ownership baru. Ini upaya setelah entry, bukan bukti seluruh cleanup OS atau revokasi server selesai. [Laporan](development/2026-12-14.md).

Backlog14Des: actual local-off/sharing/cancel failures, cleanupheld/re-opt-in, onDestroy shutdownNow sebelum entry dan stopForeground sesudah exception, status setelah pilihan baru, ownership/restart/queuedSTART/account-allowancewriters/notif-dedup/finalcheckeffects tetap PENDING. Signer asli+QA2HP dan label regional independen masih gate.

## 13 Desember 2026 — cleanup tetap dicoba setelah fallback gagal

Kandidat **0.3.28-alpha.1/code31** memastikan RuntimeException pada fallback local-off/status setelah vault.disable gagal tidak melewatkan upaya cleanup allowance, setelah helper disableSharing dimasuki. Urutan operasi dan cleanup tetap; exception pertama diteruskan sesudah upaya cleanup. Ini bukan jaminan semua caller mencapai helper, seluruh allowance terhapus, atau durable/server-off proof. [Laporan](development/2026-12-13.md).

Backlog13Des: actual prefs/status/vault/allowance failure dan caller gagal sebelum helper dimasuki, cleanup held/re-opt-in, status setelah pilihan baru, ownership/restart/queuedSTART/account-allowancewriters/notif-dedup/finalcheckeffects tetap PENDING. Signer asli+QA2HP dan review hostname regional independen masih gate.

## 12 Desember 2026 — hasil penyimpanan stop tidak ditimpa sukses

Kandidat **0.3.27-alpha.1/code30** mempertahankan hasil local-off, penghentian grant dan cleanup allowance pada facade stop. False hasil lokal tidak lagi ditimpa status stopped hanya karena disableSharing kembali normal; stopService dan cancellation alert tetap dicoba tanpa short-circuit. Ini hasil operasi lokal, bukan proof OS selesai atau pencabutan server. [Laporan](development/2026-12-12.md).

Backlog12Des: actual false/throw storage, internal status-save failure, status setelah pilihan baru, stopService false, ownership/restart/queuedSTART/account-allowancewriters/notif-dedup/finalcheckeffects tetap PENDING. Signer asli+QA2HP dan label regional independen masih gate.


## 11 Desember 2026 — upaya cancellation per ID notifikasi

Kandidat **0.3.26-alpha.1/code29** memperkuat cancelAlerts privat: ketika NotificationManager tersedia, ketiga ID notifikasi tetap dicoba dalam urutan semula meski salah satu cancel melempar RuntimeException. Helper agregasi yang sama dipakai oleh empat fase stop existing; exception pertama tetap diteruskan setelah upaya tersisa. Ini bukan bukti notifikasi OS terhapus atau penyelesaian seluruh race lifecycle. [Laporan](development/2026-12-11.md).

Backlog11Des: actual NotificationManager failure/lookup-null/status failure, cancellation tertahan+reoptin, manualstop/restartownership/queuedSTART/account-allowancewriters/notif-dedup/finalcheck effects tetap PENDING. Signer asli+QA2HP dan label regional independen masih gate.


## 10 Desember 2026 — upaya stop tetap berjalan setelah exception

Kandidat **0.3.25-alpha.1/code28** memperkuat facade stop privat: empat fase local-off, disable sharing, stopService dan cancelAlerts tetap dicoba dalam urutan semula ketika salah satunya melempar RuntimeException. Kegagalan pertama diteruskan setelah upaya tersisa, tanpa mengklaim seluruh cleanup/OS sukses atau durable server-off. [Laporan](development/2026-12-10.md).

Backlog10Des: actual prefs/vault/framework failure, stopService false/cancel failure, manualstop/restartownership/queuedSTART/account-allowancewriters/finalcheck effects/notif-dedup tetap PENDING. Signer asli+QA2HP dan label regional independen masih gate.


## 9 Desember 2026 — guard konteks dispatch unggah

Kandidat **0.3.24-alpha.1/code27** membawa generasi consent, epoch dan expected watch snapshot tick ke dua pemeriksaan dispatch unggah. Guard grant/worker/local yang ada dipertahankan, lalu helper checked completion mengikat konteks consent dan delapan field akun. Snapshot yang sudah usang saat guard ditolak sebelum POST atau parsing ACK; interval finalcheck-to-POST tetap dapat race dan request in-flight tidak dibatalkan. [Laporan](development/2026-12-09.md).

Backlog9Des: finalcheck-to-POST/in-flight, actual held transport, manualstop/restart/queuedSTART/account-allowancewriters/notif-dedup tetap PENDING. Signer asli+QA2HP dan label regional independen masih gate.


## 8 Desember 2026 — guard konteks dispatch pendamping

Kandidat **0.3.23-alpha.1/code26** membawa generasi consent dan epoch snapshot ke pemeriksaan watch sebelum polling/dispatch notifikasi pendamping. Guard memakai konteks akun lengkap dan menolak snapshot yang sudah usang, termasuk accepted re-opt-in dengan akun/epoch sama. Efek notifikasi tetap di luar context lock; interval setelah guard sampai efek masih dapat race. [Laporan](development/2026-12-08.md).

Backlog8Des: finalcheck-to-notify/markNotified/cooldown, manualstop/restart/queuedSTART/account-allowancewriters dan actual service/heldresponses tetap PENDING. Signer+QA2HP dan label regional independen tetap gate.


## 7 Desember 2026 — kedua store allowance tetap dicoba

Kandidat **0.3.22-alpha.1/code25** memakai helper cleanup produksi yang ada agar exception pada cleanup domain tidak melewatkan upaya cleanup aplikasi. Boolean gagal dan status error dipertahankan; ini bukan transaksi atomik atau jaminan semua cleanup sukses. [Laporan](development/2026-12-07.md).

Backlog7Des: actual store fault domain/app/keduanya, manualstop/restart/queuedSTART/account-allowancewriters/notif-dedup/finalcheck-toeffect masih PENDING. Signer+QA2HP dan label regional independen tetap gate.

## 6 Desember 2026 — status lokal dan antrean terikat konteks

Kandidat **0.3.21-alpha.1/code24** mengikat publikasi local_only dan sharing_ready ke konteks consent/akun/epoch/instance melalui helper yang sudah ada. Status antrean menggambarkan pemeriksaan terakhir, bukan jaminan keadaan langsung. [Laporan](development/2026-12-06.md).

Backlog6Des: QA status snapshot/unknownaccount, manualstop/restart/queuedSTART/finalcheck-toeffect, account-allowancewriters/notif-dedup tetap PENDING. Signer+QA2HP dan dataset regional berlabel independen tetap gate.

## 5 Desember 2026 — cleanup allowance setelah write gagal

Kandidat **0.3.20-alpha.1/code23** menambah upaya cleanup allowance pada kegagalan write yang sudah terikat konteks, dengan fence aktivasi selama efek berjalan di luar lock. Bukan jaminan cleanup OS/storage berhasil atau transaksi crash-atomic. [Laporan](development/2026-12-05.md).

Backlog5Des: QA failedwrite cleanupheld/returnfalse/TTL dan account-allowancewriter interleaving; manualstop/restart/queuedSTART/dispatch/notif/dedup/finalcheck-toeffect masih PENDING. Signer+QA2HP dan label regional independen tetap gate.

## 4 Desember 2026 — penghentian sesi akun belum siap bersyarat

Kandidat **0.3.19-alpha.1/code22** mengikat jalur account_required ke konteks consent/akun/epoch/watch/instance. Respons snapshot lama tidak boleh mengakhiri sesi baru. Bukan penyelesaian seluruh manual stop/lifecycle atau transaksi crash-atomic. [Laporan](development/2026-12-04.md).

Backlog4Des: QA matching-writefailure/allowanceTTL, manualstop/restart/queuedSTART/finalcheck-toeffect/account-allowancewriters/notif-dedup tetap PENDING; lab dua HP+signer dan dataset regional berlabel independen tetap gate. Rincian dan status build pada laporan4Des, bukan klaim seluruh sesi stabil.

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

## 24 November 2026

HTTP401/errorstatus dipertahankan walaupun body diagnostik gagal; reader bounded dan fault-injection unit tests. [Laporan](development/2026-11-24.md).

## 23 November 2026

Diagnostik timing host untuk primitive DNS/model, tidak mengubah runtime APK. [Laporan](development/2026-11-23.md).

## 22 November 2026

Retry inbox temuan terpisah dari dashboard bantuan/koreksi; empat tes unit per varian. [Laporan](development/2026-11-22.md).

## 21 November 2026

Pemulihan consent lokal memutus grant tersimpan sebelum menerbitkan token consent proses baru. [Laporan dan bukti](development/2026-11-21.md).

## 20 November 2026 — integrasi kandidat laporan advisory

Patch 19 November dipulihkan, direview dan diverifikasi ulang untuk publikasi setelah akses GitHub tersedia. [Laporan dan bukti](development/2026-11-20.md).

## 19 November 2026 — validasi tindakan laporan dugaan

Kandidat lokal menolak laporan baru pola nama yang mengklaim pemblokiran. Akses tulis GitHub belum tersedia. [Laporan dan bukti](development/2026-11-19.md).

## 18 November 2026 — preflight lab USB

Operator dapat memeriksa backend loopback dan dua pemetaan ADB reverse sebelum pairing. [Laporan dan bukti](development/2026-11-18.md).

## 17 November 2026 — signing upgrade privat

Pemilik kunci dapat menandatangani salinan APK privat yang telah diverifikasi dan membandingkan sertifikatnya dengan APK yang sudah dipakai. [Laporan dan bukti](development/2026-11-17.md).

## 16 November 2026 — bantuan dan koreksi pendamping

Polling dan tombol muat bantuan/koreksi mengecek dashboard tanpa menunggu inbox deteksi. Permintaan manual tetap muncul pada dashboard ketika mode deteksi backend mati. [Laporan dan bukti](development/2026-11-16.md).

## 15 November 2026 — revokasi setelah restart backend

Tes HTTP dengan SQLite di host membuktikan pencabutan izin tetap berlaku setelah penutupan normal dan pembukaan database yang sama. [Laporan dan bukti](development/2026-11-15.md).

Tindak lanjut memperketat konfirmasi pencabutan di Android. Klien menyimpan penanda ketika respons kosong, versi izin kedaluwarsa atau konfirmasi berasal dari profil yang berbeda. [Perubahan dan bukti kandidat 0.3.5](development/2026-11-15.md#validasi-konfirmasi-pencabutan-di-android).

## 14 November 2026 — backend terisolasi untuk lab USB

Launcher lab menyediakan database baru dan listener loopback untuk akun uji. [Laporan dan bukti](development/2026-11-14.md).


## 13 November 2026 — pemeriksaan sebelum upgrade privat

Pemeriksaan offline menguji kecocokan sertifikat APK lama dengan kandidat. [Laporan dan bukti](development/2026-11-13.md).


## 12 November 2026 — ketahanan notifikasi pendamping

Kandidat 0.3.4 mengelompokkan temuan pendamping dan memisahkan permintaan peserta. [Laporan dan bukti](development/2026-11-12.md).


## 11 November 2026 — antrean penulisan temuan DNS

Kandidat 0.3.3 menjawab DNS sebelum menyimpan temuan privat dan menolak temuan tertunda ketika izin berubah. [Laporan dan bukti](development/2026-11-11.md).


## 10 November 2026 — mengurangi salah intervensi

Kandidat0.3.2 mengubah nama-only suspected menjadi advisory tanpa HOME/NXDOMAIN, mempertahankan aturan eksplisit dan consent. Model V1 tetap beku; bukan peningkatan akurasi. [Laporan dan gate aktual](development/2026-11-10.md).


## 9 November 2026 — AI lokal domain 0.3 dan evaluasi yang dibekukan

AI lokal ditambahkan sebagai classifier karakter n-gram/logistic regression dengan 24.000 fitur dan bobot 627.278 byte, hanya di privateDebug dan default mati. Inferensi tidak memakai API/cloud. Sinyal hanya domain/ml_model/suspected/flagged; tidak memblokir otomatis atau mengklaim menilai isi website/aplikasi. UI menjelaskan skor belum dikalibrasi, pilihan AI terpisah, preview lokal tidak membuka situs, dan backend 0.3 perlu mendukung sinyal AI sebelum sharing domain AI.

Sumber kategori publik, lisensi, commit dan SHA dipin. Data dikelompokkan berdasarkan PSL/domain/family, source holdout disisihkan, vocabulary hanya train, pemilihan C/threshold hanya validation. Bobot/hash dan pilihan dibekukan sebelum final test; tidak ada retuning menggunakan hasil test. Reviewer independen menghitung ulang hasil dengan scorer terpisah.

Final proxy test 16.006: TP 2.552, FP 11, TN 11.992, FN 1.451; precision 99,57%, recall 63,75%, accuracy 90,87%, FPR 0,09164%. Batas atas FPR satu sisi 95% 0,15165% melewati target 0,1%. Holdout Indonesia positif saja: 8/443 ditandai model, atau 7/443 (1,58%) pada simulasi kebijakan acuan. Label independen 0. **Target akurasi tinggi Indonesia belum terpenuhi; auto-quarantine AI NO-GO.** Integritas kode/model lulus; fitur tetap advisory dan opt-in, proteksi aturan sebelumnya terpisah.

Run penuh `20261109T071213341Z-2f647f` PASS: 80 Node + 24 engine + 8 client biasa + 8 client privat = 120 tes software; kedua lint 0 issue, kedua APK terverifikasi, model hanya ada di APK privat dan checksum sesuai. Tambahan: 13 tes protokol Python dan 69 parity vectors Python/Java; bukan angka akurasi. [Bukti build](evidence/2026-11-09-local-ai-build.json), [model card](LOCAL_AI_MODEL_CARD.md), [roadmap data regional](LOCAL_AI_DATA_ROADMAP.md). Tidak ada QA HP/emulator/baterai atau pengajuan Play/hosting publik/API key yang dilakukan.

## 9 November 2026 — kandidat privat 0.2

Pemilik memilih APK uji privat untuk deteksi tambahan, pemblokiran dan laporan otomatis kepada pendamping. Build biasa tetap manual; privateDebug terpisah menggunakan consent lokal dan sharing terpisah, cakupan domain/aplikasi, grant/version/epoch terikat pasangan, serta antrean terenkripsi berbatas waktu. Domain dikenal/pribadi dan dugaan nama dipisahkan. App guard hanya memproses paket aplikasi launcher yang terlihat, dengan Accessibility opsional dan HOME; bukan pembacaan layar atau firewall aplikasi.

Native companion dapat mengambil temuan dan permintaan koreksi sekitar 30 detik lewat layanan yang terlihat; dashboard web memperbarui saat terbuka. Status diterima server, diminta ke OS dan dibaca dibedakan. Izin satu target domain/paket ditinjau pendamping, menunggu 10 menit, berlaku maksimal 30 menit setelah cooldown, dan diterapkan peserta. Stop lokal menyimpan pending pencabutan server secara durable; tidak mengklaim server sudah mencabut ketika offline.

Review menemukan dan memperbaiki race origin/token, callback Activity lama, vault lintas instance, pengaktifan terlambat setelah revoke, notifikasi setelah izin berubah, pending server-off dan salah ack pada profil berbeda. Tidak ada QUERY_ALL_PACKAGES, penonaktifan lint, anti-uninstall atau upload seluruh histori/inventaris. Source scanner/resource privat dipisahkan dari stub build biasa.

Run final `20261109T044031466Z-7b1096`: full PASS, 70 Node + 16 engine + 7 client biasa + 7 client privat = 100 tes; lint keduanya 0 issue. APK biasa/privat, AAB biasa unsigned dan instrumentation APK berhasil dibuat; kedua APK diverifikasi. Evidence diperiksa ulang dan pengemas ZIP berhasil. [Bukti kandidat](evidence/2026-11-09-private-build.json), [panduan dua HP](PRIVATE_TEST_GUIDE.md). Uji emulator/HP, notifikasi dua HP, aksesibilitas nyata, baterai dan latency DNS tetap belum terbukti. Tidak ada hosting publik, signing produksi atau pengajuan Play.

## 2026-11-09 — Bootstrap alpha

### Tujuan

Menyiapkan implementasi Android, companion API/dashboard, fondasi pengujian, dan rencana rilis dengan klaim yang sesuai kemampuan nyata.

### Riset yang memengaruhi keputusan

- Target app baru Google Play saat ini adalah API 36. Build direncanakan memakai AGP 8.10.1, Gradle 8.11.1, dan JDK 17; kompatibilitas AGP 8.10 dengan API 36 dikonfirmasi dari dokumentasi Android.
- Akun personal baru tertentu memerlukan closed testing 12 tester selama 14 hari berturut-turut. Tanggal produksi harus mengikuti opt-in aktual dan review Google.
- DNS-only VPN memiliki cakupan terbatas. Always-on/lockdown tidak dijanjikan untuk mesin awal karena non-DNS traffic tidak dirutekan penuh ke tunnel.
- Consent dewasa tidak otomatis mengesahkan remote activity monitoring di Google Play. Baseline produk tetap proteksi lokal dan tindakan berbagi yang dipicu peserta.
- Check-in perilaku dan dukungan terkait kecanduan perlu dievaluasi pada Health apps declaration; tidak cukup menganggap aplikasi hanya utility tanpa melihat fungsi aktual.

### Perubahan

- Workflow CI server + Android ditambahkan, termasuk artifact debug APK, unsigned release AAB, checksum dan laporan.
- Rencana rilis bersyarat, requirement traceability, panduan privasi/deklarasi Play, template bug/PR, dan aturan pengembangan berkelanjutan ditambahkan.
- Implementasi, integrasi, dan hasil pengujian kode dicatat oleh pengembang pada bagian berikut setelah benar-benar dijalankan.

### Validasi aktual

Belum ada hasil build/perangkat yang dicatat oleh dokumen bootstrap ini. Isi bagian ini dengan command, exit status, jumlah tes, commit, dan link CI; jangan menganggap status ini sebagai hasil gagal atau sukses.

### Blocker yang diketahui

- Belum ada bukti uji HP nyata, verifikasi Play Console, signing produksi, URL privasi/penghapusan publik, atau hosting backend produksi.
- Daftar domain dan cakupan browser memerlukan perluasan berdasarkan sumber yang sah dan hasil uji.
- Checklist lengkap berada di [Release readiness](RELEASE_READINESS.md).


## 9 November 2026 — hasil akhir fondasi

Lihat [laporan harian](development/2026-11-09.md) dan [bukti build](evidence/2026-11-09-local-build.json). Android source dan build lokal lulus; APK debug serta AAB unsigned tersedia. GitHub Actions belum dapat memulai job karena billing lock. PR #1 tetap terbuka. Tidak ada klaim emulator/HP/Play approval.

## 9 November 2026 — penggantian Actions atas pilihan pemilik

Pemilik memilih build mandiri karena verifikasi pembayaran GitHub gagal. Kedua workflow Actions dihentikan; status gagal historis tetap dipertahankan. `tools/verify.mjs` sekarang menjalankan gate penuh, mencatat source fingerprint, log/report hash, freshness dan checksum artifact. Quick menghasilkan PARTIAL, bukan gate merge. `tools/package-build.py` hanya mengemas bukti full PASS yang masih valid.

Run penuh `20261109T033847522Z-6382b1` PASS: 44 tes Node, 8 engine, 3 client Android, lint 0 issue, APK debug terverifikasi, AAB unsigned serta instrumentation APK terkompilasi. Source sebelum/sesudah sama dan `--check-evidence` PASS. Review independen selesai; redaksi secret pada JVM options diperbaiki beserta regresinya. Tes reset mensyaratkan emulator terisolasi dan opt-in disposable-data sebelum mengakses data sintetis. [Bukti kandidat](evidence/2026-11-09-standalone-build.json).

Tidak ada uji emulator/HP atau signing produksi pada run ini. Semua gate perangkat dan Play tetap berlaku. Pengembangan harian memakai jalur mandiri; pemulihan billing bukan dependency build.

Backlog24Des: actual local-off true/false/RTE × handled sharing/allowance true/false/RTE, first/suppressed identity, startup recovery feedback dan shared five-phase callback5 stop, history-clear abort/tail sync skipped; status-after-choice/ownership/queuedSTART/account-allowance writers/notifdedup/finaleffects tetap perlu QA. Signer asli+QAduaHP, DNS/baterai/aksesibilitas dan label regional independen tetap gate.

## Backlog terikat bukti — 25 Desember 2026

Prioritas berikut: actual stop/app-clear failures+empat caller abort/pending-revocation recovery tanpa menghapus proof; publicvoid handledfalse/status priority/UI-sync; account allowance writers/held cleanup reoptin/repost TTL/manualstop-restart ownership/queuedSTART/notif dedup/final-effect fence. Siapkan lab dua HP heldHTTP/POST/ACK/proof/coldprocess/AtomicFile faults/permissions/slowI/O/DoH-DoT/directIP/TCPDNS/IPv6/secondVPN/ANR/battery/TalkBack. Regional accuracy menunggu authorized bytes/rights/sourcechain dan independent positive-negative labels+new holdouts; jangan aktifkan480 kandidat. Java/Gradle9 deprecation tetap perlu inventory warning-mode-all terpisah, bukan diasumsikan semua advisory relevan.

Backlog26Des: actualerrorcard stop/fixedinfo failure+normal-info outsidecatch/lifecycle/rotationBack/TalkBackfontbesar; publicvoidhandledfalse/UI-sync/statuspriority; ownershipmanualstoprestart/queuedSTART/accountallowancewriters/heldcleanup-reoptin/repostTTL/notifdedup/finaleffects. Regional authorizedrightsbytes/independentpositive-negative labels+newholdoutsbeforefit tetap gate; Java/Gradle9deprecations perlu inventory terpisah.

Backlog27Des: actual dua dialog sentinel/no-op/throw/lifecycle dan abort cleanup/account flow, rawmessage UI callbacks lain+async; publicvoidhandledfalse/UI-sync/statuspriority, pendingRevocation-DELETE-clearRemote tails/heldcleanup-reoptin/accountwriters/TTL/repost/ownership/queuedSTART/notifdedup/finaleffects. Regional rightsbytes/independentpositive-negative labels+newholdouts sebelumfit dan QAduaHP/DNS/battery/accessibility tetap gate.

Backlog28Des: actual3catch sentinel/lifecycle/partialpostprocessing; generic remote/work error path+otherrawdialogs, publicvoidhandledfalse/statuspriority/UI-sync/pendingRevocation tails/heldcleanup-reoptin/writers/TTL/repost/manualstoprestartownership/queuedSTART/notifdedup/finaleffects. Lab2HP heldHTTP/POST/ACK/proof/AtomicFilefaultcoldprocess/permissions/slowIO/DoHDoT/directIP/TCPDNS/IPv6/secondVPN/batterylockI/OANR/TalkBack/fontbesar pending. Regional rightsbytes/independentpositive-negative/newholdoutsbeforefit; V1frozen/labels0/NO-GO.

Backlog29Des: actual genericremote non401 null/non-null/sentinel/work/scheduling failures, preserved401/queuedDone outsidecatch/execute rejection/dialoglifecycle; otherraw UI callbacks/field errors remain. Consent/queue/ownership/writers/TTL/repost/status/finaleffect races, deviceDNS/battery/ANR/accessibility, regional rightsbytes/independentlabels/newholdouts remain separate gates.

Backlog30Des: actualremote executor rejection/busyreset/fixedinfo no-op-throw/lifecycle serta accepted/queuedDone/Toastfailure/selftestsubmission lain; rawprompt-field errors/otherUIcallbacks, publicvoidhandledfalse/UI-sync/statuspriority/pendingRevocationtails/heldcleanup-reoptin/accountwriters/TTL/repost/ownership/queuedSTART/notifdedup/finaleffects. Regional authorizedrightsbytes/independentIndonesia positive-negativeuncertain labels/newholdoutsBEFOREfit; QAduaHP/DNS/battery/ANR/TalkBack/fontbesar dan originalsigner/HTTPSoperator tetap gate.

Backlog31Des: actual selftest submission rejection/busyreset/fixedinfo sentinel/no-op-throw/lifecycle; acceptedquery/work/scheduling/queuedUI errors, remoteToast/otherraw UI-field paths. Publicvoidhandledfalse/UI-sync/statuspriority/pendingRevocationtails/heldcleanup-reoptin/accountwriters/TTL/repost/ownership/queuedSTART/notifdedup/finaleffects. Regional authorizedrightsbytes/independentIndonesia positive-negativeuncertain/newholdoutsBEFOREfit; QAduaHP/DNS/battery/ANR/TalkBack/fontbesar/signerasli/HTTPSoperator remain.

Backlog2Jan: actualToastmake/show RTE/partialframeworkeffects/busyawaltrue/false/info no-op-throw/normalworker401/rotationBack/TalkBackfontbesar; queuedUI/postingfailure/otherrawfield/consentqueue-writers-TTL-repost/ownership-finaleffects serta rightsbytes/independentlabels/newholdouts/DNS-battery-ANR/QAduaHP masihgate.
