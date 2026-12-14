package com.toko.model;

public class Transaksi {
    private int id;
    private String tanggal;
    private Integer pelangganId;     // null = pelanggan umum
    private String pelangganNama;
    private int total;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
    public Integer getPelangganId() { return pelangganId; }
    public void setPelangganId(Integer pelangganId) { this.pelangganId = pelangganId; }
    public String getPelangganNama() { return pelangganNama; }
    public void setPelangganNama(String pelangganNama) { this.pelangganNama = pelangganNama; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
}
