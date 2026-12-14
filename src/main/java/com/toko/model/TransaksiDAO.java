package com.toko.model;

import com.toko.config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    /** Simpan transaksi + detail + kurangi stok dalam SATU database transaction. */
    public int simpan(Integer pelangganId, List<DetailTransaksi> items, int total) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int tid;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO transaksi (tanggal,pelanggan_id,total) VALUES (NOW(),?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    if (pelangganId == null) ps.setNull(1, Types.INTEGER);
                    else ps.setInt(1, pelangganId);
                    ps.setInt(2, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        tid = keys.getInt(1);
                    }
                }
                try (PreparedStatement ins = c.prepareStatement(
                        "INSERT INTO detail_transaksi (transaksi_id,produk_id,nama_produk,harga,qty,subtotal) "
                        + "VALUES (?,?,?,?,?,?)");
                     PreparedStatement upd = c.prepareStatement(
                        "UPDATE produk SET stok = stok - ? WHERE id=? AND stok >= ?")) {
                    for (DetailTransaksi it : items) {
                        ins.setInt(1, tid);
                        ins.setInt(2, it.getProdukId());
                        ins.setString(3, it.getNamaProduk());
                        ins.setInt(4, it.getHarga());
                        ins.setInt(5, it.getQty());
                        ins.setInt(6, it.getSubtotal());
                        ins.executeUpdate();

                        upd.setInt(1, it.getQty());
                        upd.setInt(2, it.getProdukId());
                        upd.setInt(3, it.getQty());
                        if (upd.executeUpdate() == 0) {
                            throw new SQLException("Stok '" + it.getNamaProduk() + "' tidak mencukupi.");
                        }
                    }
                }
                c.commit();
                return tid;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Transaksi> findAll() throws SQLException {
        String sql = "SELECT t.id, DATE_FORMAT(t.tanggal,'%Y-%m-%d %H:%i:%s') AS tgl, t.pelanggan_id, "
                + "COALESCE(p.nama,'Umum') AS pelanggan, t.total "
                + "FROM transaksi t LEFT JOIN pelanggan p ON p.id = t.pelanggan_id ORDER BY t.id DESC";
        List<Transaksi> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaksi t = new Transaksi();
                t.setId(rs.getInt("id"));
                t.setTanggal(rs.getString("tgl"));
                int pid = rs.getInt("pelanggan_id");
                t.setPelangganId(rs.wasNull() ? null : pid);
                t.setPelangganNama(rs.getString("pelanggan"));
                t.setTotal(rs.getInt("total"));
                list.add(t);
            }
        }
        return list;
    }

    public List<DetailTransaksi> findDetail(int transaksiId) throws SQLException {
        List<DetailTransaksi> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM detail_transaksi WHERE transaksi_id=?")) {
            ps.setInt(1, transaksiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailTransaksi d = new DetailTransaksi();
                    d.setId(rs.getInt("id"));
                    d.setTransaksiId(transaksiId);
                    d.setProdukId(rs.getInt("produk_id"));
                    d.setNamaProduk(rs.getString("nama_produk"));
                    d.setHarga(rs.getInt("harga"));
                    d.setQty(rs.getInt("qty"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    /** Hapus transaksi dan kembalikan stok produk (atomik). */
    public void delete(int transaksiId) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement sel = c.prepareStatement(
                        "SELECT produk_id, qty FROM detail_transaksi WHERE transaksi_id=?");
                     PreparedStatement upd = c.prepareStatement(
                        "UPDATE produk SET stok = stok + ? WHERE id=?")) {
                    sel.setInt(1, transaksiId);
                    try (ResultSet rs = sel.executeQuery()) {
                        while (rs.next()) {
                            upd.setInt(1, rs.getInt("qty"));
                            upd.setInt(2, rs.getInt("produk_id"));
                            upd.executeUpdate();
                        }
                    }
                }
                try (PreparedStatement del = c.prepareStatement("DELETE FROM transaksi WHERE id=?")) {
                    del.setInt(1, transaksiId);
                    del.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
