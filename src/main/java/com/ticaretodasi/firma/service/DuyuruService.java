package com.ticaretodasi.firma.service;

import com.ticaretodasi.firma.dao.DuyuruDAO;
import com.ticaretodasi.firma.dao.impl.DuyuruDAOImpl;
import com.ticaretodasi.firma.model.Duyuru;

import java.util.List;

public class DuyuruService {
    private DuyuruDAO duyuruDAO;

    public DuyuruService() {
        this.duyuruDAO = new DuyuruDAOImpl();
    }

    public void addDuyuru(Duyuru duyuru) {
        // Add any business logic before adding the duyuru
        duyuruDAO.addDuyuru(duyuru);
    }

    public Duyuru getDuyuruById(int id) {
        return duyuruDAO.getDuyuruById(id);
    }

    public List<Duyuru> getAllDuyurular() {
        return duyuruDAO.getAllDuyurular();
    }

    public void updateDuyuru(Duyuru duyuru) {
        // Add any business logic before updating the duyuru
        duyuruDAO.updateDuyuru(duyuru);
    }

    public void deleteDuyuru(int id) {
        // Add any business logic before deleting the duyuru
        duyuruDAO.deleteDuyuru(id);
    }
}
