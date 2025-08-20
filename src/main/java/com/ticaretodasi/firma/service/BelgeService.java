package com.ticaretodasi.firma.service;

import com.ticaretodasi.firma.dao.BelgeDAO;
import com.ticaretodasi.firma.dao.impl.BelgeDAOImpl;
import com.ticaretodasi.firma.model.Belge;

import java.sql.SQLException;
import java.util.List;

public class BelgeService {

    private BelgeDAO belgeDAO;

    public BelgeService() {
        this.belgeDAO = new BelgeDAOImpl();
    }

    public void save(Belge belge) throws SQLException {
        belgeDAO.save(belge);
    }
    
    public void update(Belge belge) throws SQLException {
        belgeDAO.update(belge);
    }

    public List<Belge> findByFirmaId(String firmaId) {
        return belgeDAO.findByFirmaId(firmaId);
    }

    public void delete(String id) {
        belgeDAO.delete(id);
    }
}