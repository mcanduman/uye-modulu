package com.ticaretodasi.firma.dao.impl;

import com.ticaretodasi.firma.config.DatabaseConfig;
import com.ticaretodasi.firma.dao.BelgeDAO;
import com.ticaretodasi.firma.model.Belge;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BelgeDAOImpl implements BelgeDAO {

    @Override
    public void save(Belge belge) throws SQLException {
        String sql = "INSERT INTO belge (id, firma_id, belge_adi, belge_turu, verilis_tarihi, dosya_adi, dosya_icerik) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, belge.getId());
            pstmt.setString(2, belge.getFirmaId());
            pstmt.setString(3, belge.getBelgeAdi());
            pstmt.setString(4, belge.getBelgeTuru());
            pstmt.setDate(5, Date.valueOf(belge.getVerilisTarihi()));
            pstmt.setString(6, belge.getDosyaAdi());
            pstmt.setBytes(7, belge.getDosyaIcerik());
            pstmt.executeUpdate();
        }
    }
    
    @Override
    public void update(Belge belge) throws SQLException {
        String sql = "UPDATE belge SET belge_adi = ?, belge_turu = ?, verilis_tarihi = ?, dosya_adi = ?, dosya_icerik = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, belge.getBelgeAdi());
            pstmt.setString(2, belge.getBelgeTuru());
            pstmt.setDate(3, Date.valueOf(belge.getVerilisTarihi()));
            pstmt.setString(4, belge.getDosyaAdi());
            pstmt.setBytes(5, belge.getDosyaIcerik());
            pstmt.setString(6, belge.getId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Belge> findByFirmaId(String firmaId) {
        String sql = "SELECT * FROM belge WHERE firma_id = ? ORDER BY verilis_tarihi DESC";
        List<Belge> belgeler = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firmaId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Belge belge = new Belge();
                belge.setId(rs.getString("id"));
                belge.setFirmaId(rs.getString("firma_id"));
                belge.setBelgeAdi(rs.getString("belge_adi"));
                belge.setBelgeTuru(rs.getString("belge_turu"));
                belge.setVerilisTarihi(rs.getDate("verilis_tarihi").toLocalDate());
                belge.setDosyaAdi(rs.getString("dosya_adi"));
                belge.setDosyaIcerik(rs.getBytes("dosya_icerik"));
                belgeler.add(belge);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return belgeler;
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM belge WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
