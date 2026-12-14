package com.toko.controller;

import com.toko.model.Pelanggan;
import com.toko.model.PelangganDAO;
import java.sql.SQLException;
import java.util.List;

/** CONTROLLER Pelanggan. */
public class PelangganController {
    private final PelangganDAO dao = new PelangganDAO();

    public List<Pelanggan> daftar(String keyword) {
        try {
            return dao.findAll(keyword.trim());
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }

    public void tambah(String nama, String telepon, String alamat) {
        Pelanggan p = validasi(0, nama, telepon, alamat);
        try {
            dao.insert(p);
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }

    public void ubah(Integer id, String nama, String telepon, String alamat) {
        if (id == null) throw new IllegalArgumentException("Pilih pelanggan yang akan diubah.");
        Pelanggan p = validasi(id, nama, telepon, alamat);
        try {
            dao.update(p);
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }

    public void hapus(Integer id) {
        if (id == null) throw new IllegalArgumentException("Pilih pelanggan yang akan dihapus.");
        try {
            dao.delete(id);
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }

    private Pelanggan validasi(int id, String nama, String telepon, String alamat) {
        nama = nama.trim();
        telepon = telepon.trim();
        alamat = alamat.trim();
        if (nama.isEmpty()) throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        if (!telepon.isEmpty() && !telepon.matches("\\+?[0-9\\-]+")) {
            throw new IllegalArgumentException("Nomor telepon hanya boleh berisi angka.");
        }
        return new Pelanggan(id, nama, telepon, alamat);
    }
}
