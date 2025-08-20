package com.ticaretodasi.firma.dao.impl;

import com.ticaretodasi.firma.config.DatabaseConfig;
import com.ticaretodasi.firma.dao.BilgiDAO;
import com.ticaretodasi.firma.model.Bilgi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BilgiDAOImpl implements BilgiDAO {

    @Override
    public void save(Bilgi bilgi) throws SQLException {
        String sql = "INSERT INTO bilgi (id, firma_id, bilgi_turu, bilgi_icerigi, user_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, bilgi.getId());
            pstmt.setString(2, bilgi.getFirmaId());
            pstmt.setString(3, bilgi.getBilgiTuru());
            pstmt.setString(4, bilgi.getBilgiIcerigi());
            pstmt.setString(5, bilgi.getUserId());
            pstmt.executeUpdate();
        }
    }
    
    @Override
    public void update(Bilgi bilgi) throws SQLException {
        String sql = "UPDATE bilgi SET bilgi_turu = ?, bilgi_icerigi = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, bilgi.getBilgiTuru());
            pstmt.setString(2, bilgi.getBilgiIcerigi());
            pstmt.setString(3, bilgi.getId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Bilgi> findByFirmaId(String firmaId) {
        String sql = "SELECT * FROM bilgi WHERE firma_id = ? ORDER BY bilgi_turu";
        List<Bilgi> bilgiler = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firmaId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Bilgi bilgi = new Bilgi();
                bilgi.setId(rs.getString("id"));
                bilgi.setFirmaId(rs.getString("firma_id"));
                bilgi.setBilgiTuru(rs.getString("bilgi_turu"));
                bilgi.setBilgiIcerigi(rs.getString("bilgi_icerigi"));
                bilgi.setUserId(rs.getString("user_id"));
                bilgiler.add(bilgi);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bilgiler;
    }

    @Override
    public List<Bilgi> findByFirmaIdAndUserId(String firmaId, String userId) {
        String sql = "SELECT * FROM bilgi WHERE firma_id = ? AND user_id = ? ORDER BY bilgi_turu";
        List<Bilgi> bilgiler = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firmaId);
            pstmt.setString(2, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Bilgi bilgi = new Bilgi();
                bilgi.setId(rs.getString("id"));
                bilgi.setFirmaId(rs.getString("firma_id"));
                bilgi.setBilgiTuru(rs.getString("bilgi_turu"));
                bilgi.setBilgiIcerigi(rs.getString("bilgi_icerigi"));
                bilgi.setUserId(rs.getString("user_id"));
                bilgiler.add(bilgi);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bilgiler;
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM bilgi WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    } 
}
