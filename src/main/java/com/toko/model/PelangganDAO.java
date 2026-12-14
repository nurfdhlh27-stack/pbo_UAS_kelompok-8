package com.toko.model;

import com.toko.config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganDAO {

    private Pelanggan map(ResultSet rs) throws SQLException {
        return new Pelanggan(rs.getInt("id"), rs.getString("nama"),
                rs.getString("telepon"), rs.getString("alamat"));
    }

    public List<Pelanggan> findAll(String keyword) throws SQLException {
        String sql = "SELECT * FROM pelanggan WHERE nama LIKE ? OR telepon LIKE ? ORDER BY nama";
        List<Pelanggan> list = new ArrayList<>();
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

    public void insert(Pelanggan p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO pelanggan (nama,telepon,alamat) VALUES (?,?,?)")) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getTelepon());
            ps.setString(3, p.getAlamat());
            ps.executeUpdate();
        }
    }

    public void update(Pelanggan p) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE pelanggan SET nama=?, telepon=?, alamat=? WHERE id=?")) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getTelepon());
            ps.setString(3, p.getAlamat());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
