# ADR-0015: Layar pencegat sebagai jendela overlay, bukan Activity

- Status: Diterima (Diodo, 2026-12-18); teks layar final dikunci di M8
- Tanggal: 2026-12-18

## Konteks
ADR-0003 membuka dua cara menutup aplikasi yang diblokir: overlay (`SYSTEM_ALERT_WINDOW`) atau Activity penuh.
Pembatas utama: sejak Android 10, layanan latar tidak boleh membuka Activity begitu saja ("background activity
launch"). Pengecualian lewat full-screen intent dibatasi Android 14 untuk aplikasi telepon/alarm.

## Keputusan
Memakai **jendela overlay** (`TYPE_APPLICATION_OVERLAY`) berisi tampilan Compose, ditempel oleh `PenjagaService`.
- Perlu izin "Tampil di atas aplikasi lain"; dicek bersama Usage Access (BR-14 bila dicabut).
- Isi layar (`PencegatScreen`) ada di `composeApp` dan tidak tahu apa pun tentang Android.
- Tombol "Baca sekarang" membuka tab Mushaf lewat Intent ke `MainActivity` selagi overlay masih terlihat
  (jendela yang terlihat adalah syarat Android untuk mengizinkan membuka Activity), lalu overlay dilepas.
- Overlay tidak mengambil fokus, jadi tombol Back tetap menuju aplikasi di bawahnya; overlay dilepas otomatis
  begitu aplikasi yang diblokir tidak lagi tampil (mis. pengguna menekan Home).

## Alternatif yang ditimbang
- **Activity penuh**: tampilan lebih mudah, tetapi dibatasi pembukaan dari latar belakang; hasil bervariasi antar
  merek HP dan versi Android.

## Akibat
- Izin overlay adalah izin "khusus" yang harus dinyalakan pengguna sendiri di Pengaturan; onboarding M7 memandunya.
- Google Play meminta justifikasi untuk `SYSTEM_ALERT_WINDOW` (Data Safety / deklarasi). Masuk daftar PERLU-DIODO.
- Compose di luar Activity butuh "pemilik siklus hidup" buatan sendiri (`PemilikSiklusOverlay`); sedikit kode ekstra.
