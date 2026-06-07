package client;

import client.LoginFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.knowm.xchart.OHLCChart;
import org.knowm.xchart.OHLCChartBuilder;
import org.knowm.xchart.OHLCSeries;
import org.knowm.xchart.XChartPanel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class MainFrame extends JFrame {
    // 数据库连接信息：MySQL 密码已经填成 123456
    private static final String URL =
            "jdbc:mysql://localhost:3306/stocksim?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Taipei&characterEncoding=utf8";//无法修改
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "123456";

    private final String username;//确定用户的数据
    private String currentSymbol;//当前主界面正在显示的股票代码

    private CardLayout cardLayout;//卡片布局
    private JPanel centerCardPanel;//k线图部分

    private JLabel headerStockLabel;//右上角当前股票价格
    private JLabel chartTitleLabel;//中间图表标题
    private JPanel chartCanvasPanel;//中间图表区域，内部放 XChart K 线图
    private JPanel rightDataPanel;//右侧数据栏
    private JPanel financePagePanel;//财务页面，需要切换股票时重建
    private JPanel userPagePanel;//用户页面，交易或改密码后需要刷新
    private JTextField tradePriceField;//交易价格输入框，切换股票时跟随刷新
    private JLabel holdingQuantityLabel;//交易控制台显示当前股票持有数量
    private DefaultTableModel stockTableModel;//左侧股票列表模型，实时刷新时更新
    private DefaultTableModel newsTableModel;//新闻列表模型，实时刷新时更新
    private JLabel bottomMarketLabel;//底部指数栏，实时刷新
    private Timer marketTimer;//Swing 定时器，只负责刷新界面
    private int uiRefreshCount = 0;//界面刷新次数，用来控制不同区域的刷新频率
    private static final int REPLAY_TOTAL_SECONDS = 7200;//预置 2 小时行情
    private static final int REPLAY_TOTAL_BARS = 7200;//1 秒一根 K 线，共 7200 根
    private static final int REPLAY_STEP_SECONDS = 1;//真实比例：现实 1 秒推进 1 个模拟秒
    private static final int REPLAY_BAR_SECONDS = 1;//每 1 个模拟秒切换到下一根 K 线
    private int replaySecond = 0;//当前模拟系统已经走过的秒数
    private int replayMinute = 0;//当前回放到第几个 K 线数据点
    private final Map<String, StockBasic> stockBasicMap = new LinkedHashMap<>();//股票基础信息缓存
    private final Map<String, List<KLineBar>> replayKLineMap = new LinkedHashMap<>();//所有 K 线一次性读入内存
    private Object[][] newsCache = new Object[0][];//新闻缓存，避免页面刷新时反复查库
    private final Random random = new Random();//模拟行情随机数


    private static class StockBasic {
        private final String symbol;
        private final String name;
        private final String industry;

        private StockBasic(String symbol, String name, String industry) {
            this.symbol = symbol;
            this.name = name;
            this.industry = industry;
        }
    }

    private static class KLineBar {
        private final Date barTime;
        private final double openPrice;
        private final double highPrice;
        private final double lowPrice;
        private final double closePrice;
        private final long volume;

        private KLineBar(Date barTime, double openPrice, double highPrice, double lowPrice, double closePrice, long volume) {
            this.barTime = barTime;
            this.openPrice = openPrice;
            this.highPrice = highPrice;
            this.lowPrice = lowPrice;
            this.closePrice = closePrice;
            this.volume = volume;
        }
    }

    public MainFrame(String username) {//确定用户的数据
        this.username = username;

        ensureSeedData();//只补充财务等演示数据，股票和新闻已经放到数据库
        loadReplayDataFromDatabase();//主界面只在打开时读取一次行情和新闻，后续从内存回放

        // 登录后先查“当前用户交易数量最多的股票”
        // 如果该用户还没有交易记录，就默认显示 TSLA
        this.currentSymbol = getMostTradedStockSymbol(username);

        setTitle("StockSim 股票虚拟投资模拟系统");
        setSize(1920, 1080);
        setResizable(false);//主界面固定 1920*1080，不能放大缩小
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());//边界布局

        add(createHeaderPanel(username), BorderLayout.NORTH);//分配空间
        add(createLeftStockPanel(username), BorderLayout.WEST);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createRightDataPanel(), BorderLayout.EAST);
        add(createBottomPanel(), BorderLayout.SOUTH);
        startMarketTimer();//主界面打开后自动模拟实时市场
    }

    @Override
    public void dispose() {
        stopMarketRefresh();//关闭窗口时停止后台刷新，避免退出登录后线程还在跑
        super.dispose();
    }


    private void loadReplayDataFromDatabase() {
        stockBasicMap.clear();
        replayKLineMap.clear();

        String stockSql = "SELECT symbol, name, industry FROM stocks WHERE status = 'active' ORDER BY symbol";
        String klineSql =
                "SELECT s.symbol, kb.bar_time, kb.open_price, kb.high_price, kb.low_price, kb.close_price, kb.volume " +
                "FROM kline_bars kb " +
                "JOIN stocks s ON kb.stock_id = s.id " +
                "WHERE s.status = 'active' " +
                "ORDER BY s.symbol, kb.bar_time ASC";
        String newsSql = "SELECT title, effect_industry, effect_rate FROM market_news ORDER BY news_time DESC LIMIT 20";

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(stockSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String symbol = rs.getString("symbol");
                    stockBasicMap.put(symbol, new StockBasic(symbol, rs.getString("name"), rs.getString("industry")));
                    replayKLineMap.put(symbol, new ArrayList<>());
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(klineSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String symbol = rs.getString("symbol");
                    List<KLineBar> bars = replayKLineMap.get(symbol);
                    if (bars != null) {
                        bars.add(new KLineBar(
                                rs.getTimestamp("bar_time"),
                                rs.getDouble("open_price"),
                                rs.getDouble("high_price"),
                                rs.getDouble("low_price"),
                                rs.getDouble("close_price"),
                                rs.getLong("volume")
                        ));
                    }
                }
            }

            List<Object[]> newsList = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(newsSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    newsList.add(new Object[]{
                            rs.getString("title"),
                            rs.getString("effect_industry"),
                            String.format("%.2f%%", rs.getDouble("effect_rate") * 100)
                    });
                }
            }
            newsCache = newsList.toArray(new Object[0][]);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private KLineBar getCurrentReplayBar(String symbol) {
        List<KLineBar> bars = replayKLineMap.get(symbol);
        if (bars == null || bars.isEmpty()) {
            return null;
        }
        int index = Math.max(0, Math.min(replayMinute, bars.size() - 1));
        return bars.get(index);
    }

    // 所有数据库查询都通过这个方法拿连接
    // 后面如果拆 DBUtil，就把这个方法搬到 server/db/DBUtil.java
    private Connection getConnection() throws SQLException {//获取连接，异常声明
        return DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
    }

    private JPanel createHeaderPanel(String username) {//north
        JPanel panel = new JPanel(new BorderLayout());//自动填充
        panel.setPreferredSize(new Dimension(1920, 90));//首选尺寸
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK));//黑色边框

        JLabel titleLabel = new JLabel("  StockSim 股票虚拟投资模拟系统");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 26));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 24));//居中对齐，带固定间隔

        JButton userButton = new JButton(username);
        JButton chartButton = new JButton("图表");
        JButton newsButton = new JButton("新闻");
        JButton financeButton = new JButton("财务");

        userButton.addActionListener(e -> showPage("USER"));//页面跳转
        chartButton.addActionListener(e -> showPage("CHART"));
        newsButton.addActionListener(e -> showPage("NEWS"));
        financeButton.addActionListener(e -> showPage("FINANCE"));

        buttonPanel.add(new JLabel("用户信息："));
        buttonPanel.add(userButton);
        buttonPanel.add(chartButton);
        buttonPanel.add(newsButton);
        buttonPanel.add(financeButton);

        // 右上角显示当前股票。这个股票来自用户交易最多的股票，不是固定写死。
        headerStockLabel = new JLabel(getStockHeaderInfo(currentSymbol) + "  ");
        headerStockLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 22));

        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(headerStockLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createLeftStockPanel(String username) {//west
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(360, 0));//自动定高度
        panel.setBorder(BorderFactory.createTitledBorder("股票信息"));

        String[] columns = {"Name/Code", "Last", "%Chg"};//列标题
        Object[][] data = getStockDataFromDatabase();

        stockTableModel = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;//左侧股票信息只能选中，不能直接修改表格数据
            }
        };
        JTable table = new JTable(stockTableModel);
        table.setRowHeight(40);
        table.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        table.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, 18));

        // 点击左侧股票列表时，主界面的右上角、中间图表、右侧数据、财务页都跟着换
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {//确保真的有行被选中，防止鼠标‘按下’和‘抬起’触发二次事件
                String symbol = table.getValueAt(table.getSelectedRow(), 0).toString();//获取内容
                updateSelectedStock(symbol);//更新渲染
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);//滚动功能
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());

        cardLayout = new CardLayout();
        centerCardPanel = new JPanel(cardLayout);
        //独立页面整合
        centerCardPanel.add(createChartPage(), "CHART");
        centerCardPanel.add(createNewsPage(), "NEWS");

        financePagePanel = createFinancePage();
        centerCardPanel.add(financePagePanel, "FINANCE");

        userPagePanel = createUserPage();
        centerCardPanel.add(userPagePanel, "USER");

        wrapper.add(centerCardPanel, BorderLayout.CENTER);
        wrapper.add(createTradePanel(), BorderLayout.SOUTH);

        return wrapper;
    }

    private JPanel createChartPage() {//图表面板
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("图表"));

        // 中间图表标题也使用 currentSymbol
        chartTitleLabel = new JLabel("  " + currentSymbol + " 图表    " + getStockHeaderInfo(currentSymbol));
        chartTitleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
        panel.add(chartTitleLabel, BorderLayout.NORTH);

        chartCanvasPanel = new JPanel(new BorderLayout());
        chartCanvasPanel.setBackground(Color.WHITE);
        chartCanvasPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        refreshXChartPanel();//使用 XChart 绘制 K 线图，坐标轴交给 XChart 处理
        panel.add(chartCanvasPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createNewsPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("市场新闻"));

        String[] columns = {"标题", "影响行业", "影响幅度"};
        newsTableModel = new DefaultTableModel(getNewsDataFromDatabase(), columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;//新闻表只展示数据，不能在界面里直接改
            }
        };
        JTable table = new JTable(newsTableModel);
        table.setRowHeight(42);
        table.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        table.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, 18));

        JTextArea detailArea = new JTextArea("点击左侧新闻后，这里显示新闻详情。");
        detailArea.setLineWrap(true);
        detailArea.setEditable(false);
        detailArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        detailArea.setBorder(BorderFactory.createTitledBorder("新闻详情"));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                String title = table.getValueAt(table.getSelectedRow(), 0).toString();
                detailArea.setText(getNewsDetailFromDatabase(title));
            }
        });

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), new JScrollPane(detailArea));
        splitPane.setResizeWeight(0.65);
        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFinancePage() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 24, 24));
        panel.setBorder(BorderFactory.createTitledBorder(currentSymbol + " 财务报表"));

        Object[][] data = getFinanceDataFromDatabase(currentSymbol);

        for (Object[] row : data) {
            panel.add(createMetricCard(row[0].toString(), row[1].toString()));
        }

        return panel;
    }

    private JPanel createUserPage() {//用户界面
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("个人中心"));

        Object[][] data = getUserDataFromDatabase();

        JPanel infoPanel = new JPanel(new GridLayout(data.length, 2, 16, 16));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        for (Object[] row : data) {
            infoPanel.add(new JLabel(row[0].toString()));
            infoPanel.add(new JLabel(row[1].toString()));
        }

        JPanel passwordPanel = new JPanel(new GridLayout(4, 2, 16, 16));
        passwordPanel.setBorder(BorderFactory.createTitledBorder("修改密码"));

        JPasswordField oldPassword = new JPasswordField();
        JPasswordField newPassword = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();

        JButton changeButton = new JButton("确认修改");
        JButton logoutButton = new JButton("退出登录");

        changeButton.addActionListener(e -> {
            String oldPwd = new String(oldPassword.getPassword());
            String newPwd = new String(newPassword.getPassword());
            String confirmPwd = new String(confirmPassword.getPassword());

            if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "原密码、新密码、确认密码都不能为空");
                return;
            }

            if (!newPwd.equals(confirmPwd)) {
                JOptionPane.showMessageDialog(this, "两次输入的新密码不一致");
                return;
            }

            boolean success = changePassword(username, oldPwd, newPwd);
            if (success) {
                JOptionPane.showMessageDialog(this, "密码修改成功");
                oldPassword.setText("");
                newPassword.setText("");
                confirmPassword.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "原密码错误，修改失败");
            }
        });

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        passwordPanel.add(new JLabel("原密码："));
        passwordPanel.add(oldPassword);
        passwordPanel.add(new JLabel("新密码："));
        passwordPanel.add(newPassword);
        passwordPanel.add(new JLabel("确认新密码："));
        passwordPanel.add(confirmPassword);
        passwordPanel.add(changeButton);
        passwordPanel.add(logoutButton);

        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(passwordPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRightDataPanel() {//右侧数据栏
        rightDataPanel = new JPanel(new GridLayout(8, 1, 8, 8));
        rightDataPanel.setPreferredSize(new Dimension(320, 0));
        rightDataPanel.setBorder(BorderFactory.createTitledBorder("右侧数据栏"));

        fillRightData(currentSymbol);

        return rightDataPanel;
    }

    private JPanel createTradePanel() {//交易控制台
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 22));
        panel.setPreferredSize(new Dimension(0, 120));
        panel.setBorder(BorderFactory.createTitledBorder("交易控制台"));

        tradePriceField = new JTextField(8);
        JTextField quantityField = new JTextField(8);
        holdingQuantityLabel = new JLabel("当前持有：" + getCurrentHoldingQuantity(currentSymbol));
        JButton buyButton = new JButton("Limit Buy 限价买入");
        JButton sellButton = new JButton("Limit Sell 限价卖出");

        tradePriceField.setText(getCurrentPriceText(currentSymbol));

        buyButton.addActionListener(e -> executeTrade(true, tradePriceField.getText(), quantityField.getText()));
        sellButton.addActionListener(e -> executeTrade(false, tradePriceField.getText(), quantityField.getText()));

        panel.add(buyButton);
        panel.add(sellButton);
        panel.add(new JLabel("价格："));
        panel.add(tradePriceField);
        panel.add(new JLabel("数量："));
        panel.add(quantityField);
        panel.add(holdingQuantityLabel);

        return panel;
    }

    private JPanel createBottomPanel() {//底部股票资料显示
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(1920, 50));
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        bottomMarketLabel = new JLabel(getBottomMarketText());
        bottomMarketLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));

        panel.add(bottomMarketLabel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMetricCard(String title, String value) {//
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        JLabel titleLabel = new JLabel("  " + title);
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 30));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return panel;
    }

    private void showPage(String pageName) {
        cardLayout.show(centerCardPanel, pageName);
    }

    private void updateSelectedStock(String symbol) {
        currentSymbol = symbol;

        // 更新右上角股票信息
        headerStockLabel.setText(getStockHeaderInfo(currentSymbol) + "  ");

        // 更新中间图表标题和图表区域
        chartTitleLabel.setText("  " + currentSymbol + " 图表    " + getStockHeaderInfo(currentSymbol));
        if (holdingQuantityLabel != null) {
            holdingQuantityLabel.setText("当前持有：" + getCurrentHoldingQuantity(currentSymbol));
        }
        refreshXChartPanel();
        if (tradePriceField != null) {
            tradePriceField.setText(getCurrentPriceText(currentSymbol));//切换股票时同步交易价格
        }
        if (holdingQuantityLabel != null) {
            holdingQuantityLabel.setText("当前持有：" + getCurrentHoldingQuantity(currentSymbol));
        }

        // 更新右侧数据栏
        rightDataPanel.removeAll();
        fillRightData(currentSymbol);
        rightDataPanel.revalidate();
        rightDataPanel.repaint();

        // 更新财务页：因为财务页的标题和卡片内容都和股票有关，所以这里重建
        centerCardPanel.remove(financePagePanel);
        financePagePanel = createFinancePage();
        centerCardPanel.add(financePagePanel, "FINANCE");
        centerCardPanel.revalidate();
        centerCardPanel.repaint();
    }

    private void fillRightData(String symbol) {//右侧data填充
        String[] data = getRightDataFromDatabase(symbol);
        for (String item : data) {
            JLabel label = new JLabel(item);
            label.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
            rightDataPanel.add(label);
        }
    }

    private void ensureSeedData() {
        ensureMoreStocks();
        ensureNewsData();
        ensureFinanceData();
        ensureKLineData();
    }

    private void ensureMoreStocks() {
        // 股票基础数据已经放到 MySQL，详见 sql/seed_stocks_news.sql
    }

    private void ensureNewsData() {
        // 新闻基础数据已经放到 MySQL，详见 sql/seed_stocks_news.sql
    }

    private void ensureFinanceData() {
        String sql = "INSERT INTO financial_reports(stock_id, report_type, period_name, revenue, net_income, gross_margin, eps, pe_ratio, market_cap) " +
                "SELECT s.id, 'QUARTER', '2026 Q1', ?, ?, ?, ?, ?, ? FROM stocks s WHERE s.symbol = ? " +
                "AND NOT EXISTS (SELECT 1 FROM financial_reports fr WHERE fr.stock_id = s.id)";

        Object[][] rows = {
                {"AAPL", 90750, 23630, 0.462, 1.53, 29.8, 2900000},
                {"MSFT", 61860, 21940, 0.698, 2.94, 35.6, 3100000},
                {"NVDA", 26040, 14880, 0.760, 0.68, 58.2, 2950000},
                {"TSLA", 25500, 3100, 0.187, 1.25, 62.4, 820300}
        };

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (Object[] r : rows) {
                ps.setDouble(1, Double.parseDouble(r[1].toString()));
                ps.setDouble(2, Double.parseDouble(r[2].toString()));
                ps.setDouble(3, Double.parseDouble(r[3].toString()));
                ps.setDouble(4, Double.parseDouble(r[4].toString()));
                ps.setDouble(5, Double.parseDouble(r[5].toString()));
                ps.setDouble(6, Double.parseDouble(r[6].toString()));
                ps.setString(7, r[0].toString());
                ps.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void ensureKLineData() {
        String checkSql = "SELECT COUNT(*) FROM kline_bars";
        String stockSql =
                "SELECT s.id, q.current_price, q.volume " +
                "FROM stocks s JOIN stock_quotes q ON q.stock_id = s.id " +
                "WHERE q.quote_time = (SELECT MAX(q2.quote_time) FROM stock_quotes q2 WHERE q2.stock_id = s.id)";
        String insertSql = "INSERT INTO kline_bars(stock_id, interval_type, open_price, high_price, low_price, close_price, volume, bar_time) VALUES (?, '1m', ?, ?, ?, ?, ?, DATE_SUB(NOW(), INTERVAL ? MINUTE))";

        try (Connection conn = getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql);
                 ResultSet rs = checkPs.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= 120) {
                    return;//已经有足够的 K 线数据时不重复生成
                }
            }

            try (PreparedStatement stockPs = conn.prepareStatement(stockSql);
                 ResultSet rs = stockPs.executeQuery();
                 PreparedStatement insertPs = conn.prepareStatement(insertSql)) {

                while (rs.next()) {
                    int stockId = rs.getInt("id");
                    double price = rs.getDouble("current_price");
                    long baseVolume = Math.max(1000000L, rs.getLong("volume"));

                    for (int minute = 120; minute >= 1; minute--) {
                        double open = price * (1 + (random.nextDouble() - 0.5) * 0.08);
                        double close = open * (1 + (random.nextDouble() - 0.5) * 0.03);
                        double high = Math.max(open, close) * (1 + random.nextDouble() * 0.015);
                        double low = Math.min(open, close) * (1 - random.nextDouble() * 0.015);
                        long volume = (long) (baseVolume * (0.5 + random.nextDouble()));

                        insertPs.setInt(1, stockId);
                        insertPs.setDouble(2, open);
                        insertPs.setDouble(3, high);
                        insertPs.setDouble(4, low);
                        insertPs.setDouble(5, close);
                        insertPs.setLong(6, volume);
                        insertPs.setInt(7, minute);
                        insertPs.addBatch();
                    }
                }
                insertPs.executeBatch();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void maybeGenerateRealtimeNews() {
        if (random.nextInt(4) != 0) {
            return;
        }

        Object[][] samples = {
                {"实时快讯：云计算订单增长，软件股获得资金关注", "软件云服务", 0.0200},
                {"实时快讯：芯片出口需求提升，半导体板块拉升", "半导体", 0.0300},
                {"实时快讯：油价短线回落，能源股承压", "能源石油", -0.0200},
                {"实时快讯：零售销售数据改善，消费股走强", "零售消费", 0.0200}
        };

        Object[] row = samples[random.nextInt(samples.length)];
        String sql = "INSERT INTO market_news(title, content, effect_industry, effect_rate, news_time) VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, row[0].toString());
            ps.setString(2, "系统模拟的实时市场新闻，用于课程设计演示。");
            ps.setString(3, row[1].toString());
            ps.setDouble(4, Double.parseDouble(row[2].toString()));
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startMarketTimer() {
        marketTimer = new Timer(1000, e -> {
            if (replaySecond >= REPLAY_TOTAL_SECONDS) {
                marketTimer.stop();
                refreshMarketViews();
                JOptionPane.showMessageDialog(this, "今日 2 小时模拟交易已经收盘");
                return;
            }

            int oldReplayMinute = replayMinute;
            replaySecond += REPLAY_STEP_SECONDS;//真实比例：现实 1 秒推进 1 个模拟秒
            replayMinute = Math.min(replaySecond / REPLAY_BAR_SECONDS, REPLAY_TOTAL_BARS - 1);
            uiRefreshCount++;

            if (bottomMarketLabel != null) {
                bottomMarketLabel.setText(getBottomMarketText());//每秒只更新时间，不重复查数据库
            }

            if (oldReplayMinute != replayMinute) {
                refreshLightMarketViews();//每 30 秒进入下一根 K 线时再刷新行情数据
                refreshStockTableView();
                refreshXChartPanel();
            }
            if (uiRefreshCount % 30 == 0) {
                refreshNewsTableView();
            }
            if (uiRefreshCount % 60 == 0) {
                refreshUserPage();
            }
        });
        marketTimer.start();
    }

    private void stopMarketRefresh() {
        if (marketTimer != null) {
            marketTimer.stop();
            marketTimer = null;
        }
    }

    private void refreshLightMarketViews() {
        headerStockLabel.setText(getStockHeaderInfo(currentSymbol) + "  ");
        if (tradePriceField != null) {
            tradePriceField.setText(getCurrentPriceText(currentSymbol));
        }
        if (holdingQuantityLabel != null) {
            holdingQuantityLabel.setText("当前持有数量：" + getCurrentHoldingQuantity(currentSymbol));
        }
        if (rightDataPanel != null) {
            rightDataPanel.removeAll();
            fillRightData(currentSymbol);
            rightDataPanel.revalidate();
            rightDataPanel.repaint();
        }
        if (bottomMarketLabel != null) {
            bottomMarketLabel.setText(getBottomMarketText());
        }
    }

    private void refreshStockTableView() {
        if (stockTableModel != null) {
            stockTableModel.setDataVector(getStockDataFromDatabase(), new Object[]{"Name/Code", "Last", "%Chg"});
        }
    }

    private void refreshNewsTableView() {
        if (newsTableModel != null) {
            newsTableModel.setDataVector(getNewsDataFromDatabase(), new Object[]{"标题", "影响行业", "影响幅度"});
        }
    }

    private void refreshMarketViews() {
        refreshStockTableView();
        refreshNewsTableView();
        refreshLightMarketViews();
        refreshXChartPanel();
    }

    private String getBottomMarketText() {
        double dow = 49500 + random.nextDouble() * 500 - 250;
        double nasdaq = 22900 + random.nextDouble() * 350 - 175;
        double sp = 6880 + random.nextDouble() * 120 - 60;
        double russell = 2380 + random.nextDouble() * 80 - 40;
        double vix = 13 + random.nextDouble() * 5;
        int hour = 9 + (30 + replaySecond / 60) / 60;
        int minute = (30 + replaySecond / 60) % 60;
        int second = replaySecond % 60;
        return String.format("  DOW: %.2f    NASDAQ: %.2f    S&P500: %.2f    RUSSELL2000: %.2f    VIX: %.2f    模拟时间 2026-06-05 %02d:%02d:%02d",
                dow, nasdaq, sp, russell, vix, hour, minute, second);
    }

    // 查当前用户交易数量最多的股票
    // transactions 为空时，说明用户还没有交易过，就默认显示 TSLA
    private String getMostTradedStockSymbol(String username) {
        String sql =
                "SELECT s.symbol " +
                "FROM transactions t " +
                "JOIN users u ON t.user_id = u.id " +
                "JOIN stocks s ON t.stock_id = s.id " +
                "WHERE u.username = ? " +
                "GROUP BY s.id, s.symbol " +
                "ORDER BY SUM(t.quantity) DESC " +
                "LIMIT 1";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("symbol");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "TSLA";
    }

    // 右上角显示用：例如 TSLA 180.00
    private String getStockHeaderInfo(String symbol) {
        KLineBar bar = getCurrentReplayBar(symbol);
        if (bar != null) {
            return symbol + " " + String.format("%.2f", bar.closePrice);
        }
        return symbol + " -";
    }

    private Object[][] getStockDataFromDatabase() {
        List<Object[]> list = new ArrayList<>();
        for (Map.Entry<String, StockBasic> entry : stockBasicMap.entrySet()) {
            List<KLineBar> bars = replayKLineMap.get(entry.getKey());
            KLineBar current = getCurrentReplayBar(entry.getKey());
            if (bars == null || bars.isEmpty() || current == null) {
                continue;
            }
            KLineBar first = bars.get(0);
            double changePercent = first.openPrice == 0 ? 0 : (current.closePrice - first.openPrice) / first.openPrice * 100;
            list.add(new Object[]{
                    entry.getKey(),
                    String.format("%.2f", current.closePrice),
                    String.format("%.2f%%", changePercent)
            });
        }
        return list.toArray(new Object[0][]);
    }

    private String[] getRightDataFromDatabase(String symbol) {
        StockBasic stock = stockBasicMap.get(symbol);
        List<KLineBar> bars = replayKLineMap.get(symbol);
        KLineBar current = getCurrentReplayBar(symbol);
        if (stock == null || bars == null || bars.isEmpty() || current == null) {
            return new String[]{"暂无数据", "-", "-", "-", "-", "-", "-", "-"};
        }

        KLineBar first = bars.get(0);
        double changePercent = first.openPrice == 0 ? 0 : (current.closePrice - first.openPrice) / first.openPrice * 100;
        return new String[]{
                stock.symbol + "  " + stock.name,
                "行业：" + stock.industry,
                "当前价：" + String.format("%.2f", current.closePrice),
                "涨跌幅：" + String.format("%.2f%%", changePercent),
                "开盘：" + String.format("%.2f", first.openPrice),
                "最高：" + String.format("%.2f", current.highPrice),
                "最低：" + String.format("%.2f", current.lowPrice),
                "成交：" + current.volume
        };
    }

    private void refreshXChartPanel() {
        if (chartCanvasPanel == null) {
            return;
        }

        chartCanvasPanel.removeAll();
        OHLCChart chart = createXChart(currentSymbol);
        chartCanvasPanel.add(new XChartPanel<>(chart), BorderLayout.CENTER);
        chartCanvasPanel.revalidate();
        chartCanvasPanel.repaint();
    }

    private OHLCChart createXChart(String symbol) {
        List<Object[]> bars = getKLineBarObjectsFromDatabase(symbol);

        OHLCChart chart = new OHLCChartBuilder()
                .width(900)
                .height(520)
                .title(symbol + " K线图")
                .xAxisTitle("时间")
                .yAxisTitle("价格(USD)")
                .build();

        chart.getStyler().setLegendVisible(false);
        chart.getStyler().setDatePattern("HH:mm:ss");

        if (bars.isEmpty()) {
            chart.addSeries(symbol, new double[]{1, 2}, new double[]{1, 1});
            return chart;
        }

        List<Date> xData = new ArrayList<>();
        List<Double> openData = new ArrayList<>();
        List<Double> highData = new ArrayList<>();
        List<Double> lowData = new ArrayList<>();
        List<Double> closeData = new ArrayList<>();

        for (Object[] bar : bars) {
            xData.add((Date) bar[0]);
            openData.add((Double) bar[1]);
            highData.add((Double) bar[2]);
            lowData.add((Double) bar[3]);
            closeData.add((Double) bar[4]);
        }

        OHLCSeries series = chart.addSeries(symbol, xData, openData, highData, lowData, closeData);
        series.setOhlcSeriesRenderStyle(OHLCSeries.OHLCSeriesRenderStyle.Candle);
        series.setUpColor(new Color(190, 40, 40));
        series.setDownColor(new Color(30, 130, 70));

        return chart;
    }

    private List<Object[]> getKLineBarObjectsFromDatabase(String symbol) {
        List<Object[]> list = new ArrayList<>();
        List<KLineBar> bars = replayKLineMap.get(symbol);
        if (bars == null || bars.isEmpty()) {
            return list;
        }

        int end = Math.min(replayMinute, bars.size() - 1);
        for (int i = 0; i <= end; i++) {
            KLineBar bar = bars.get(i);
            list.add(new Object[]{
                    bar.barTime,
                    bar.openPrice,
                    bar.highPrice,
                    bar.lowPrice,
                    bar.closePrice
            });
        }
        return list;
    }

    private Object[][] getNewsDataFromDatabase() {
        String sql =
                "SELECT title, effect_industry, effect_rate " +
                "FROM market_news " +
                "ORDER BY news_time DESC " +
                "LIMIT 20";

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = getConnection();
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

    private String getNewsDetailFromDatabase(String title) {
        String sql = "SELECT title, content, effect_industry, effect_rate, news_time FROM market_news WHERE title = ? LIMIT 1";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "标题：" + rs.getString("title") + "\n\n"
                            + "内容：" + rs.getString("content") + "\n\n"
                            + "影响行业：" + rs.getString("effect_industry") + "\n"
                            + "影响幅度：" + String.format("%.2f%%", rs.getDouble("effect_rate") * 100) + "\n"
                            + "发布时间：" + rs.getString("news_time");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "新闻详情读取失败";
    }

    private Object[][] getFinanceDataFromDatabase(String symbol) {
        String sql =
                "SELECT revenue, net_income, gross_margin, eps, pe_ratio, market_cap " +
                "FROM financial_reports fr " +
                "JOIN stocks s ON fr.stock_id = s.id " +
                "WHERE s.symbol = ? " +
                "ORDER BY fr.created_at DESC " +
                "LIMIT 1";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, symbol);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[][]{
                            {"季度收入", "$" + String.format("%.2f", rs.getDouble("revenue"))},
                            {"净利润", "$" + String.format("%.2f", rs.getDouble("net_income"))},
                            {"毛利率", String.format("%.2f%%", rs.getDouble("gross_margin"))},
                            {"EPS", String.format("%.2f", rs.getDouble("eps"))},
                            {"PE", String.format("%.2f", rs.getDouble("pe_ratio"))},
                            {"市值", "$" + String.format("%.2f", rs.getDouble("market_cap"))}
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

    private Object[][] getUserDataFromDatabase() {
        String sql = "SELECT cash, initial_cash FROM users WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double cash = rs.getDouble("cash");
                    double initialCash = rs.getDouble("initial_cash");
                    double holdingValue = getHoldingMarketValue(conn, username);
                    double totalAsset = cash + holdingValue;
                    double totalProfit = totalAsset - initialCash;

                    return new Object[][]{
                            {"用户名：", username},
                            {"当前现金：", "$" + String.format("%.2f", cash)},
                            {"持仓市值：", "$" + String.format("%.2f", holdingValue)},
                            {"总资产：", "$" + String.format("%.2f", totalAsset)},
                            {"总盈亏：", formatDollar(totalProfit)},
                            {"说明：", "区间盈亏已隐藏，当前只显示总盈亏"}
                    };
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new Object[][]{{"用户数据：", "读取失败"}};
    }

    private void refreshMarketByAlgorithm() {
        String sql =
                "SELECT s.id, s.symbol, s.industry, q.current_price " +
                "FROM stocks s " +
                "JOIN stock_quotes q ON q.stock_id = s.id " +
                "WHERE q.quote_time = (SELECT MAX(q2.quote_time) FROM stock_quotes q2 WHERE q2.stock_id = s.id)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int stockId = rs.getInt("id");
                String industry = rs.getString("industry");
                double oldPrice = rs.getDouble("current_price");
                double eventRate = getLatestEventRate(conn, industry);
                double randomRate = getIndustryRandomRate(industry);
                double finalRate = Math.max(-0.10, Math.min(0.10, randomRate + eventRate));
                double newPrice = Math.max(1.0, oldPrice * (1 + finalRate));
                double open = oldPrice;
                double high = Math.max(open, newPrice) * (1 + Math.random() * 0.02);
                double low = Math.min(open, newPrice) * (1 - Math.random() * 0.02);
                long volume = 1000000L + (long) (Math.random() * 120000000L);

                insertQuoteAndKLine(conn, stockId, oldPrice, newPrice, finalRate, open, high, low, volume);
            }
        } catch (Exception e) {
            e.printStackTrace();//后台每秒刷新失败时只打印日志，避免弹窗卡住主界面
        }
    }

    private double getLatestEventRate(Connection conn, String industry) throws SQLException {
        String sql = "SELECT effect_rate FROM market_news WHERE effect_industry = ? ORDER BY news_time DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, industry);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("effect_rate");
                }
            }
        }
        return 0;
    }

    private double getIndustryRandomRate(String industry) {
        double min = -0.05;
        double max = 0.05;
        if ("半导体".equals(industry)) {
            min = -0.08;
            max = 0.08;
        } else if ("新能源汽车".equals(industry)) {
            min = -0.07;
            max = 0.07;
        } else if ("能源石油".equals(industry)) {
            min = -0.06;
            max = 0.06;
        } else if ("金融银行".equals(industry) || "医药健康".equals(industry)) {
            min = -0.03;
            max = 0.03;
        }
        return min + Math.random() * (max - min);
    }

    private void insertQuoteAndKLine(Connection conn, int stockId, double oldPrice, double newPrice, double finalRate, double open, double high, double low, long volume) throws SQLException {
        String quoteSql = "INSERT INTO stock_quotes(stock_id, current_price, change_amount, change_percent, open_price, high_price, low_price, previous_close, volume) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(quoteSql)) {
            ps.setInt(1, stockId);
            ps.setDouble(2, newPrice);
            ps.setDouble(3, newPrice - oldPrice);
            ps.setDouble(4, finalRate * 100);
            ps.setDouble(5, open);
            ps.setDouble(6, high);
            ps.setDouble(7, low);
            ps.setDouble(8, oldPrice);
            ps.setLong(9, volume);
            ps.executeUpdate();
        }

        String klineSql = "INSERT INTO kline_bars(stock_id, interval_type, open_price, high_price, low_price, close_price, volume, bar_time) VALUES (?, '1m', ?, ?, ?, ?, ?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(klineSql)) {
            ps.setInt(1, stockId);
            ps.setDouble(2, open);
            ps.setDouble(3, high);
            ps.setDouble(4, low);
            ps.setDouble(5, newPrice);
            ps.setLong(6, volume);
            ps.executeUpdate();
        }
    }

    private int getCurrentHoldingQuantity(String symbol) {
        String sql =
                "SELECT COALESCE(h.quantity, 0) AS quantity " +
                "FROM users u " +
                "JOIN stocks s ON s.symbol = ? " +
                "LEFT JOIN holdings h ON h.user_id = u.id AND h.stock_id = s.id " +
                "WHERE u.username = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, symbol);
            ps.setString(2, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private String getCurrentPriceText(String symbol) {
        KLineBar bar = getCurrentReplayBar(symbol);
        return bar == null ? "" : String.format("%.2f", bar.closePrice);
    }

    // 买入/卖出都放在一个方法里处理，避免两个按钮写重复代码
    private void executeTrade(boolean buy, String priceText, String quantityText) {
        double price;
        int quantity;

        try {
            price = priceText == null || priceText.trim().isEmpty()
                    ? Double.parseDouble(getCurrentPriceText(currentSymbol))
                    : Double.parseDouble(priceText.trim());
            quantity = Integer.parseInt(quantityText.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "价格和数量必须是合法数字");
            return;
        }

        if (price <= 0 || quantity <= 0) {
            JOptionPane.showMessageDialog(this, "价格和数量必须大于 0");
            return;
        }

        String type = buy ? "BUY" : "SELL";
        double amount = price * quantity;

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try {
                int userId = getUserId(conn, username);
                int stockId = getStockId(conn, currentSymbol);

                if (buy) {
                    double cash = getUserCash(conn, userId);
                    if (cash < amount) {
                        JOptionPane.showMessageDialog(this, "现金不足，无法买入");
                        conn.rollback();
                        return;
                    }
                    updateUserCash(conn, userId, cash - amount);
                    addHolding(conn, userId, stockId, quantity, price);
                } else {
                    int holdingQuantity = getHoldingQuantity(conn, userId, stockId);
                    if (holdingQuantity < quantity) {
                        JOptionPane.showMessageDialog(this, "持仓不足，无法卖出");
                        conn.rollback();
                        return;
                    }
                    double cash = getUserCash(conn, userId);
                    updateUserCash(conn, userId, cash + amount);
                    reduceHolding(conn, userId, stockId, quantity);
                }

                insertTransaction(conn, userId, stockId, type, price, quantity, amount);
                conn.commit();

                JOptionPane.showMessageDialog(this, (buy ? "买入" : "卖出") + "成功：" + currentSymbol + " x " + quantity);
                refreshUserPage();
            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "交易失败：" + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "数据库连接失败：" + e.getMessage());
        }
    }

    private int getUserId(Connection conn, String username) throws SQLException {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        throw new SQLException("用户不存在");
    }

    private int getStockId(Connection conn, String symbol) throws SQLException {
        String sql = "SELECT id FROM stocks WHERE symbol = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, symbol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        throw new SQLException("股票不存在");
    }

    private double getUserCash(Connection conn, int userId) throws SQLException {
        String sql = "SELECT cash FROM users WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("cash");
                }
            }
        }
        throw new SQLException("用户现金读取失败");
    }

    private void updateUserCash(Connection conn, int userId, double cash) throws SQLException {
        String sql = "UPDATE users SET cash = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, cash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private int getHoldingQuantity(Connection conn, int userId, int stockId) throws SQLException {
        String sql = "SELECT quantity FROM holdings WHERE user_id = ? AND stock_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity");
                }
            }
        }
        return 0;
    }

    private void addHolding(Connection conn, int userId, int stockId, int quantity, double price) throws SQLException {
        String selectSql = "SELECT quantity, avg_price FROM holdings WHERE user_id = ? AND stock_id = ?";
        String insertSql = "INSERT INTO holdings(user_id, stock_id, quantity, avg_price) VALUES (?, ?, ?, ?)";
        String updateSql = "UPDATE holdings SET quantity = ?, avg_price = ?, updated_at = NOW() WHERE user_id = ? AND stock_id = ?";

        try (PreparedStatement selectPs = conn.prepareStatement(selectSql)) {
            selectPs.setInt(1, userId);
            selectPs.setInt(2, stockId);
            try (ResultSet rs = selectPs.executeQuery()) {
                if (rs.next()) {
                    int oldQuantity = rs.getInt("quantity");
                    double oldAvg = rs.getDouble("avg_price");
                    int newQuantity = oldQuantity + quantity;
                    double newAvg = (oldQuantity * oldAvg + quantity * price) / newQuantity;

                    try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                        updatePs.setInt(1, newQuantity);
                        updatePs.setDouble(2, newAvg);
                        updatePs.setInt(3, userId);
                        updatePs.setInt(4, stockId);
                        updatePs.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                        insertPs.setInt(1, userId);
                        insertPs.setInt(2, stockId);
                        insertPs.setInt(3, quantity);
                        insertPs.setDouble(4, price);
                        insertPs.executeUpdate();
                    }
                }
            }
        }
    }

    private void reduceHolding(Connection conn, int userId, int stockId, int quantity) throws SQLException {
        int oldQuantity = getHoldingQuantity(conn, userId, stockId);
        int newQuantity = oldQuantity - quantity;

        if (newQuantity == 0) {
            String deleteSql = "DELETE FROM holdings WHERE user_id = ? AND stock_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, stockId);
                ps.executeUpdate();
            }
        } else {
            String updateSql = "UPDATE holdings SET quantity = ?, updated_at = NOW() WHERE user_id = ? AND stock_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, newQuantity);
                ps.setInt(2, userId);
                ps.setInt(3, stockId);
                ps.executeUpdate();
            }
        }
    }

    private void insertTransaction(Connection conn, int userId, int stockId, String type, double price, int quantity, double amount) throws SQLException {
        String sql = "INSERT INTO transactions(user_id, stock_id, type, price, quantity, amount) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            ps.setString(3, type);
            ps.setDouble(4, price);
            ps.setInt(5, quantity);
            ps.setDouble(6, amount);
            ps.executeUpdate();
        }
    }

    private double getHoldingMarketValue(Connection conn, String username) throws SQLException {
        String sql =
                "SELECT COALESCE(SUM(h.quantity * q.current_price), 0) AS market_value " +
                "FROM holdings h " +
                "JOIN users u ON h.user_id = u.id " +
                "JOIN stocks s ON h.stock_id = s.id " +
                "JOIN stock_quotes q ON q.stock_id = s.id " +
                "WHERE u.username = ? " +
                "AND q.quote_time = (SELECT MAX(q2.quote_time) FROM stock_quotes q2 WHERE q2.stock_id = s.id)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("market_value");
                }
            }
        }
        return 0;
    }

    // 当前数据库还没有资产快照表，所以这里先按区间交易现金流估算盈亏，后续可升级为 asset_snapshots
    private double getPeriodTradeCashFlow(Connection conn, String username, int days) throws SQLException {
        String sql =
                "SELECT COALESCE(SUM(CASE WHEN t.type = 'SELL' THEN t.amount ELSE -t.amount END), 0) AS pnl " +
                "FROM transactions t " +
                "JOIN users u ON t.user_id = u.id " +
                "WHERE u.username = ? AND t.created_at >= DATE_SUB(NOW(), INTERVAL ? DAY)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, days);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("pnl");
                }
            }
        }
        return 0;
    }

    private String formatDollar(double value) {
        return (value >= 0 ? "+$" : "-$") + String.format("%.2f", Math.abs(value));
    }

    private void refreshUserPage() {
        if (userPagePanel != null) {
            centerCardPanel.remove(userPagePanel);
        }
        userPagePanel = createUserPage();
        centerCardPanel.add(userPagePanel, "USER");
        centerCardPanel.revalidate();
        centerCardPanel.repaint();
    }

    // 修改密码：必须输入原密码，原密码正确才允许更新
    private boolean changePassword(String username, String oldPassword, String newPassword) {
        String checkSql = "SELECT id FROM users WHERE username = ? AND password = ?";
        String updateSql = "UPDATE users SET password = ? WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, username);
            checkPs.setString(2, oldPassword);

            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
            }

            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setString(1, newPassword);
                updatePs.setString(2, username);
                return updatePs.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

