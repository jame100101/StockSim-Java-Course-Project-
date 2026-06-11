package server.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {
    private static final String URL =
            "jdbc:mysql://localhost:3306/stocksim?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Taipei&useUnicode=true&characterEncoding=UTF-8&connectionCollation=utf8mb4_general_ci";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        try (Statement st = conn.createStatement()) {
            st.execute("SET NAMES utf8mb4");
        }
        return conn;
    }
}