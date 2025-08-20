package com.ticaretodasi.firma.service;

import com.ticaretodasi.firma.dao.BilgiDAO;
import com.ticaretodasi.firma.dao.impl.BilgiDAOImpl;
import com.ticaretodasi.firma.model.Bilgi;

import java.sql.SQLException;
import java.util.List;

public class BilgiService {

    private BilgiDAO bilgiDAO;

    public BilgiService() {
        this.bilgiDAO = new BilgiDAOImpl();
    }

    public void save(Bilgi bilgi) throws SQLException {
        bilgiDAO.save(bilgi);
    }
    
    public void update(Bilgi bilgi) throws SQLException {
        bilgiDAO.update(bilgi);
    }

    public List<Bilgi> findByFirmaId(String firmaId) {
        return bilgiDAO.findByFirmaId(firmaId);
    }

    public List<Bilgi> findByFirmaIdAndUserId(String firmaId, String userId) {
        return bilgiDAO.findByFirmaIdAndUserId(firmaId, userId);
    }

    public void delete(String id) {
        bilgiDAO.delete(id);
    }
}