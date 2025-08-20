package com.ticaretodasi.firma.dao.impl;

import com.ticaretodasi.firma.config.DatabaseConfig;
import com.ticaretodasi.firma.dao.DuyuruDAO;
import com.ticaretodasi.firma.model.Duyuru;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DuyuruDAOImpl implements DuyuruDAO {

    @Override
    public void addDuyuru(Duyuru duyuru) {
        String sql = "INSERT INTO duyurular (baslik, icerik, tarih, yayinlayan) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, duyuru.getBaslik());
            pstmt.setString(2, duyuru.getIcerik());
            pstmt.setTimestamp(3, Timestamp.valueOf(duyuru.getTarih()));
            pstmt.setString(4, duyuru.getYayinlayan());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    duyuru.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding duyuru: " + e.getMessage());
        }
    }

    @Override
    public Duyuru getDuyuruById(int id) {
        String sql = "SELECT * FROM duyurular WHERE id = ?";
        Duyuru duyuru = null;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    duyuru = new Duyuru(
                            rs.getInt("id"),
                            rs.getString("baslik"),
                            rs.getString("icerik"),
                            rs.getTimestamp("tarih").toLocalDateTime(),
                            rs.getString("yayinlayan")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting duyuru by id: " + e.getMessage());
        }
        return duyuru;
    }

    @Override
    public List<Duyuru> getAllDuyurular() {
        String sql = "SELECT * FROM duyurular ORDER BY tarih DESC";
        List<Duyuru> duyurular = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Duyuru duyuru = new Duyuru(
                        rs.getInt("id"),
                        rs.getString("baslik"),
                        rs.getString("icerik"),
                        rs.getTimestamp("tarih").toLocalDateTime(),
                        rs.getString("yayinlayan")
                );
                duyurular.add(duyuru);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all duyurular: " + e.getMessage());
        }
        return duyurular;
    }

    @Override
    public void updateDuyuru(Duyuru duyuru) {
        String sql = "UPDATE duyurular SET baslik = ?, icerik = ?, tarih = ?, yayinlayan = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, duyuru.getBaslik());
            pstmt.setString(2, duyuru.getIcerik());
            pstmt.setTimestamp(3, Timestamp.valueOf(duyuru.getTarih()));
            pstmt.setString(4, duyuru.getYayinlayan());
            pstmt.setInt(5, duyuru.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating duyuru: " + e.getMessage());
        }
    }

    @Override
    public void deleteDuyuru(int id) {
        String sql = "DELETE FROM duyurular WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting duyuru: " + e.getMessage());
        }
    }
}
