# ADR-0006: Saldo sebagai buku kas append-only + jam monotonik

- Status: Diterima
- Tanggal: 2026-12-16

## Konteks
Saldo menit adalah "uang" di aplikasi ini. Bila disimpan sebagai satu angka yang terus ditimpa, bug kecil
(misalnya dua proses menulis bersamaan, atau aplikasi mati di tengah jalan) bisa membuat saldo hilang atau
bertambah sendiri tanpa jejak.

## Keputusan
- Setiap perubahan saldo adalah **baris baru** di tabel buku kas: waktu, jumlah (+/-), alasan, rujukan (unit, sesi).
  Baris lama tidak pernah diubah. Saldo = jumlah semua baris, dibatasi BR-03.
  Analogi: buku tabungan bank, bukan papan tulis yang dihapus-tulis.
- Durasi pemakaian dihitung dengan `SystemClock.elapsedRealtime()` (jam yang tidak bisa dimundurkan pengguna),
  bukan jam dinding. Perubahan jam dinding dicatat (BR-12).

## Akibat
- Riwayat lengkap untuk debug dan untuk layar progres.
- Tabel tumbuh terus; boleh dibuat baris ringkasan berkala bila suatu saat perlu, tanpa menghapus aslinya.
- Penanganan reboot: `elapsedRealtime` kembali ke 0, jadi sesi aktif ditutup saat boot.
