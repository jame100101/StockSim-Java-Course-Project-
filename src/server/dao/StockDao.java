package server.dao;

import server.db.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockDao {

    public Object[][] findStockTableData() {
        String sql = """
                SELECT s.symbol, q.current_price, q.change_percent
                FROM stocks s
                JOIN stock_quotes q ON q.stock_id = s.id
                WHERE q.quote_time = (
                    SELECT MAX(q2.quote_time)
                    FROM stock_quotes q2
                    WHERE q2.stock_id = s.id
                )
                ORDER BY s.symbol
                """;

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getString("symbol"),
                        String.format("%.2f", rs.getDouble("current_price")),
                        String.format("%.2f%%", rs.getDouble("change_percent"))
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list.toArray(new Object[0][]);
    }

    public String[] findRightData(String symbol) {
        String sql = """
                SELECT s.symbol, s.name, s.industry,
                       q.current_price, q.change_percent,
                       q.open_price, q.high_price, q.low_price, q.volume
                FROM stocks s
                JOIN stock_quotes q ON q.stock_id = s.id
                WHERE s.symbol = ?
                ORDER BY q.quote_time DESC
                LIMIT 1
                """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, symbol);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                            rs.getString("symbol") + "  " + rs.getString("name"),
                            "行业：" + rs.getString("industry"),
                            "当前价：" + rs.getDouble("current_price"),
                            "涨跌幅：" + rs.getDouble("change_percent") + "%",
                            "开盘：" + rs.getDouble("open_price"),
                            "最高：" + rs.getDouble("high_price"),
                            "最低：" + rs.getDouble("low_price"),
                            "成交：" + rs.getLong("volume")
                    };
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new String[]{"暂无数据", "-", "-", "-", "-", "-", "-", "-"};
    }

    public String findHeaderStockInfo(String symbol) {
        String sql = """
                SELECT s.symbol, q.current_price
                FROM stocks s
                JOIN stock_quotes q ON q.stock_id = s.id
                WHERE s.symbol = ?
                ORDER BY q.quote_time DESC
                LIMIT 1
                """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, symbol);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("symbol") + " " +
                            String.format("%.2f", rs.getDouble("current_price"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return symbol + " -";
    }
}