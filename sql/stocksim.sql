-- StockSim 股票虚拟投资模拟系统数据库脚本
-- 说明：本文件已整理为中文注释版本，去除了 MySQL dump 生成的机器注释。
-- 使用顺序：先执行本文件建库建表，再运行 process/SeedReplayKlineData.java 生成 2 小时 K 线数据。

CREATE DATABASE IF NOT EXISTS `stocksim` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `stocksim`;
SET NAMES utf8mb4;

-- 一、重建数据表：先关闭外键检查，避免删除顺序受外键限制
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `transactions`;
DROP TABLE IF EXISTS `holdings`;
DROP TABLE IF EXISTS `financial_reports`;
DROP TABLE IF EXISTS `market_news`;
DROP TABLE IF EXISTS `kline_bars`;
DROP TABLE IF EXISTS `stock_quotes`;
DROP TABLE IF EXISTS `stocks`;
DROP TABLE IF EXISTS `users`;
SET FOREIGN_KEY_CHECKS = 1;

-- 二、用户表：保存登录账号、角色、现金和账户状态
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '用户编号',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码，课程设计中使用明文保存',
  `role` varchar(20) NOT NULL DEFAULT 'user' COMMENT '角色：admin 或 user',
  `cash` decimal(15,2) NOT NULL DEFAULT 100000.00 COMMENT '当前现金，单位美元',
  `initial_cash` decimal(15,2) NOT NULL DEFAULT 100000.00 COMMENT '初始资金，单位美元',
  `status` varchar(20) NOT NULL DEFAULT 'active' COMMENT '账号状态',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 三、股票基础表：保存股票代码、名称、行业和启用状态
CREATE TABLE `stocks` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '股票编号',
  `symbol` varchar(20) NOT NULL COMMENT '股票代码',
  `name` varchar(100) NOT NULL COMMENT '股票名称',
  `industry` varchar(50) NOT NULL COMMENT '所属行业',
  `status` varchar(20) NOT NULL DEFAULT 'active' COMMENT '股票状态',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stocks_symbol` (`symbol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 四、行情快照表：保存每只股票当前展示用的行情快照
CREATE TABLE `stock_quotes` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '行情编号',
  `stock_id` int NOT NULL COMMENT '股票编号',
  `current_price` decimal(12,2) NOT NULL COMMENT '当前价格',
  `change_amount` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '涨跌额',
  `change_percent` decimal(8,4) NOT NULL DEFAULT 0.0000 COMMENT '涨跌幅百分比',
  `open_price` decimal(12,2) DEFAULT NULL COMMENT '开盘价',
  `high_price` decimal(12,2) DEFAULT NULL COMMENT '最高价',
  `low_price` decimal(12,2) DEFAULT NULL COMMENT '最低价',
  `previous_close` decimal(12,2) DEFAULT NULL COMMENT '昨收价或回放起始价',
  `volume` bigint DEFAULT 0 COMMENT '成交量',
  `quote_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '行情时间',
  PRIMARY KEY (`id`),
  KEY `idx_stock_quotes_stock_id` (`stock_id`),
  CONSTRAINT `fk_stock_quotes_stock` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 五、K 线表：保存预制的开高低收数据；大批量数据由 Java 工具生成
CREATE TABLE `kline_bars` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'K线编号',
  `stock_id` int NOT NULL COMMENT '股票编号',
  `interval_type` varchar(20) NOT NULL COMMENT 'K线周期，例如 1s、1m',
  `open_price` decimal(12,2) NOT NULL COMMENT '开盘价',
  `high_price` decimal(12,2) NOT NULL COMMENT '最高价',
  `low_price` decimal(12,2) NOT NULL COMMENT '最低价',
  `close_price` decimal(12,2) NOT NULL COMMENT '收盘价',
  `volume` bigint NOT NULL DEFAULT 0 COMMENT '成交量',
  `bar_time` datetime NOT NULL COMMENT 'K线时间',
  PRIMARY KEY (`id`),
  KEY `idx_kline_stock_time` (`stock_id`, `bar_time`),
  CONSTRAINT `fk_kline_stock` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 六、新闻表：保存模拟美国市场新闻和行业影响幅度
CREATE TABLE `market_news` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '新闻编号',
  `title` varchar(200) NOT NULL COMMENT '新闻标题',
  `content` text COMMENT '新闻正文',
  `effect_industry` varchar(50) DEFAULT NULL COMMENT '影响行业',
  `effect_rate` decimal(8,4) DEFAULT 0.0000 COMMENT '影响幅度，例如 0.03 表示 +3%',
  `news_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '新闻时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 七、财务报表表：保存季度收入、净利润、毛利率、EPS、PE、市值等指标
CREATE TABLE `financial_reports` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '财务记录编号',
  `stock_id` int NOT NULL COMMENT '股票编号',
  `report_type` varchar(20) NOT NULL COMMENT '报表类型',
  `period_name` varchar(50) NOT NULL COMMENT '报告期间',
  `revenue` decimal(15,2) DEFAULT NULL COMMENT '收入',
  `net_income` decimal(15,2) DEFAULT NULL COMMENT '净利润',
  `gross_margin` decimal(8,4) DEFAULT NULL COMMENT '毛利率',
  `eps` decimal(10,2) DEFAULT NULL COMMENT '每股收益',
  `pe_ratio` decimal(10,2) DEFAULT NULL COMMENT '市盈率',
  `market_cap` decimal(18,2) DEFAULT NULL COMMENT '市值',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_financial_stock_id` (`stock_id`),
  CONSTRAINT `fk_financial_stock` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 八、持仓表：保存用户当前持有的股票数量和平均成本
CREATE TABLE `holdings` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '持仓编号',
  `user_id` int NOT NULL COMMENT '用户编号',
  `stock_id` int NOT NULL COMMENT '股票编号',
  `quantity` int NOT NULL DEFAULT 0 COMMENT '持仓数量',
  `avg_price` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '平均成本',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_holding_user_stock` (`user_id`, `stock_id`),
  KEY `idx_holdings_stock_id` (`stock_id`),
  CONSTRAINT `fk_holdings_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_holdings_stock` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 九、交易记录表：保存每次买入或卖出的成交记录
CREATE TABLE `transactions` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '交易编号',
  `user_id` int NOT NULL COMMENT '用户编号',
  `stock_id` int NOT NULL COMMENT '股票编号',
  `type` varchar(10) NOT NULL COMMENT '交易类型：BUY 或 SELL',
  `price` decimal(12,2) NOT NULL COMMENT '成交价格',
  `quantity` int NOT NULL COMMENT '成交数量',
  `amount` decimal(15,2) NOT NULL COMMENT '成交金额',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '交易时间',
  PRIMARY KEY (`id`),
  KEY `idx_transactions_user_id` (`user_id`),
  KEY `idx_transactions_stock_id` (`stock_id`),
  CONSTRAINT `fk_transactions_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_transactions_stock` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 十、初始化用户数据
INSERT INTO `users` (`username`, `password`, `role`, `cash`, `initial_cash`, `status`) VALUES
  ('admin', '123456', 'admin', 100000.00, 100000.00, 'active'),
  ('user1', '123456', 'user', 100000.00, 100000.00, 'active');

-- 十一、初始化股票基础数据
INSERT INTO `stocks` (`symbol`, `name`, `industry`, `status`) VALUES
  ('AAPL', 'Apple Inc.', '科技消费', 'active'),
  ('MSFT', 'Microsoft Corp.', '软件云服务', 'active'),
  ('NVDA', 'NVIDIA Corp.', '半导体', 'active'),
  ('TSLA', 'Tesla Inc.', '新能源汽车', 'active'),
  ('AMZN', 'Amazon.com Inc.', '电商云服务', 'active'),
  ('JPM', 'JPMorgan Chase', '金融银行', 'active'),
  ('XOM', 'Exxon Mobil', '能源石油', 'active'),
  ('PFE', 'Pfizer Inc.', '医药健康', 'active'),
  ('META', 'Meta Platforms Inc.', '科技消费', 'active'),
  ('GOOGL', 'Alphabet Inc.', '软件云服务', 'active'),
  ('NFLX', 'Netflix Inc.', '娱乐传媒', 'active'),
  ('AMD', 'Advanced Micro Devices', '半导体', 'active'),
  ('INTC', 'Intel Corp.', '半导体', 'active'),
  ('DIS', 'Walt Disney Co.', '娱乐传媒', 'active'),
  ('BAC', 'Bank of America', '金融银行', 'active'),
  ('V', 'Visa Inc.', '金融支付', 'active'),
  ('WMT', 'Walmart Inc.', '零售消费', 'active'),
  ('COST', 'Costco Wholesale', '零售消费', 'active'),
  ('NKE', 'Nike Inc.', '消费品牌', 'active'),
  ('BA', 'Boeing Co.', '航空工业', 'active'),
  ('ORCL', 'Oracle Corp.', '软件云服务', 'active'),
  ('CRM', 'Salesforce Inc.', '软件云服务', 'active'),
  ('QCOM', 'Qualcomm Inc.', '半导体', 'active');

-- 十二、初始化行情快照数据；K线回放数据后续由 SeedReplayKlineData.java 生成
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 190.00, 0.00, 0.0000, 190.00, 190.00, 190.00, 190.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'AAPL';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 420.00, 0.00, 0.0000, 420.00, 420.00, 420.00, 420.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'MSFT';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 120.00, 0.00, 0.0000, 120.00, 120.00, 120.00, 120.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'NVDA';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 180.00, 0.00, 0.0000, 180.00, 180.00, 180.00, 180.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'TSLA';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 185.00, 0.00, 0.0000, 185.00, 185.00, 185.00, 185.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'AMZN';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 200.00, 0.00, 0.0000, 200.00, 200.00, 200.00, 200.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'JPM';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 115.00, 0.00, 0.0000, 115.00, 115.00, 115.00, 115.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'XOM';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 30.00, 0.00, 0.0000, 30.00, 30.00, 30.00, 30.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'PFE';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 510.00, 0.00, 0.0000, 510.00, 510.00, 510.00, 510.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'META';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 175.00, 0.00, 0.0000, 175.00, 175.00, 175.00, 175.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'GOOGL';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 650.00, 0.00, 0.0000, 650.00, 650.00, 650.00, 650.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'NFLX';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 160.00, 0.00, 0.0000, 160.00, 160.00, 160.00, 160.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'AMD';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 32.00, 0.00, 0.0000, 32.00, 32.00, 32.00, 32.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'INTC';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 105.00, 0.00, 0.0000, 105.00, 105.00, 105.00, 105.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'DIS';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 42.00, 0.00, 0.0000, 42.00, 42.00, 42.00, 42.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'BAC';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 280.00, 0.00, 0.0000, 280.00, 280.00, 280.00, 280.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'V';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 68.00, 0.00, 0.0000, 68.00, 68.00, 68.00, 68.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'WMT';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 820.00, 0.00, 0.0000, 820.00, 820.00, 820.00, 820.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'COST';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 92.00, 0.00, 0.0000, 92.00, 92.00, 92.00, 92.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'NKE';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 185.00, 0.00, 0.0000, 185.00, 185.00, 185.00, 185.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'BA';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 140.00, 0.00, 0.0000, 140.00, 140.00, 140.00, 140.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'ORCL';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 255.00, 0.00, 0.0000, 255.00, 255.00, 255.00, 255.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'CRM';
INSERT INTO `stock_quotes` (`stock_id`, `current_price`, `change_amount`, `change_percent`, `open_price`, `high_price`, `low_price`, `previous_close`, `volume`, `quote_time`) SELECT `id`, 205.00, 0.00, 0.0000, 205.00, 205.00, 205.00, 205.00, 10000000, '2026-06-05 09:30:00' FROM `stocks` WHERE `symbol` = 'QCOM';

-- 十三、初始化市场新闻数据
INSERT INTO `market_news` (`title`, `content`, `effect_industry`, `effect_rate`, `news_time`) VALUES
  ('美联储释放降息信号，成长股情绪回暖', '市场预期利率下行，科技股估值压力缓解。', '科技消费', 0.0400, '2026-06-05 09:30:00'),
  ('美国 CPI 高于预期，市场担忧利率维持高位', '通胀数据高于预期，高估值成长股承压。', '软件云服务', -0.0300, '2026-06-05 09:30:00'),
  ('AI 芯片需求强劲，数据中心订单增加', 'AI 服务器需求持续增长，半导体板块走强。', '半导体', 0.0600, '2026-06-05 09:30:00'),
  ('原油库存下降，能源板块走强', '美国原油库存下降，油价上涨带动能源股。', '能源石油', 0.0400, '2026-06-05 09:30:00'),
  ('实时快讯：大型银行财报好于预期', '银行净息差改善，金融银行板块获得资金关注。', '金融银行', 0.0300, '2026-06-05 09:30:00'),
  ('美国零售销售数据改善，消费股走强', '零售消费回暖，线下零售和电商公司获得资金流入。', '零售消费', 0.0200, '2026-06-05 09:30:00'),
  ('云计算企业订单增长，软件板块反弹', '企业云迁移需求继续增加，软件云服务板块表现较强。', '软件云服务', 0.0250, '2026-06-05 09:30:00'),
  ('新能源汽车交付低于预期，汽车股承压', '市场担心价格战影响利润率，新能源汽车行业短线下跌。', '新能源汽车', -0.0350, '2026-06-05 09:30:00'),
  ('半导体库存周期改善，芯片股继续活跃', '机构认为库存压力缓解，半导体行业估值修复。', '半导体', 0.0300, '2026-06-05 09:30:00'),
  ('美元指数走强，跨国科技公司承压', '美元走强可能影响海外收入折算，科技消费板块短线承压。', '科技消费', -0.0200, '2026-06-05 09:30:00'),
  ('油价受地缘风险推动上涨，能源股受益', '国际油价上涨改善能源企业利润预期。', '能源石油', 0.0300, '2026-06-05 09:30:00'),
  ('医保支出预期上调，医药健康板块走强', '防御性资金流入医药健康行业。', '医药健康', 0.0200, '2026-06-05 09:30:00'),
  ('航空订单恢复，航空工业板块上行', '制造和交付节奏改善，航空工业板块获得关注。', '航空工业', 0.0250, '2026-06-05 09:30:00'),
  ('支付网络交易量增长，金融支付板块上涨', '消费支付数据强于预期，金融支付公司表现较好。', '金融支付', 0.0200, '2026-06-05 09:30:00'),
  ('流媒体订阅增长，娱乐传媒板块反弹', '广告和订阅收入改善，娱乐传媒行业短线走强。', '娱乐传媒', 0.0200, '2026-06-05 09:30:00');

-- 十四、初始化财务报表数据
INSERT INTO `financial_reports` (`stock_id`, `report_type`, `period_name`, `revenue`, `net_income`, `gross_margin`, `eps`, `pe_ratio`, `market_cap`) VALUES
  ((SELECT `id` FROM `stocks` WHERE `symbol` = 'AAPL'), 'QUARTER', '2026 Q1', 90750.00, 23630.00, 0.4620, 1.53, 29.80, 2900000.00),
  ((SELECT `id` FROM `stocks` WHERE `symbol` = 'MSFT'), 'QUARTER', '2026 Q1', 61860.00, 21940.00, 0.6980, 2.94, 35.60, 3100000.00),
  ((SELECT `id` FROM `stocks` WHERE `symbol` = 'NVDA'), 'QUARTER', '2026 Q1', 26040.00, 14880.00, 0.7600, 0.68, 58.20, 2950000.00),
  ((SELECT `id` FROM `stocks` WHERE `symbol` = 'TSLA'), 'QUARTER', '2026 Q1', 25500.00, 3100.00, 0.1870, 1.25, 62.40, 820300.00),
  ((SELECT `id` FROM `stocks` WHERE `symbol` = 'AMZN'), 'QUARTER', '2026 Q1', 143300.00, 10400.00, 0.4800, 1.13, 51.10, 1920000.00),
  ((SELECT `id` FROM `stocks` WHERE `symbol` = 'JPM'), 'QUARTER', '2026 Q1', 42000.00, 13420.00, 0.0000, 4.44, 12.80, 590000.00),
  ((SELECT `id` FROM `stocks` WHERE `symbol` = 'XOM'), 'QUARTER', '2026 Q1', 83080.00, 8360.00, 0.0000, 2.06, 13.40, 480000.00),
  ((SELECT `id` FROM `stocks` WHERE `symbol` = 'PFE'), 'QUARTER', '2026 Q1', 14900.00, 3100.00, 0.7020, 0.62, 17.90, 170000.00);

-- 十五、完成提示
SELECT 'StockSim 数据库初始化完成。下一步可运行 process/SeedReplayKlineData.java 生成 1 秒级 K 线数据。' AS message;
