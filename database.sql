-- OPSIONAL: aplikasi sudah membuat database & tabel otomatis saat pertama dijalankan.
-- File ini hanya dokumentasi skema (ERD) untuk laporan.
CREATE DATABASE IF NOT EXISTS toko_kasir CHARACTER SET utf8mb4;
USE toko_kasir;
CREATE TABLE produk (
  id INT AUTO_INCREMENT PRIMARY KEY, kode VARCHAR(20) NOT NULL UNIQUE,
  nama VARCHAR(100) NOT NULL, harga INT NOT NULL, stok INT NOT NULL);
CREATE TABLE pelanggan (
  id INT AUTO_INCREMENT PRIMARY KEY, nama VARCHAR(100) NOT NULL,
  telepon VARCHAR(20), alamat VARCHAR(255));
CREATE TABLE transaksi (
  id INT AUTO_INCREMENT PRIMARY KEY, tanggal DATETIME NOT NULL,
  pelanggan_id INT NULL, total INT NOT NULL,
  FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id) ON DELETE SET NULL);
CREATE TABLE detail_transaksi (
  id INT AUTO_INCREMENT PRIMARY KEY, transaksi_id INT NOT NULL, produk_id INT NOT NULL,
  nama_produk VARCHAR(100) NOT NULL, harga INT NOT NULL, qty INT NOT NULL, subtotal INT NOT NULL,
  FOREIGN KEY (transaksi_id) REFERENCES transaksi(id) ON DELETE CASCADE,
  FOREIGN KEY (produk_id) REFERENCES produk(id) ON DELETE RESTRICT);
