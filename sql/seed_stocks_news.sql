USE stocksim;

INSERT INTO stocks(symbol, name, industry, status) VALUES
('AAPL','Apple Inc.','科技消费','active'),
('MSFT','Microsoft Corp.','软件云服务','active'),
('NVDA','NVIDIA Corp.','半导体','active'),
('TSLA','Tesla Inc.','新能源汽车','active'),
('AMZN','Amazon.com Inc.','电商云服务','active'),
('JPM','JPMorgan Chase','金融银行','active'),
('XOM','Exxon Mobil','能源石油','active'),
('PFE','Pfizer Inc.','医药健康','active'),
('META','Meta Platforms Inc.','科技消费','active'),
('GOOGL','Alphabet Inc.','软件云服务','active'),
('NFLX','Netflix Inc.','娱乐传媒','active'),
('AMD','Advanced Micro Devices','半导体','active'),
('INTC','Intel Corp.','半导体','active'),
('DIS','Walt Disney Co.','娱乐传媒','active'),
('BAC','Bank of America','金融银行','active'),
('V','Visa Inc.','金融支付','active'),
('WMT','Walmart Inc.','零售消费','active'),
('COST','Costco Wholesale','零售消费','active'),
('NKE','Nike Inc.','消费品牌','active'),
('BA','Boeing Co.','航空工业','active'),
('ORCL','Oracle Corp.','软件云服务','active'),
('CRM','Salesforce Inc.','软件云服务','active'),
('QCOM','Qualcomm Inc.','半导体','active')
ON DUPLICATE KEY UPDATE name = VALUES(name), industry = VALUES(industry), status = VALUES(status);

DELETE FROM market_news;
INSERT INTO market_news(title, content, effect_industry, effect_rate, news_time) VALUES
('美联储释放降息信号，成长股情绪回暖','市场预期利率下行，科技股估值压力缓解。','科技消费',0.0400,NOW()),
('美国 CPI 高于预期，市场担忧利率维持高位','通胀数据高于预期，高估值成长股承压。','软件云服务',-0.0300,NOW()),
('AI 芯片需求强劲，数据中心订单增加','AI 服务器需求持续增长，半导体板块走强。','半导体',0.0600,NOW()),
('原油库存下降，能源板块走强','美国原油库存下降，油价上涨带动能源股。','能源石油',0.0400,NOW()),
('实时快讯：大型银行财报好于预期','银行净息差改善，金融银行板块获得资金关注。','金融银行',0.0300,NOW()),
('美国零售销售数据改善，消费股走强','零售消费回暖，线下零售和电商公司获得资金流入。','零售消费',0.0200,NOW()),
('云计算企业订单增长，软件板块反弹','企业云迁移需求继续增加，软件云服务板块表现较强。','软件云服务',0.0250,NOW()),
('新能源汽车交付低于预期，汽车股承压','市场担心价格战影响利润率，新能源汽车行业短线下跌。','新能源汽车',-0.0350,NOW()),
('半导体库存周期改善，芯片股继续活跃','机构认为库存压力缓解，半导体行业估值修复。','半导体',0.0300,NOW()),
('美元指数走强，跨国科技公司承压','美元走强可能影响海外收入折算，科技消费板块短线承压。','科技消费',-0.0200,NOW()),
('油价受地缘风险推动上涨，能源股受益','国际油价上涨改善能源企业利润预期。','能源石油',0.0300,NOW()),
('医保支出预期上调，医药健康板块走强','防御性资金流入医药健康行业。','医药健康',0.0200,NOW()),
('航空订单恢复，航空工业板块上行','制造和交付节奏改善，航空工业板块获得关注。','航空工业',0.0250,NOW()),
('支付网络交易量增长，金融支付板块上涨','消费支付数据强于预期，金融支付公司表现较好。','金融支付',0.0200,NOW()),
('流媒体订阅增长，娱乐传媒板块反弹','广告和订阅收入改善，娱乐传媒行业短线走强。','娱乐传媒',0.0200,NOW());
