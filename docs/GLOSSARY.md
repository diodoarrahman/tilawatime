# Kamus istilah

Istilah teknis yang sering muncul di repo ini, dengan bahasa sehari-hari.

| Istilah | Arti singkat | Analogi |
|---|---|---|
| ADR | Catatan satu keputusan teknis beserta alasannya | Notulen rapat |
| Append-only | Data hanya boleh ditambah, tidak diubah/dihapus | Buku tabungan bank |
| ASR | *Automatic Speech Recognition*, mengubah suara jadi teks | Juru ketik yang mendengar |
| Bagian | Nama unit di layar pengguna: sepertiga halaman mushaf menurut jumlah kata, selalu berakhir di akhir ayat (BR-01) | Satu bab pendek dalam buku |
| CI | Robot yang otomatis build + test setiap push/PR | Satpam yang memeriksa setiap paket masuk |
| Clean Architecture | Kode dibagi lapis (tampilan, aturan, data); lapis aturan tidak tahu soal layar | Dapur restoran terpisah dari ruang makan |
| Compose | Cara membuat layar dengan fungsi Kotlin | Lego: layar disusun dari balok kecil |
| Conventional commits | Format pesan commit: `jenis(bagian): ringkasan` | Label di map arsip |
| Coroutines | Cara Kotlin menjalankan pekerjaan lama tanpa membekukan layar | Pelayan yang mencatat pesanan lalu melayani meja lain |
| CTC | Cara model AI menyejajarkan suara dengan huruf tanpa tahu posisi pastinya | Mencocokkan lirik dengan lagu |
| DAO | Kelas yang berisi perintah baca/tulis ke satu tabel database | Petugas arsip yang boleh menaruh dan mengambil |
| detekt | Pemeriksa kualitas kode Kotlin (kode terlalu rumit, angka ajaib, dll.) | Editor naskah |
| DI manual | Objek penting dibuat di satu tempat lalu dibagikan, tanpa library | Satu meteran listrik untuk seluruh rumah |
| elapsedRealtime | Jam internal Android sejak HP menyala, tidak bisa diubah pengguna | Stopwatch yang terkunci |
| Entity | Bentuk satu baris di tabel database, ditulis sebagai kelas Kotlin | Formulir kosong untuk satu lembar arsip |
| Font variabel | Satu berkas huruf yang ketebalannya bisa diatur | Satu keran dengan pengatur besar-kecil aliran |
| Foreground Service | Proses latar yang wajib menampilkan notifikasi agar tidak dimatikan sistem | Penjaga yang memakai rompi terang |
| Gradle | Alat yang membangun aplikasi dari kode | Mandor proyek |
| Haze | Library efek kaca buram di belakang elemen | Kaca es di depan pemandangan |
| Inference | Memakai model AI yang sudah jadi untuk menebak | Koki memasak dari resep jadi |
| Jarak edit (Levenshtein) | Jumlah sisip, hapus, ganti huruf paling sedikit untuk mengubah satu kata menjadi kata lain | Berapa kali harus mengoreksi salah ketik |
| Kerangka huruf | Teks Arab tanpa harakat, tanpa alif, dengan variasi hamzah disatukan, supaya ejaan model dan mushaf bisa dibandingkan | Tulisan tanpa titik-koma, tinggal tulang hurufnya |
| KMP | Kotlin Multiplatform, satu kode Kotlin untuk Android dan iOS | Satu resep, dua dapur |
| Koin | Penyambung bagian aplikasi (*dependency injection*) | Resepsionis yang mengantar tamu ke ruangan tepat |
| Kontrak / antarmuka | Daftar fungsi yang harus ada, tanpa isinya; pemakai dan pengisi bekerja terpisah | Bentuk colokan listrik |
| Penyejajaran kata | Memasangkan kata yang didengar dengan kata ayat sambil menjaga urutan, mengabaikan kata berlebih | Mencocokkan dua dokumen baris demi baris |
| Verifikator / pemeriksa bacaan | Bagian yang memutuskan apakah pengguna benar-benar membaca unit yang diminta | Guru yang mendengarkan murid |
| Colokan (kontrak) | Bentuk sambungan yang ditetapkan lebih dulu agar dua bagian bisa dibuat terpisah | Bentuk stopkontak |
| VAD | Pendeteksi bagian suara vs hening, dipakai untuk memotong rekaman di jeda napas | Penjaga yang tahu kapan orang berhenti bicara |
| KSP | Mesin yang menulis kode membosankan (mis. milik Room) saat build | Mesin fotokopi |
| ktlint | Pemeriksa dan perapi gaya penulisan kode | Aturan ejaan |
| Migrasi | Langkah mengubah struktur database tanpa menghilangkan isinya | Pindah rumah tanpa membuang barang |
| ONNX | Format file model AI yang bisa dijalankan di banyak mesin | Format PDF untuk model |
| Overlay | Tampilan yang muncul di atas aplikasi lain | Tirai yang diturunkan |
| PR | *Pull request*, usulan perubahan yang ditinjau sebelum masuk `main` | Surat pengajuan yang perlu tanda tangan |
| Renovate | Robot yang membuka PR saat ada versi baru paket | Pengingat servis kendaraan |
| Room | Database SQLite resmi Android | Lemari arsip berlabel |
| Rute bertipe | Alamat layar berupa objek Kotlin, bukan teks | Alamat rumah bernomor, bukan "rumah yang biru" |
| sherpa-onnx | Mesin untuk menjalankan model suara ONNX di HP | Pemutar untuk file model |
| StateFlow | Aliran data keadaan layar yang selalu punya nilai terbaru | Papan skor yang diperbarui langsung |
| Trunk-based | Semua kerja cepat kembali ke satu cabang utama | Satu jalan utama, gang-gang pendek |
| Usage Access | Izin Android untuk melihat aplikasi apa yang sedang dipakai | Buku tamu pintu masuk |
| WER / CER | Persentase kata / huruf yang salah dikenali model | Nilai salah ketik |
