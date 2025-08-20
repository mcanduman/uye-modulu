package com.ticaretodasi.firma.dao;

import com.ticaretodasi.firma.model.Firma;
import java.sql.SQLException;
import java.util.List;

public interface FirmaDAO {
    List<Firma> getAll();
    Firma getById(String id);
    void save(Firma firma) throws SQLException;
    void update(Firma firma) throws SQLException;
    void delete(String id);
    List<Firma> searchFirms(String uyeNo, String firmaNo, String mersisNo, String vergiNo, String sektor, String naceKodu, String unvan);
}