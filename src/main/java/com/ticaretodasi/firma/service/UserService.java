package com.ticaretodasi.firma.service;

import com.ticaretodasi.firma.dao.UserDAO;
import com.ticaretodasi.firma.dao.impl.UserDAOImpl;
import com.ticaretodasi.firma.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.List;

public class UserService {

    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    public User authenticate(String username, String password) {
        User user = userDAO.findByUsername(username);

        if (user == null) {
            System.out.println("Kullanıcı bulunamadı: " + username);
            return null;
        }

        System.out.println("Veritabanından alınan kullanıcı: " + user.getUsername() + ", Rol: " + user.getRole());

        boolean passwordMatch = BCrypt.checkpw(password, user.getPassword());

        if (passwordMatch) {
            System.out.println("Şifre doğru: " + username);
            return user;
        } else {
            System.out.println("Şifre yanlış: " + username);
            return null;
        }
    }

    public void registerUser(User user) throws SQLException {
        // Hash the password before saving
        String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
        user.setPassword(hashedPassword);
        userDAO.save(user);
    }

    public List<User> findAllUsers() {
        return userDAO.findAll();
    }

    public void updateUser(User user, boolean passwordChanged) throws SQLException {
        if (passwordChanged) {
            String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
            user.setPassword(hashedPassword);
        }
        userDAO.update(user);
    }

    public void deleteUser(String username) throws SQLException {
        userDAO.delete(username);
    }

    public User findByUsername(String username) {
        return userDAO.findByUsername(username);
    }
}