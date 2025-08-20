package com.ticaretodasi.firma.dao;

import com.ticaretodasi.firma.model.Belge;
import java.sql.SQLException;
import java.util.List;

public interface BelgeDAO {
    void save(Belge belge) throws SQLException;
    void update(Belge belge) throws SQLException;
    List<Belge> findByFirmaId(String firmaId);
    void delete(String id);
}
