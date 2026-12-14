package com.toko.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Koneksi JDBC ke MySQL + pembuatan database/tabel otomatis. */
public final class Database {

    // ====== SESUAIKAN DENGAN MySQL ANDA (default XAMPP: root / kosong) ======
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String NAME = "toko_kasir";
    private static final String USER = "root";
    private static final String PASS = "";
    // ========================================================================

    private static final String PARAMS =
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    private Database() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://" + HOST + ":" + PORT + "/" + NAME + PARAMS, USER, PASS);
    }

    /** Buat database & tabel jika belum ada, isi data contoh jika produk masih kosong. */
    public static void init() throws SQLException {
        try (Connection c = DriverManager.getConnection(
                "jdbc:mysql://" + HOST + ":" + PORT + "/" + PARAMS, USER, PASS);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + NAME
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS produk ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "kode VARCHAR(20) NOT NULL UNIQUE,"
                    + "nama VARCHAR(100) NOT NULL,"
                    + "harga INT NOT NULL,"
                    + "stok INT NOT NULL) ENGINE=InnoDB");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS pelanggan ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "nama VARCHAR(100) NOT NULL,"
                    + "telepon VARCHAR(20) NULL,"
                    + "alamat VARCHAR(255) NULL) ENGINE=InnoDB");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS transaksi ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "tanggal DATETIME NOT NULL,"
                    + "pelanggan_id INT NULL,"
                    + "total INT NOT NULL,"
                    + "FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id) ON DELETE SET NULL"
                    + ") ENGINE=InnoDB");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS detail_transaksi ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "transaksi_id INT NOT NULL,"
                    + "produk_id INT NOT NULL,"
                    + "nama_produk VARCHAR(100) NOT NULL,"
                    + "harga INT NOT NULL,"
                    + "qty INT NOT NULL,"
                    + "subtotal INT NOT NULL,"
                    + "FOREIGN KEY (transaksi_id) REFERENCES transaksi(id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (produk_id) REFERENCES produk(id) ON DELETE RESTRICT"
                    + ") ENGINE=InnoDB");

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM produk")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.executeUpdate("INSERT INTO produk (kode,nama,harga,stok) VALUES "
                            + "('P001','Beras 5kg',65000,20),"
                            + "('P002','Gula 1kg',16000,30),"
                            + "('P003','Minyak Goreng 2L',38000,15)");
                }
            }
        }
    }
}
