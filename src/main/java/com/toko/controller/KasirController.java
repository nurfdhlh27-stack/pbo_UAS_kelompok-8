package com.toko.controller;

import com.toko.model.DetailTransaksi;
import com.toko.model.Pelanggan;
import com.toko.model.PelangganDAO;
import com.toko.model.Produk;
import com.toko.model.ProdukDAO;
import com.toko.model.TransaksiDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** CONTROLLER Kasir: keranjang belanja + proses pembayaran. */
public class KasirController {
    private final ProdukDAO produkDao = new ProdukDAO();
    private final PelangganDAO pelangganDao = new PelangganDAO();
    private final TransaksiDAO transaksiDao = new TransaksiDAO();
    private final List<DetailTransaksi> keranjang = new ArrayList<>();

    public List<Produk> produkTersedia() {
        try {
            return produkDao.findAll("").stream()
                    .filter(p -> p.getStok() > 0).collect(Collectors.toList());
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }

    public List<Pelanggan> daftarPelanggan() {
        try {
            return pelangganDao.findAll("");
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
    }

    public List<DetailTransaksi> getKeranjang() {
        return keranjang;
    }

    public void tambahItem(Produk pilihan, String qtyText) {
        if (pilihan == null) throw new IllegalArgumentException("Pilih produk terlebih dahulu.");
        int qty;
        try {
            qty = Integer.parseInt(qtyText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Jumlah harus berupa angka bulat.");
        }
        if (qty <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0.");

        Produk p;
        try {
            p = produkDao.findById(pilihan.getId());      // data terbaru dari database
        } catch (SQLException e) {
            throw ProdukController.dbError(e);
        }
        if (p == null) throw new IllegalArgumentException("Produk tidak ditemukan.");

        DetailTransaksi ada = null;
        for (DetailTransaksi d : keranjang) {
            if (d.getProdukId() == p.getId()) ada = d;
        }
        int total = qty + (ada == null ? 0 : ada.getQty());
        if (total > p.getStok()) {
            throw new IllegalArgumentException("Stok '" + p.getNama() + "' hanya " + p.getStok() + ".");
        }
        if (ada != null) {
            ada.setQty(total);
        } else {
            DetailTransaksi d = new DetailTransaksi();
            d.setProdukId(p.getId());
            d.setNamaProduk(p.getNama());
            d.setHarga(p.getHarga());
            d.setQty(qty);
            keranjang.add(d);
        }
    }

    public void hapusItem(int index) {
        if (index < 0 || index >= keranjang.size()) {
            throw new IllegalArgumentException("Pilih item di keranjang yang akan dihapus.");
        }
        keranjang.remove(index);
    }

    public void kosongkan() {
        keranjang.clear();
    }

    public int total() {
        int t = 0;
        for (DetailTransaksi d : keranjang) t += d.getSubtotal();
        return t;
    }

    /** @return {idTransaksi, kembalian} */
    public int[] bayar(Integer pelangganId, String uangText) {
        if (keranjang.isEmpty()) throw new IllegalArgumentException("Keranjang masih kosong.");
        int uang;
        try {
            uang = Integer.parseInt(uangText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Uang bayar harus berupa angka bulat.");
        }
        int total = total();
        if (uang < total) throw new IllegalArgumentException("Uang bayar kurang dari total belanja.");
        try {
            int tid = transaksiDao.simpan(pelangganId, keranjang, total);
            keranjang.clear();
            return new int[]{tid, uang - total};
        } catch (SQLException e) {
            throw new IllegalArgumentException("Transaksi gagal: " + e.getMessage());
        }
    }
}
