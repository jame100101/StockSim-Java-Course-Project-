package server.dao;

import server.db.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NewsDao {

    public Object[][] findNewsTableData() {
        String sql = """
                SELECT title, effect_industry, effect_rate
                FROM market_news
                ORDER BY news_time DESC
                LIMIT 20
                """;

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getString("title"),
                        rs.getString("effect_industry"),
                        String.format("%.2f%%", rs.getDouble("effect_rate") * 100)
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list.toArray(new Object[0][]);
    }
}