package server.dao;

import server.db.DBUtil;

import java.sql.*;

public class UserDao {

    public boolean login(String username, String password) {
        String sql = "SELECT id FROM users WHERE username = ? AND password = ? AND status = 'active'";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean existsUsername(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    public boolean register(String username, String password) {
        String sql = "INSERT INTO users(username, password, role, cash, initial_cash, status) VALUES (?, ?, 'user', 100000.00, 100000.00, 'active')";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Object[][] findUserProfileData(String username) {
        String sql = "SELECT cash, initial_cash FROM users WHERE username = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double cash = rs.getDouble("cash");
                    double initialCash = rs.getDouble("initial_cash");

                    return new Object[][]{
                            {"用户名：", username},
                            {"当前现金：", "$" + String.format("%.2f", cash)},
                            {"初始资金：", "$" + String.format("%.2f", initialCash)}
                    };
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new Object[][]{{"用户数据：", "读取失败"}};
    }
}
