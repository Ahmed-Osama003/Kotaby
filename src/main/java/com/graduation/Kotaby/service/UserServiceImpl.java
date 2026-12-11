package com.graduation.Kotaby.service;

import com.graduation.Kotaby.entity.primary.User;
import com.graduation.Kotaby.repository.UserDAO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@Transactional("primaryTransactionManager")
public class UserServiceImpl implements UserService {

    private static final Pattern BCRYPT_HASH = Pattern.compile("\\$2[aby]\\$\\d{2}\\$[./0-9A-Za-z]{53}");

    private final UserDAO userDAO;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserDAO userDAO, PasswordEncoder passwordEncoder) {
        this.userDAO = userDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void saveUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userDAO.saveUser(user);
    }

    @Override
    @Transactional
    public User getUser(int id) {
        return userDAO.getUser(id);
    }

    @Override
    @Transactional
    public void deleteUser(int id) {
        userDAO.deleteUser(id);
    }

    @Override
    @Transactional
    public void updateUser(User user) {
        userDAO.updateUser(user);
    }

    @Override
    public void updateLastRead(int userId, int lastSurah, int lastAyah) {
        userDAO.updateLastRead(userId, lastSurah, lastAyah);
    }

    @Override
    @Transactional
    public List<User> getUsers() {
        return userDAO.getUsers();
    }

    @Override
    @Transactional
    public User getUserByEmail(String email) {
        return userDAO.getUserByEmail(email).orElse(null);
    }

    @Override
    @Transactional
    public boolean checkPassword(User user, String password) {
        String storedPassword = user.getPassword();
        if (storedPassword == null || password == null) {
            return false;
        }
        if (BCRYPT_HASH.matcher(storedPassword).matches()) {
            return passwordEncoder.matches(password, storedPassword);
        }
        if (!storedPassword.equals(password)) {
            return false;
        }
        changePassword(user, password);
        return true;
    }

    @Override
    @Transactional
    public void changePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userDAO.updateUser(user);
    }
}
