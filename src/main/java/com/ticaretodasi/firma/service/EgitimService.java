package com.ticaretodasi.firma.service;

import com.ticaretodasi.firma.dao.EgitimDAO;
import com.ticaretodasi.firma.dao.impl.EgitimDAOImpl;
import com.ticaretodasi.firma.model.Egitim;

import java.sql.SQLException;
import java.util.List;

public class EgitimService {

    private EgitimDAO egitimDAO;

    public EgitimService() {
        this.egitimDAO = new EgitimDAOImpl();
    }

    public void save(Egitim egitim) throws SQLException {
        egitimDAO.save(egitim);
    }
    
    public void update(Egitim egitim) throws SQLException {
        egitimDAO.update(egitim);
    }

    public List<Egitim> findByFirmaId(String firmaId) {
        return egitimDAO.findByFirmaId(firmaId);
    }

    public void delete(String id) {
        egitimDAO.delete(id);
    }
}