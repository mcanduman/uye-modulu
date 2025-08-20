package com.ticaretodasi.firma.dao;

import com.ticaretodasi.firma.model.Bilgi;
import java.sql.SQLException;
import java.util.List;

public interface BilgiDAO {
    void save(Bilgi bilgi) throws SQLException;
    void update(Bilgi bilgi) throws SQLException;
    List<Bilgi> findByFirmaId(String firmaId);
    List<Bilgi> findByFirmaIdAndUserId(String firmaId, String userId);
    void delete(String id);
}
