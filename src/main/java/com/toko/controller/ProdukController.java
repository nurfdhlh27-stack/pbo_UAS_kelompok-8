package com.toko.controller;

import com.toko.model.Produk;
import com.toko.model.ProdukDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/** CONTROLLER Produk: validasi input, lalu memanggil Model (DAO). */
public class ProdukController {
    private final ProdukDAO dao = new ProdukDAO();

    public List<Produk> daftar(String keyword) {
        try {
            return dao.findAll(keyword.trim());
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    public void tambah(String kode, String nama, String harga, String stok) {
        Produk p = validasi(0, kode, nama, harga, stok);
        try {
            dao.insert(p);
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    public void ubah(Integer id, String kode, String nama, String harga, String stok) {
        if (id == null) throw new IllegalArgumentException("Pilih produk yang akan diubah.");
        Produk p = validasi(id, kode, nama, harga, stok);
        try {
            dao.update(p);
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    public void hapus(Integer id) {
        if (id == null) throw new IllegalArgumentException("Pilih produk yang akan dihapus.");
        try {
            dao.delete(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                    "Produk sudah dipakai di transaksi, tidak bisa dihapus.\n"
                    + "Hapus transaksinya dahulu atau ubah stok menjadi 0.");
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    private Produk validasi(int id, String kode, String nama, String harga, String stok) {
        kode = kode.trim();
        nama = nama.trim();
        if (kode.isEmpty() || nama.isEmpty()) {
            throw new IllegalArgumentException("Kode dan nama produk wajib diisi.");
        }
        int h, s;
        try {
            h = Integer.parseInt(harga.trim());
            s = Integer.parseInt(stok.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga dan stok harus berupa angka bulat.");
        }
        if (h < 0 || s < 0) throw new IllegalArgumentException("Harga dan stok tidak boleh negatif.");
        try {
            if (dao.kodeExists(kode, id)) {
                throw new IllegalArgumentException("Kode produk '" + kode + "' sudah digunakan.");
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        return new Produk(id, kode, nama, h, s);
    }

    static IllegalStateException dbError(SQLException e) {
        return new IllegalStateException("Kesalahan database: " + e.getMessage(), e);
    }
}
