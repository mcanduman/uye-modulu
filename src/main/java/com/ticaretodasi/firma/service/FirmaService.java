package com.ticaretodasi.firma.service;

import com.ticaretodasi.firma.dao.FirmaDAO;
import com.ticaretodasi.firma.dao.impl.FirmaDAOImpl;
import com.ticaretodasi.firma.model.Firma;

import java.sql.SQLException;
import java.util.List;

public class FirmaService {

    private FirmaDAO firmaDAO;

    public FirmaService() {
        this.firmaDAO = new FirmaDAOImpl();
    }

    public void save(Firma firma) throws SQLException {
        firmaDAO.save(firma);
    }

    public Firma findById(String id) {
        return firmaDAO.getById(id);
    }

    public List<Firma> findAll() {
        return firmaDAO.getAll();
    }

    public void update(Firma firma) throws SQLException {
        firmaDAO.update(firma);
    }

    public void delete(String id) {
        // İlgili diğer DAO'lardaki silme işlemleri buraya eklenebilir (transaction yönetimi ile)
        firmaDAO.delete(id);
    }

    public List<Firma> searchFirms(String uyeNo, String firmaNo, String mersisNo, String vergiNo, String sektor, String naceKodu, String unvan) {
        return firmaDAO.searchFirms(uyeNo, firmaNo, mersisNo, vergiNo, sektor, naceKodu, unvan);
    }
}