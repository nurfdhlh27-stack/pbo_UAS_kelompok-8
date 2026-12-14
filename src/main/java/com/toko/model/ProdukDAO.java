package com.toko.model;

import com.toko.config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    private Produk map(ResultSet rs) throws SQLException {
        return new Produk(rs.getInt("id"), rs.getString("kode"), rs.getString("nama"),
                rs.getInt("harga"), rs.getInt("stok"));
    }

    public List<Produk> findAll(String keyword) throws SQLException {
        String sql = "SELECT * FROM produk WHERE kode LIKE ? OR nama LIKE ? ORDER BY nama";
        List<Produk> list = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Produk findById(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM produk WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean kodeExists(String kode, int exceptId) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM produk WHERE kode=? AND id<>?")) {
            ps.setString(1, kode);
            ps.setInt(2, exceptId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insert(Produk p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO produk (kode,nama,harga,stok) VALUES (?,?,?,?)")) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setInt(3, p.getHarga());
            ps.setInt(4, p.getStok());
            ps.executeUpdate();
        }
    }

    public void update(Produk p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE produk SET kode=?, nama=?, harga=?, stok=? WHERE id=?")) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setInt(3, p.getHarga());
            ps.setInt(4, p.getStok());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produk WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
