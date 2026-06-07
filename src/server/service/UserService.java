package server.service;

import server.dao.UserDao;

public class UserService {
    private final UserDao userDao = new UserDao();

    public boolean login(String username, String password) {
        return userDao.login(username, password);
    }

    public boolean register(String username, String password) {
        if (userDao.existsUsername(username)) {
            return false;
        }
        return userDao.register(username, password);
    }
}
