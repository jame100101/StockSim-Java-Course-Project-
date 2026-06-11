import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class SeedReplayKlineData {
    private static final String URL = "jdbc:mysql://localhost:3306/stocksim?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Taipei&useUnicode=true&characterEncoding=UTF-8&connectionCollation=utf8mb4_general_ci&characterSetResults=utf8mb4";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";
    private static final int TOTAL_BARS = 7200;
    private static final Random RANDOM = new Random(20260607L);

    private static class StockInfo {
        int id;
        String symbol;
        double basePrice;
        StockInfo(int id, String symbol, double basePrice) {
            this.id = id;
            this.symbol = symbol;
            this.basePrice = basePrice;
        }
    }

    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false);
            List<StockInfo> stocks = loadStocks(conn);
            clearOldKline(conn);
            insertReplayBars(conn, stocks);
            resetQuoteSnapshot(conn, stocks);
            conn.commit();
            System.out.println("已生成随机 2 小时 1 秒 K 线数据：" + stocks.size() + " 只股票，每只 " + TOTAL_BARS + " 根。");
        }
    }

    private static List<StockInfo> loadStocks(Connection conn) throws SQLException {
        Map<String, Double> bases = new HashMap<>();
        bases.put("AAPL", 190.00); bases.put("MSFT", 420.00); bases.put("NVDA", 120.00);
        bases.put("TSLA", 180.00); bases.put("AMZN", 185.00); bases.put("JPM", 200.00);
        bases.put("XOM", 115.00); bases.put("PFE", 30.00); bases.put("META", 485.00);
        bases.put("GOOGL", 176.00); bases.put("NFLX", 640.00); bases.put("AMD", 160.00);
        bases.put("INTC", 32.00); bases.put("DIS", 102.00); bases.put("BAC", 39.00);
        bases.put("V", 278.00); bases.put("WMT", 68.00); bases.put("COST", 820.00);
        bases.put("NKE", 88.00); bases.put("BA", 172.00); bases.put("ORCL", 132.00);
        bases.put("CRM", 252.00); bases.put("QCOM", 205.00);

        List<StockInfo> result = new ArrayList<>();
        String sql = "SELECT id, symbol FROM stocks WHERE status = 'active' ORDER BY symbol";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String symbol = rs.getString("symbol");
                double base = bases.getOrDefault(symbol, 80.0 + RANDOM.nextDouble() * 300.0);
                result.add(new StockInfo(rs.getInt("id"), symbol, base));
            }
        }
        return result;
    }

    private static void clearOldKline(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM kline_bars")) {
            ps.executeUpdate();
        }
    }

    private static void insertReplayBars(Connection conn, List<StockInfo> stocks) throws SQLException {
        String sql = "INSERT INTO kline_bars(stock_id, interval_type, open_price, high_price, low_price, close_price, volume, bar_time) VALUES (?, '1s', ?, ?, ?, ?, ?, ?)";
        LocalDate day = LocalDate.of(2026, 6, 5);
        LocalTime openTime = LocalTime.of(9, 30);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (StockInfo stock : stocks) {
                double price = stock.basePrice * (0.985 + RANDOM.nextDouble() * 0.03);
                double trend = (RANDOM.nextDouble() - 0.48) * 0.0012;
                double volatility = Math.max(0.0018, Math.min(0.010, 0.0035 + RANDOM.nextDouble() * 0.003));

                for (int minute = 0; minute < TOTAL_BARS; minute++) {
                    double open = price;
                    double shock = RANDOM.nextGaussian() * volatility + trend;
                    if (minute % 30 == 0 && minute > 0) {
                        shock += (RANDOM.nextDouble() - 0.5) * volatility * 3;
                    }
                    double close = Math.max(1.0, open * (1.0 + shock));
                    double wick = Math.abs(RANDOM.nextGaussian()) * volatility * 0.75;
                    double high = Math.max(open, close) * (1.0 + wick);
                    double low = Math.min(open, close) * (1.0 - wick);
                    long volume = 500000L + (long) (RANDOM.nextDouble() * 6000000L);
                    if (minute < 10 || minute > 105) {
                        volume *= 2;
                    }

                    LocalDateTime time = LocalDateTime.of(day, openTime).plusSeconds(minute);
                    ps.setInt(1, stock.id);
                    ps.setDouble(2, round(open));
                    ps.setDouble(3, round(high));
                    ps.setDouble(4, round(low));
                    ps.setDouble(5, round(close));
                    ps.setLong(6, volume);
                    ps.setTimestamp(7, Timestamp.valueOf(time));
                    ps.addBatch();
                    price = close;
                }
            }
            ps.executeBatch();
        }
    }

    private static void resetQuoteSnapshot(Connection conn, List<StockInfo> stocks) throws SQLException {
        try (PreparedStatement clear = conn.prepareStatement("DELETE FROM stock_quotes")) {
            clear.executeUpdate();
        }

        String sql = "INSERT INTO stock_quotes(stock_id, current_price, change_amount, change_percent, open_price, high_price, low_price, previous_close, volume, quote_time) " +
                "SELECT stock_id, close_price, close_price - open_price, (close_price - open_price) / open_price * 100, open_price, high_price, low_price, open_price, volume, bar_time " +
                "FROM kline_bars WHERE stock_id = ? ORDER BY bar_time ASC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (StockInfo stock : stocks) {
                ps.setInt(1, stock.id);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
