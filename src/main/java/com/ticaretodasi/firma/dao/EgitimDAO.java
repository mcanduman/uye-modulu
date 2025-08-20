package com.ticaretodasi.firma.dao;

import com.ticaretodasi.firma.model.Egitim;
import java.sql.SQLException;
import java.util.List;

public interface EgitimDAO {
    void save(Egitim egitim) throws SQLException;
    void update(Egitim egitim) throws SQLException;
    List<Egitim> findByFirmaId(String firmaId);
    void delete(String id);
}
