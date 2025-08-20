package com.ticaretodasi.firma.dao.impl;

import com.ticaretodasi.firma.config.DatabaseConfig;
import com.ticaretodasi.firma.dao.EgitimDAO;
import com.ticaretodasi.firma.model.Egitim;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EgitimDAOImpl implements EgitimDAO {

    @Override
    public void save(Egitim egitim) throws SQLException {
        String sql = "INSERT INTO egitim (id, firma_id, egitim_adi, egitim_tarihi, egitmen) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, egitim.getId());
            pstmt.setString(2, egitim.getFirmaId());
            pstmt.setString(3, egitim.getEgitimAdi());
            pstmt.setDate(4, Date.valueOf(egitim.getEgitimTarihi()));
            pstmt.setString(5, egitim.getEgitmen());
            pstmt.executeUpdate();
        }
    }
    
    @Override
    public void update(Egitim egitim) throws SQLException {
        String sql = "UPDATE egitim SET egitim_adi = ?, egitim_tarihi = ?, egitmen = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, egitim.getEgitimAdi());
            pstmt.setDate(2, Date.valueOf(egitim.getEgitimTarihi()));
            pstmt.setString(3, egitim.getEgitmen());
            pstmt.setString(4, egitim.getId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Egitim> findByFirmaId(String firmaId) {
        String sql = "SELECT * FROM egitim WHERE firma_id = ? ORDER BY egitim_tarihi DESC";
        List<Egitim> egitimler = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firmaId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Egitim egitim = new Egitim();
                egitim.setId(rs.getString("id"));
                egitim.setFirmaId(rs.getString("firma_id"));
                egitim.setEgitimAdi(rs.getString("egitim_adi"));
                egitim.setEgitimTarihi(rs.getDate("egitim_tarihi").toLocalDate());
                egitim.setEgitmen(rs.getString("egitmen"));
                egitimler.add(egitim);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return egitimler;
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM egitim WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
