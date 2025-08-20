package com.ticaretodasi.firma.dao;

import com.ticaretodasi.firma.model.User;
import java.sql.SQLException;
import java.util.List;

public interface UserDAO {
    User findByUsername(String username);
    void save(User user) throws SQLException;
    List<User> findAll();
    void update(User user) throws SQLException;
    void delete(String username) throws SQLException;
}
