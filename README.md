# Toko Kasir Sederhana — Java Swing + MySQL (MVC), Apache NetBeans

## Cara menjalankan
1. Nyalakan **MySQL** (XAMPP Control Panel -> Start pada MySQL).
2. Ekstrak zip ini.
3. NetBeans: **File > Open Project...** -> pilih folder `TokoKasirNB` (ikon proyek Maven).
4. Tunggu NetBeans mengunduh driver MySQL otomatis (butuh internet, hanya sekali).
5. Jika password MySQL tidak kosong, ubah `src/main/java/com/toko/config/Database.java`.
6. Klik kanan proyek -> **Run** (atau tekan F6). Database `toko_kasir` + tabel dibuat otomatis.

## Struktur MVC (package com.toko)
- model/       : entitas (Produk, Pelanggan, Transaksi, DetailTransaksi) + DAO (SQL/JDBC)
- view/        : tampilan Swing (MainFrame, KasirPanel, ProdukPanel, PelangganPanel, RiwayatPanel)
- controller/  : validasi & logika (ProdukController, PelangganController, KasirController, TransaksiController)
- config/      : koneksi database
- Main.java    : titik masuk
