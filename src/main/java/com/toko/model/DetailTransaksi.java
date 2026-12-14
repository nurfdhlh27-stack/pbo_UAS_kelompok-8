package com.toko.model;

/** Satu baris item: dipakai sebagai item keranjang sekaligus detail transaksi tersimpan. */
public class DetailTransaksi {
    private int id;
    private int transaksiId;
    private int produkId;
    private String namaProduk;
    private int harga;
    private int qty;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTransaksiId() { return transaksiId; }
    public void setTransaksiId(int transaksiId) { this.transaksiId = transaksiId; }
    public int getProdukId() { return produkId; }
    public void setProdukId(int produkId) { this.produkId = produkId; }
    public String getNamaProduk() { return namaProduk; }
    public void setNamaProduk(String namaProduk) { this.namaProduk = namaProduk; }
    public int getHarga() { return harga; }
    public void setHarga(int harga) { this.harga = harga; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public int getSubtotal() { return harga * qty; }
}
