package com.toko.controller;

import com.toko.model.DetailTransaksi;
import com.toko.model.Transaksi;
import com.toko.model.TransaksiDAO;
import java.sql.SQLException;
import java.util.List;

/** CONTROLLER Riwayat transaksi (lihat, detail, hapus). */
public class TransaksiController {
    private final TransaksiDAO dao = new TransaksiDAO();

    public List<Transaksi> riwayat() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }

    public List<DetailTransaksi> detail(int transaksiId) {
        try {
            return dao.findDetail(transaksiId);
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }

    public void hapus(Integer transaksiId) {
        if (transaksiId == null) throw new IllegalArgumentException("Pilih transaksi yang akan dihapus.");
        try {
            dao.delete(transaksiId);
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }
}
