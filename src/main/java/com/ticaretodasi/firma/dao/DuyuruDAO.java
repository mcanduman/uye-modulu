package com.ticaretodasi.firma.dao;

import com.ticaretodasi.firma.model.Duyuru;
import java.util.List;

public interface DuyuruDAO {
    void addDuyuru(Duyuru duyuru);
    Duyuru getDuyuruById(int id);
    List<Duyuru> getAllDuyurular();
    void updateDuyuru(Duyuru duyuru);
    void deleteDuyuru(int id);
}
