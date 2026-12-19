# SPEC TilawaTime v1

Aturan main (BR = *business rule*) dan larangan (L) yang harus dipatuhi kode.
Setiap aturan punya **kriteria uji**: kalimat yang bisa langsung diubah menjadi test.
Test merujuk nomornya (mis. `br03...` di nama fungsi test). Nomor tidak pernah dipakai ulang; aturan yang dihapus ditandai *dicabut*.

Status: **v1, disepakati 2026-12-16.** Bagian bertanda *usulan* belum diputuskan. Perubahan aturan = ubah file ini lewat PR + catat alasannya.

## Istilah
- **Halaman**: salah satu dari 604 halaman mushaf Madinah. Batas halaman mengikuti metadata Tanzil (ADR-0013).
- **Unit**: sepertiga halaman menurut jumlah kata, selalu berakhir di akhir ayat (rumus di ADR-0013). Satuan terkecil yang memberi menit.
- **Saldo**: menit waktu layar yang boleh dipakai untuk aplikasi yang diblokir.
- **Aplikasi diblokir**: aplikasi yang dipilih pengguna untuk dikunci saat saldo habis.
- **Penanda tilawah**: unit berikutnya yang harus dibaca dengan suara.
- **Mode tanpa suara**: alternatif bila pengguna tidak bisa membaca bersuara (isi: dzikir; terjemahan menyusul).

## Aturan main

| No. | Aturan | Kriteria uji |
|---|---|---|
| BR-01 | Setiap halaman mushaf Madinah (604 halaman, batas menurut metadata Tanzil) dibagi menjadi paling banyak 3 unit menurut jumlah kata. Unit selalu berakhir di akhir ayat; ayat tidak dipecah. Bawaan 10 menit per unit. | Menyelesaikan 1 unit dengan pengaturan bawaan menambah saldo tepat 10 menit. Tiap halaman punya 1 sampai 3 unit; halaman dengan kurang dari 3 ayat punya unit sebanyak ayatnya. Unit berurutan tanpa celah dan tanpa tumpang tindih di 604 halaman. Tiap unit berakhir di akhir ayat. |
| BR-02 | Pengguna boleh mengatur 5 sampai 15 menit per unit. Perubahan berlaku mulai pukul 00.00 hari berikutnya (waktu lokal). | Mengubah ke 15 menit hari ini: unit hari ini tetap 10 menit, unit besok 15 menit. Nilai di luar 5..15 ditolak. |
| BR-03 | Saldo maksimal 120 menit. Kelebihan tidak disimpan. | Saldo 115 + unit 10 menit = 120, bukan 125. |
| BR-04 | Unit dihitung selesai bila minimal 80% ayat di unit itu terverifikasi. *(Ambang diputuskan ulang dari hasil uji mini M0.)* | Unit berisi 5 ayat, 4 terverifikasi = selesai; 3 terverifikasi = belum. |
| BR-05 | Membaca ulang unit yang sama dalam 24 jam tidak menambah menit. Selisih diukur dengan jam monotonik; hanya bila HP restart sejak bacaan sebelumnya (jam monotonik kembali ke 0), selisih diukur dengan jam dinding (F-002). | Unit X selesai pukul 08.00; dibaca lagi pukul 20.00 = +0 menit; dibaca lagi besok 08.01 = menit bertambah. |
| BR-06 | Bacaan bersuara wajib berurutan dari penanda tilawah. | Membaca unit selain unit di penanda tidak menambah menit. |
| BR-07 | Saldo hanya berkurang saat aplikasi diblokir sedang tampil di layar. Peringatan muncul 1 menit sebelum saldo habis. | Aplikasi diblokir di latar belakang atau layar mati: saldo tetap. Saldo 1 menit tersisa: peringatan tampil sekali. |
| BR-08 | Jeda darurat selalu tersedia, tanpa batas. Hitung mundur sebelum jeda aktif: 30 detik untuk pemakaian pertama hari itu, lalu dua kali lipat tiap pemakaian berikutnya (30 d, 1 m, 2 m, 4 m, ...). Hitungan kembali ke awal pukul 00.00. Setelah hitung mundur selesai, jeda berlaku 5 menit; sesudahnya pencegat muncul lagi dan hitung mundur berikutnya berlaku. Setiap pemakaian dicatat. | Pemakaian ke-3 di hari yang sama menunggu 2 menit. Besoknya kembali 30 detik. Jeda aktif pukul 10.00: aplikasi bisa dipakai sampai 10.05, lalu pencegat muncul lagi. Memundurkan jam HP tidak memperpanjang jeda. |
| BR-09 | Telepon, SMS, Pengaturan HP, dan aplikasi peluncur (layar utama) bawaan tidak pernah bisa diblokir. | Aplikasi tersebut tidak muncul (atau tidak bisa dicentang) di daftar pilihan blokir. |
| BR-10 | Mode tanpa suara memberi setengah dari menit bacaan bersuara, dan unit baru dihitung setelah waktu minimal di layar: 30 detik per unit. | Pengaturan 10 menit/unit: satu unit mode tanpa suara = +5 menit. Selesai kurang dari 30 detik = +0. |
| BR-11 | Penanda tilawah dan penanda mode tanpa suara terpisah. Kembali ke mode suara melanjutkan penanda tilawah. | Membaca di mode tanpa suara tidak menggeser penanda tilawah. |
| BR-12 | Durasi dihitung dengan jam monotonik perangkat (`elapsedRealtime`), bukan jam dinding. Perubahan jam/zona waktu dicatat. | Memundurkan jam HP 1 jam tidak mengembalikan saldo yang sudah terpakai dan tidak membuka ulang BR-05. |
| BR-13 | Klon aplikasi (*dual apps*/*app clone*) dari aplikasi yang diblokir ikut diblokir. | Klon Instagram di profil kedua terkunci saat saldo habis. |
| BR-14 | Bila izin penting dicabut atau layanan penjaga mati, tampilkan notifikasi "Perlindungan nonaktif" dan catat kejadiannya. | Mencabut Usage Access atau izin overlay memunculkan notifikasi dalam 1 menit. Layanan yang dimatikan sistem diketahui secepatnya, paling lambat ±15 menit (batas Android untuk pemeriksa berkala). |
| BR-15 | Saat onboarding, uji baca unit pertama yang lulus langsung memberi menit 1 unit. Uji baca boleh dilewati; saldo awal tanpa uji baca = 0. | Uji baca lulus: saldo = nilai 1 unit. Uji baca dilewati: saldo = 0 dan aplikasi yang dikunci langsung terkunci. |
| BR-16 | Setiap perubahan saldo dicatat sebagai baris baru di buku kas (masuk/keluar + alasan). Saldo = jumlah seluruh baris. | Tidak ada operasi yang mengubah atau menghapus baris buku kas lama (kecuali "Hapus semua data saya"). |
| BR-17 | Streak bertambah bila pengguna menyelesaikan minimal 1 unit (suara atau tanpa suara) dalam satu hari kalender lokal. | Hari tanpa unit selesai memutus streak. |
| BR-18 | Pengaturan menyediakan "Cabut izin analitik" dan "Hapus semua data saya". Hapus data menghapus seluruh database lokal setelah konfirmasi. | Setelah hapus data, aplikasi kembali ke onboarding. |
| BR-19 | Analitik anonim dan laporan crash hanya aktif bila pengguna menyetujuinya (opt-in) saat onboarding atau di Pengaturan. | Pengguna yang tidak setuju: tidak ada permintaan jaringan ke Aptabase/Sentry. |
| BR-20 | Aplikasi menampilkan sumber teks mushaf dan status tashih, serta tombol "Laporkan kesalahan teks". | Halaman Tentang memuat sumber + status; tombol lapor membuka formulir/email. |
| BR-21 | Ta'awudz dan basmalah yang dibaca sebelum ayat bersifat opsional: tidak menambah dan tidak mengurangi penilaian. Basmalah yang memang merupakan ayat (Al-Fatihah ayat 1) tetap wajib dibaca. | Ayat yang sama dibaca dengan dan tanpa ta'awudz/basmalah di awal menghasilkan keputusan yang sama. Al-Fatihah ayat 1 tidak terverifikasi bila basmalahnya tidak dibaca. |
| BR-22 | Khatam: saat unit terakhir mushaf selesai dibaca dengan suara, tampil layar apresiasi lebih dulu; setelah layar ditutup, penanda tilawah kembali ke unit pertama. Mode tanpa suara tidak pernah khatam. | Unit terakhir selesai (bersuara): hasil `khatam` benar dan penanda tilawah = unit 1. Unit selain yang terakhir: penanda = unit berikutnya. |
| BR-23 | Lencana bertingkat dihitung ulang dari buku kas (tidak disimpan di tabel sendiri, jadi ikut hilang saat "Hapus semua data saya", BR-18). Streak 3, 7, 30, 100 hari = streak terpanjang yang pernah dicapai, dari bacaan bersuara maupun tanpa suara (BR-17); sekali tercapai tidak hilang. Juz 1, 5, 10, 20 = jumlah juz yang seluruh unitnya (semua unit yang memuat ayat juz itu) pernah selesai dengan suara. Khatam = pernah menyelesaikan unit terakhir dengan suara (BR-22). Juz dan khatam tidak pernah datang dari mode tanpa suara. | Streak terpanjang 7 lalu putus: lencana streak 3 dan 7 tetap ada, 30 belum. Satu juz selesai hanya dengan unit tanpa suara: lencana juz belum ada. Satu juz selesai bersuara: lencana juz 1 ada, juz 5 belum. Unit terakhir selesai bersuara: lencana khatam ada. Lencana baru = lencana yang ada sesudah tetapi belum ada sebelum buku kas bertambah. |

## Larangan

| No. | Larangan | Kriteria uji / cara cek |
|---|---|---|
| L-01 | Alasan memakai mode tanpa suara tidak boleh ditanyakan atau dicatat. | Tidak ada kolom/kejadian analitik berisi alasan. |
| L-02 | Mode tanpa suara tidak menampilkan teks Arab Al-Qur'an. | Layar mode tanpa suara tidak memuat komponen teks mushaf. |
| L-03 | Suara tidak boleh disimpan ke file atau dikirim keluar HP. | Tidak ada penulisan file audio; perekam hanya menulis ke buffer memori. |
| L-04 | Aplikasi hanya boleh menghubungi Aptabase dan Sentry, itu pun setelah opt-in (BR-19). | Daftar host di konfigurasi keamanan jaringan hanya berisi dua layanan itu. |
| L-05 | Dilarang memakai AccessibilityService dan izin `QUERY_ALL_PACKAGES`. | CI memeriksa manifest gabungan tidak memuat keduanya. |
| L-06 | Dilarang migrasi database yang menghapus data (`fallbackToDestructiveMigration`). | Setiap versi skema punya test migrasi. |
| L-07 | Teks Al-Qur'an hanya boleh berasal dari data sumber yang dibundel. Tidak diketik ulang, diubah, dipotong di tengah kata, atau dihasilkan AI. | CI membandingkan setiap kata yang ditampilkan dengan data sumber (checksum + pembanding kata). |
| L-08 | Aplikasi tidak mencegah pengguna meng-uninstall dirinya. | Tidak memakai Device Admin atau trik serupa. |

## Batas v1 (tidak dikerjakan)
Akun dan cadangan progres, koreksi tajwid, iOS, mode remaja + izin orang tua, leaderboard/teman, murattal.
