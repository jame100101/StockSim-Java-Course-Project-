package server.dao;

import server.db.DBUtil;

import java.sql.*;

public class FinanceDao {

    public Object[][] findFinanceData(String symbol) {
        String sql = """
                SELECT revenue, net_income, gross_margin, eps, pe_ratio, market_cap
                FROM financial_reports fr
                JOIN stocks s ON fr.stock_id = s.id
                WHERE s.symbol = ?
                ORDER BY fr.created_at DESC
                LIMIT 1
                """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, symbol);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[][]{
                            {"季度收入", "$" + rs.getDouble("revenue")},
                            {"净利润", "$" + rs.getDouble("net_income")},
                            {"毛利率", rs.getDouble("gross_margin") + "%"},
                            {"EPS", rs.getDouble("eps")},
                            {"PE", rs.getDouble("pe_ratio")},
                            {"市值", "$" + rs.getDouble("market_cap")}
                    };
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new Object[][]{
                {"季度收入", "暂无"},
                {"净利润", "暂无"},
                {"毛利率", "暂无"},
                {"EPS", "暂无"},
                {"PE", "暂无"},
                {"市值", "暂无"}
        };
    }
}