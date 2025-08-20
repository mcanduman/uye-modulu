package com.ticaretodasi.firma.dao.impl;

import com.ticaretodasi.firma.model.Firma;
import com.ticaretodasi.firma.config.DatabaseConfig;
import com.ticaretodasi.firma.dao.FirmaDAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FirmaDAOImpl implements FirmaDAO {

    @Override
    public List<Firma> getAll() {
        List<Firma> firmalar = new ArrayList<>();
        String sql = "SELECT id, ad, sektor, iletisim_telefonu, kurumsal_telefonu, iletisim_mail, kurumsal_mail, adres, uye_no, firma_no, mersis_no, vergi_no, nace_kodu, creation_date, logo FROM firma";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Firma firma = new Firma();
                firma.setId(rs.getString("id"));
                firma.setFirmaAdi(rs.getString("ad"));
                firma.setSektor(rs.getString("sektor"));
                firma.setIletisimTelefonu(rs.getString("iletisim_telefonu"));
                firma.setKurumsalTelefon(rs.getString("kurumsal_telefonu"));
                firma.setIletisimMail(rs.getString("iletisim_mail"));
                firma.setKurumsalMail(rs.getString("kurumsal_mail"));
                firma.setAdres(rs.getString("adres"));
                firma.setUyeNo(rs.getString("uye_no"));
                firma.setFirmaNo(rs.getString("firma_no"));
                firma.setMersisNo(rs.getString("mersis_no"));
                firma.setVergiNo(rs.getString("vergi_no"));
                firma.setNaceKodu(rs.getString("nace_kodu"));
                firma.setCreationDate(rs.getString("creation_date"));
                firma.setLogoData(rs.getBytes("logo")); // Get logo data
                firmalar.add(firma);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return firmalar;
    }

    @Override
    public Firma getById(String id) {
        Firma firma = null;
        String sql = "SELECT id, ad, sektor, iletisim_telefonu, kurumsal_telefonu, iletisim_mail, kurumsal_mail, adres, uye_no, firma_no, mersis_no, vergi_no, nace_kodu, creation_date, logo FROM firma WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                firma = new Firma();
                firma.setId(rs.getString("id"));
                firma.setFirmaAdi(rs.getString("ad"));
                firma.setSektor(rs.getString("sektor"));
                firma.setIletisimTelefonu(rs.getString("iletisim_telefonu"));
                firma.setKurumsalTelefon(rs.getString("kurumsal_telefonu"));
                firma.setIletisimMail(rs.getString("iletisim_mail"));
                firma.setKurumsalMail(rs.getString("kurumsal_mail"));
                firma.setAdres(rs.getString("adres"));
                firma.setUyeNo(rs.getString("uye_no"));
                firma.setFirmaNo(rs.getString("firma_no"));
                firma.setMersisNo(rs.getString("mersis_no"));
                firma.setVergiNo(rs.getString("vergi_no"));
                firma.setNaceKodu(rs.getString("nace_kodu"));
                firma.setCreationDate(rs.getString("creation_date"));
                firma.setLogoData(rs.getBytes("logo")); // Get logo data
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return firma;
    }

    @Override
    public void save(Firma firma) throws SQLException {
        String sql = "INSERT INTO firma(id, ad, sektor, iletisim_telefonu, kurumsal_telefonu, iletisim_mail, kurumsal_mail, adres, uye_no, firma_no, mersis_no, vergi_no, nace_kodu, creation_date, logo) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firma.getId());
            pstmt.setString(2, firma.getFirmaAdi());
            pstmt.setString(3, firma.getSektor());
            pstmt.setString(4, firma.getIletisimTelefonu());
            pstmt.setString(5, firma.getKurumsalTelefon());
            pstmt.setString(6, firma.getIletisimMail());
            pstmt.setString(7, firma.getKurumsalMail());
            pstmt.setString(8, firma.getAdres());
            pstmt.setString(9, firma.getUyeNo());
            pstmt.setString(10, firma.getFirmaNo());
            pstmt.setString(11, firma.getMersisNo());
            pstmt.setString(12, firma.getVergiNo());
            pstmt.setString(13, firma.getNaceKodu());
            pstmt.setString(14, firma.getCreationDate());
            pstmt.setBytes(15, firma.getLogoData()); // Set logo data
            pstmt.executeUpdate();
        } 
    }

    @Override
    public void update(Firma firma) throws SQLException {
        String sql = "UPDATE firma SET ad = ?, sektor = ?, iletisim_telefonu = ?, kurumsal_telefonu = ?, iletisim_mail = ?, kurumsal_mail = ?, adres = ?, uye_no = ?, firma_no = ?, mersis_no = ?, vergi_no = ?, nace_kodu = ?, creation_date = ?, logo = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firma.getFirmaAdi());
            pstmt.setString(2, firma.getSektor());
            pstmt.setString(3, firma.getIletisimTelefonu());
            pstmt.setString(4, firma.getKurumsalTelefon());
            pstmt.setString(5, firma.getIletisimMail());
            pstmt.setString(6, firma.getKurumsalMail());
            pstmt.setString(7, firma.getAdres());
            pstmt.setString(8, firma.getUyeNo());
            pstmt.setString(9, firma.getFirmaNo());
            pstmt.setString(10, firma.getMersisNo());
            pstmt.setString(11, firma.getVergiNo());
            pstmt.setString(12, firma.getNaceKodu());
            pstmt.setString(13, firma.getCreationDate());
            pstmt.setBytes(14, firma.getLogoData()); // Set logo data
            pstmt.setString(15, firma.getId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM firma WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Firma> searchFirms(String uyeNo, String firmaNo, String mersisNo, String vergiNo, String sektor, String naceKodu, String unvan) {
        List<Firma> firmalar = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT id, ad, sektor, iletisim_telefonu, kurumsal_telefonu, iletisim_mail, kurumsal_mail, adres, uye_no, firma_no, mersis_no, vergi_no, nace_kodu, creation_date, logo FROM firma WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (uyeNo != null && !uyeNo.isEmpty()) {
            sql.append(" AND uye_no = ?");
            params.add(uyeNo);
        }
        if (firmaNo != null && !firmaNo.isEmpty()) {
            sql.append(" AND firma_no = ?");
            params.add(firmaNo);
        }
        if (mersisNo != null && !mersisNo.isEmpty()) {
            sql.append(" AND mersis_no = ?");
            params.add(mersisNo);
        }
        if (vergiNo != null && !vergiNo.isEmpty()) {
            sql.append(" AND vergi_no = ?");
            params.add(vergiNo);
        }
        if (sektor != null && !sektor.isEmpty()) {
            sql.append(" AND sektor = ?");
            params.add(sektor);
        }
        if (naceKodu != null && !naceKodu.isEmpty()) {
            sql.append(" AND nace_kodu = ?");
            params.add(naceKodu);
        }
        if (unvan != null && !unvan.isEmpty()) {
            sql.append(" AND ad ILIKE ?");
            params.add("%" + unvan + "%");
        }

        if ((uyeNo != null && !uyeNo.isEmpty()) || (firmaNo != null && !firmaNo.isEmpty()) || (mersisNo != null && !mersisNo.isEmpty()) || (vergiNo != null && !vergiNo.isEmpty())) {
            sql.append(" LIMIT 1");
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Firma firma = new Firma();
                firma.setId(rs.getString("id"));
                firma.setFirmaAdi(rs.getString("ad"));
                firma.setSektor(rs.getString("sektor"));
                firma.setIletisimTelefonu(rs.getString("iletisim_telefonu"));
                firma.setKurumsalTelefon(rs.getString("kurumsal_telefonu"));
                firma.setIletisimMail(rs.getString("iletisim_mail"));
                firma.setKurumsalMail(rs.getString("kurumsal_mail"));
                firma.setAdres(rs.getString("adres"));
                firma.setUyeNo(rs.getString("uye_no"));
                firma.setFirmaNo(rs.getString("firma_no"));
                firma.setMersisNo(rs.getString("mersis_no"));
                firma.setVergiNo(rs.getString("vergi_no"));
                firma.setNaceKodu(rs.getString("nace_kodu"));
                firma.setCreationDate(rs.getString("creation_date"));
                firma.setLogoData(rs.getBytes("logo")); // Get logo data
                firmalar.add(firma);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return firmalar;
    }
}
