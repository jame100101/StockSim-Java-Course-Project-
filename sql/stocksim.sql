-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: stocksim
-- ------------------------------------------------------
-- Server version	8.0.46

CREATE DATABASE IF NOT EXISTS `stocksim` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `stocksim`;

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `financial_reports`
--

DROP TABLE IF EXISTS `financial_reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `financial_reports` (
  `id` int NOT NULL AUTO_INCREMENT,
  `stock_id` int NOT NULL,
  `report_type` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `period_name` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `revenue` decimal(15,2) DEFAULT NULL,
  `net_income` decimal(15,2) DEFAULT NULL,
  `gross_margin` decimal(8,4) DEFAULT NULL,
  `eps` decimal(10,2) DEFAULT NULL,
  `pe_ratio` decimal(10,2) DEFAULT NULL,
  `market_cap` decimal(18,2) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `stock_id` (`stock_id`),
  CONSTRAINT `financial_reports_ibfk_1` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `financial_reports`
--

LOCK TABLES `financial_reports` WRITE;
/*!40000 ALTER TABLE `financial_reports` DISABLE KEYS */;
INSERT INTO `financial_reports` VALUES (1,1,'QUARTER','2026 Q1',90750.00,23630.00,0.4620,1.53,29.80,2900000.00,'2026-06-06 09:12:00'),(2,2,'QUARTER','2026 Q1',61860.00,21940.00,0.6980,2.94,35.60,3100000.00,'2026-06-06 09:12:00'),(3,3,'QUARTER','2026 Q1',26040.00,14880.00,0.7600,0.68,58.20,2950000.00,'2026-06-06 09:12:00'),(4,4,'QUARTER','2026 Q1',25500.00,3100.00,0.1870,1.25,62.40,820300.00,'2026-06-06 09:12:00'),(5,5,'QUARTER','2026 Q1',143300.00,10400.00,0.4800,1.13,51.10,1920000.00,'2026-06-06 09:12:00'),(6,6,'QUARTER','2026 Q1',42000.00,13420.00,0.0000,4.44,12.80,590000.00,'2026-06-06 09:12:00'),(7,7,'QUARTER','2026 Q1',83080.00,8360.00,0.0000,2.06,13.40,480000.00,'2026-06-06 09:12:00'),(8,8,'QUARTER','2026 Q1',14900.00,3100.00,0.7020,0.62,17.90,170000.00,'2026-06-06 09:12:00');
/*!40000 ALTER TABLE `financial_reports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `holdings`
--

DROP TABLE IF EXISTS `holdings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `holdings` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `stock_id` int NOT NULL,
  `quantity` int NOT NULL DEFAULT '0',
  `avg_price` decimal(12,2) NOT NULL DEFAULT '0.00',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_stock` (`user_id`,`stock_id`),
  KEY `stock_id` (`stock_id`),
  CONSTRAINT `holdings_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `holdings_ibfk_2` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `holdings`
--

LOCK TABLES `holdings` WRITE;
/*!40000 ALTER TABLE `holdings` DISABLE KEYS */;
/*!40000 ALTER TABLE `holdings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kline_bars`
--

DROP TABLE IF EXISTS `kline_bars`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kline_bars` (
  `id` int NOT NULL AUTO_INCREMENT,
  `stock_id` int NOT NULL,
  `interval_type` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `open_price` decimal(12,2) NOT NULL,
  `high_price` decimal(12,2) NOT NULL,
  `low_price` decimal(12,2) NOT NULL,
  `close_price` decimal(12,2) NOT NULL,
  `volume` bigint NOT NULL DEFAULT '0',
  `bar_time` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `stock_id` (`stock_id`),
  CONSTRAINT `kline_bars_ibfk_1` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kline_bars`
--

LOCK TABLES `kline_bars` WRITE;
/*!40000 ALTER TABLE `kline_bars` DISABLE KEYS */;
/*!40000 ALTER TABLE `kline_bars` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `market_news`
--

DROP TABLE IF EXISTS `market_news`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `market_news` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(200) COLLATE utf8mb4_general_ci NOT NULL,
  `content` text COLLATE utf8mb4_general_ci,
  `effect_industry` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `effect_rate` decimal(8,4) DEFAULT '0.0000',
  `news_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `market_news`
--

LOCK TABLES `market_news` WRITE;
/*!40000 ALTER TABLE `market_news` DISABLE KEYS */;
INSERT INTO `market_news` VALUES (1,'美联储释放降息信号，成长股情绪回暖','市场预期利率下行，科技股估值压力缓解。','科技消费',0.0400,'2026-06-06 09:11:00'),(2,'美国 CPI 高于预期，市场担忧利率维持高位','通胀数据高于预期，高估值成长股承压。','软件云服务',-0.0300,'2026-06-06 09:11:00'),(3,'AI 芯片需求强劲，数据中心订单增加','AI 服务器需求持续增长，半导体板块走强。','半导体',0.0600,'2026-06-06 09:11:00'),(4,'原油库存下降，能源板块走强','美国原油库存下降，油价上涨带动能源股。','能源石油',0.0400,'2026-06-06 09:11:00');
/*!40000 ALTER TABLE `market_news` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_quotes`
--

DROP TABLE IF EXISTS `stock_quotes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_quotes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `stock_id` int NOT NULL,
  `current_price` decimal(12,2) NOT NULL,
  `change_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `change_percent` decimal(8,4) NOT NULL DEFAULT '0.0000',
  `open_price` decimal(12,2) DEFAULT NULL,
  `high_price` decimal(12,2) DEFAULT NULL,
  `low_price` decimal(12,2) DEFAULT NULL,
  `previous_close` decimal(12,2) DEFAULT NULL,
  `volume` bigint DEFAULT '0',
  `quote_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `stock_id` (`stock_id`),
  CONSTRAINT `stock_quotes_ibfk_1` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_quotes`
--

LOCK TABLES `stock_quotes` WRITE;
/*!40000 ALTER TABLE `stock_quotes` DISABLE KEYS */;
INSERT INTO `stock_quotes` VALUES (1,1,190.00,1.20,0.6300,188.50,191.20,187.80,188.80,74000000,'2026-06-06 09:10:55'),(2,2,420.00,-2.10,-0.5000,422.00,425.50,418.30,422.10,35000000,'2026-06-06 09:10:55'),(3,3,120.00,3.50,3.0000,116.00,121.80,115.60,116.50,120000000,'2026-06-06 09:10:55'),(4,4,180.00,-4.20,-2.2800,184.00,185.30,178.80,184.20,90000000,'2026-06-06 09:10:55'),(5,5,185.00,0.80,0.4300,184.00,186.20,183.50,184.20,50000000,'2026-06-06 09:10:55'),(6,6,200.00,1.60,0.8100,198.00,201.50,197.60,198.40,26000000,'2026-06-06 09:10:55'),(7,7,115.00,-0.90,-0.7800,116.00,116.80,114.50,115.90,32000000,'2026-06-06 09:10:55'),(8,8,30.00,0.05,0.1700,29.90,30.30,29.70,29.95,41000000,'2026-06-06 09:10:55');
/*!40000 ALTER TABLE `stock_quotes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stocks`
--

DROP TABLE IF EXISTS `stocks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stocks` (
  `id` int NOT NULL AUTO_INCREMENT,
  `symbol` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `industry` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'active',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `symbol` (`symbol`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stocks`
--

LOCK TABLES `stocks` WRITE;
/*!40000 ALTER TABLE `stocks` DISABLE KEYS */;
INSERT INTO `stocks` VALUES (1,'AAPL','Apple Inc.','科技消费','active','2026-06-06 09:10:43'),(2,'MSFT','Microsoft Corp.','软件云服务','active','2026-06-06 09:10:43'),(3,'NVDA','NVIDIA Corp.','半导体','active','2026-06-06 09:10:43'),(4,'TSLA','Tesla Inc.','新能源汽车','active','2026-06-06 09:10:43'),(5,'AMZN','Amazon.com Inc.','电商云服务','active','2026-06-06 09:10:43'),(6,'JPM','JPMorgan Chase','金融银行','active','2026-06-06 09:10:43'),(7,'XOM','Exxon Mobil','能源石油','active','2026-06-06 09:10:43'),(8,'PFE','Pfizer Inc.','医药健康','active','2026-06-06 09:10:43');
/*!40000 ALTER TABLE `stocks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transactions`
--

DROP TABLE IF EXISTS `transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transactions` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `stock_id` int NOT NULL,
  `type` varchar(10) COLLATE utf8mb4_general_ci NOT NULL,
  `price` decimal(12,2) NOT NULL,
  `quantity` int NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `stock_id` (`stock_id`),
  CONSTRAINT `transactions_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `transactions_ibfk_2` FOREIGN KEY (`stock_id`) REFERENCES `stocks` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transactions`
--

LOCK TABLES `transactions` WRITE;
/*!40000 ALTER TABLE `transactions` DISABLE KEYS */;
/*!40000 ALTER TABLE `transactions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `password` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `role` varchar(20) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'user',
  `cash` decimal(15,2) NOT NULL DEFAULT '100000.00',
  `initial_cash` decimal(15,2) NOT NULL DEFAULT '100000.00',
  `status` varchar(20) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'active',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','123456','admin',100000.00,100000.00,'active','2026-06-06 09:10:42'),(2,'user1','123456','user',100000.00,100000.00,'active','2026-06-06 09:10:42');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-06  9:16:11


-- StockSim extra seed data
INSERT INTO `financial_reports` (`stock_id`,`report_type`,`period_name`,`revenue`,`net_income`,`gross_margin`,`eps`,`pe_ratio`,`market_cap`) VALUES
(1,'QUARTER','2026 Q1',90750.00,23630.00,0.4620,1.53,29.80,2900000.00),
(2,'QUARTER','2026 Q1',61860.00,21940.00,0.6980,2.94,35.60,3100000.00),
(3,'QUARTER','2026 Q1',26040.00,14880.00,0.7600,0.68,58.20,2950000.00),
(4,'QUARTER','2026 Q1',25500.00,3100.00,0.1870,1.25,62.40,820300.00),
(5,'QUARTER','2026 Q1',143300.00,10400.00,0.4800,1.13,51.10,1920000.00),
(6,'QUARTER','2026 Q1',42000.00,13420.00,0.0000,4.44,12.80,590000.00),
(7,'QUARTER','2026 Q1',83080.00,8360.00,0.0000,2.06,13.40,480000.00),
(8,'QUARTER','2026 Q1',14900.00,3100.00,0.7020,0.62,17.90,170000.00);

INSERT INTO `kline_bars` (`stock_id`,`interval_type`,`open_price`,`high_price`,`low_price`,`close_price`,`volume`,`bar_time`) VALUES
(1,'1m',188.00,190.20,187.50,189.40,74000000,DATE_SUB(NOW(), INTERVAL 8 MINUTE)),
(1,'1m',189.40,191.00,188.80,190.00,76000000,DATE_SUB(NOW(), INTERVAL 7 MINUTE)),
(2,'1m',422.00,423.50,419.00,420.00,35000000,DATE_SUB(NOW(), INTERVAL 8 MINUTE)),
(2,'1m',420.00,421.20,418.50,419.80,36000000,DATE_SUB(NOW(), INTERVAL 7 MINUTE)),
(3,'1m',116.00,119.80,115.40,118.90,120000000,DATE_SUB(NOW(), INTERVAL 8 MINUTE)),
(3,'1m',118.90,121.80,118.20,120.00,122000000,DATE_SUB(NOW(), INTERVAL 7 MINUTE)),
(4,'1m',184.00,185.30,178.80,180.00,90000000,DATE_SUB(NOW(), INTERVAL 8 MINUTE)),
(4,'1m',180.00,181.20,177.40,178.90,92000000,DATE_SUB(NOW(), INTERVAL 7 MINUTE)),
(5,'1m',184.00,186.20,183.50,185.00,50000000,DATE_SUB(NOW(), INTERVAL 8 MINUTE)),
(6,'1m',198.00,201.50,197.60,200.00,26000000,DATE_SUB(NOW(), INTERVAL 8 MINUTE)),
(7,'1m',116.00,116.80,114.50,115.00,32000000,DATE_SUB(NOW(), INTERVAL 8 MINUTE)),
(8,'1m',29.90,30.30,29.70,30.00,41000000,DATE_SUB(NOW(), INTERVAL 8 MINUTE));
