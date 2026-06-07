# StockSim 股票虚拟投资模拟系统

StockSim 是一个基于 Java Swing + MySQL 的股票虚拟投资课程设计项目。系统以美股虚拟交易为主题，提供用户登录注册、行情回放、K 线图展示、新闻查看、财务数据查看、买入卖出、持仓统计和用户资产统计等功能。

本项目采用桌面客户端形式运行，界面使用 Java Swing 编写，数据库使用 MySQL 保存用户、股票、行情、新闻、财务报表、交易记录和持仓数据。

## 项目特点

- 使用 Swing 构建 1920x1080 固定尺寸主界面。
- 使用 MySQL 保存用户、交易、持仓、新闻、财务、K 线等数据。
- 使用 XChart 绘制 K 线图。
- 使用 MySQL Connector/J 连接数据库。
- 预制 2 小时股票行情数据。
- 行情数据进入主界面时一次性读入内存，播放时不再反复查询数据库。
- 模拟系统时间与现实时间比例为 1:1。
- K 线粒度为 1 秒一根，模拟时间从 09:30:00 到 11:30:00。
- 支持买入、卖出、现金余额、持仓数量、总盈亏统计。

## 技术栈

| 类型 | 技术 |
| --- | --- |
| 编程语言 | Java |
| 图形界面 | Java Swing |
| 数据库 | MySQL |
| 数据库驱动 | mysql-connector-j-9.7.0.jar |
| 图表库 | XChart 4.0.1 |
| 架构形式 | Java 桌面客户端 + MySQL 数据库 |

## 运行环境

- JDK 8 或以上版本
- MySQL 8.x
- IntelliJ IDEA 或其他 Java IDE
- Windows 环境下测试通过

数据库连接信息位于 `MainFrame.java`、`DBUtil.java` 等文件中，当前默认配置为：

```java
数据库名：stocksim
用户名：root
密码：123456
```

如果你的 MySQL 密码不是 `123456`，需要修改对应 Java 文件中的数据库密码。

## 目录结构

```text
java课程设计/
├── README.md
├── .gitignore
├── lib/
│   ├── mysql-connector-j-9.7.0.jar
│   └── xchart-4.0.1.jar
├── sql/
│   ├── stocksim.sql
│   └── seed_stocks_news.sql
└── src/
    ├── client/
    │   ├── ClientApp.java
    │   ├── net/
    │   │   ├── ClientSocket.java
    │   │   └── Session.java
    │   └── ui/
    │       ├── LoginFrame.java
    │       ├── MainFrame.java
    │       ├── RegisterDialog.java
    │       ├── chart/
    │       ├── component/
    │       ├── layout/
    │       └── page/
    ├── common/
    │   └── model/
    └── server/
        ├── dao/
        ├── db/
        └── service/
```

## 主要文件说明

### 根目录

| 文件/目录 | 作用 |
| --- | --- |
| `README.md` | 项目说明文档 |
| `.gitignore` | Git 忽略规则 |
| `lib/` | 项目依赖 jar 包 |
| `sql/` | 数据库建表和初始化脚本 |
| `src/` | Java 源代码目录 |

### lib

| 文件 | 作用 |
| --- | --- |
| `mysql-connector-j-9.7.0.jar` | Java 连接 MySQL 使用的 JDBC 驱动 |
| `xchart-4.0.1.jar` | 绘制 K 线图使用的图表库 |

### sql

| 文件 | 作用 |
| --- | --- |
| `stocksim.sql` | 创建 `stocksim` 数据库和主要表结构，并提供基础数据 |
| `seed_stocks_news.sql` | 股票基础信息和新闻基础信息的独立初始化脚本 |

## 功能模块

## 1. 登录与注册

相关文件：

- `src/client/ClientApp.java`
- `src/client/ui/LoginFrame.java`
- `src/client/ui/RegisterDialog.java`
- `src/common/model/User.java`
- `src/server/dao/UserDao.java`
- `src/server/service/UserService.java`

功能说明：

- 用户输入账号和密码登录系统。
- 新用户可以通过注册窗口创建账号。
- 登录成功后进入股票模拟交易主界面。
- 登录失败会弹出提示信息。
- 用户信息保存在 MySQL 的 `users` 表中。

## 2. 主界面

相关文件：

- `src/client/ui/MainFrame.java`

功能说明：

- 主界面固定为 1920x1080。
- 主界面不能放大、缩小。
- 顶部显示系统标题、用户按钮、图表按钮、新闻按钮、财务按钮、当前股票价格。
- 左侧显示股票列表。
- 中间显示 K 线图和交易控制台。
- 右侧显示当前股票详细数据。
- 底部显示市场指数和模拟系统时间。

目前 `MainFrame.java` 仍然承担了较多 UI 与业务逻辑，是后续最适合拆分的文件。

## 3. 股票行情回放

相关文件：

- `src/client/ui/MainFrame.java`
- `sql/stocksim.sql`

功能说明：

- 系统使用预制行情数据，不直接调用真实美股 API。
- 数据表为 `kline_bars`。
- 每只股票预制 2 小时行情。
- 当前版本为每秒一根 K 线。
- 每只股票共 7200 根 K 线。
- 当前有 23 只股票，总 K 线数量约 165600 条。
- 主界面打开时一次性把 K 线数据读入内存。
- 播放过程中从内存缓存读取行情，不再每秒查询 MySQL。

内存缓存结构位于 `MainFrame.java`：

```java
stockBasicMap
replayKLineMap
newsCache
```

时间比例：

```text
现实 1 秒 = 模拟系统 1 秒
模拟时间 09:30:00 开始
模拟时间 11:30:00 收盘
```

## 4. K 线图

相关文件：

- `src/client/ui/MainFrame.java`
- `src/client/ui/chart/XChartKLineAdapter.java`
- `src/client/ui/chart/KLineChartPanel.java`
- `src/client/ui/chart/LineChartPanel.java`
- `src/client/ui/chart/ChartMode.java`

功能说明：

- 使用 XChart 绘制 K 线图。
- K 线数据来自内存中的 `replayKLineMap`。
- 当前股票切换后，图表会显示对应股票的历史走势。
- 图表横轴为时间。
- 图表纵轴为价格，单位为 USD。

## 5. 股票列表

相关文件：

- `src/client/ui/MainFrame.java`
- `src/client/ui/component/StockTableModel.java`
- `src/client/ui/layout/StockListPanel.java`

功能说明：

- 左侧显示所有股票。
- 展示股票代码、当前价格、涨跌幅。
- 股票列表支持滚动。
- 点击股票后，中间 K 线图、右侧详情和交易价格都会切换到该股票。

## 6. 交易控制台

相关文件：

- `src/client/ui/MainFrame.java`
- `src/client/ui/layout/TradingPanel.java`
- `src/common/model/Transaction.java`
- `src/common/model/Holding.java`

功能说明：

- 支持限价买入。
- 支持限价卖出。
- 用户可以输入价格和数量。
- 系统会检查现金是否足够。
- 系统会检查卖出数量是否超过当前持仓。
- 买入后减少用户现金，增加持仓。
- 卖出后增加用户现金，减少持仓。
- 每次交易都会写入 `transactions` 表。
- 当前持仓写入 `holdings` 表。

## 7. 用户页面

相关文件：

- `src/client/ui/MainFrame.java`
- `src/client/ui/page/UserProfilePanel.java`

功能说明：

- 显示当前用户名。
- 显示当前剩余资金，单位为美元。
- 显示总盈亏。
- 支持修改密码。
- 修改密码需要输入原密码。
- 支持退出登录。

## 8. 新闻页面

相关文件：

- `src/client/ui/MainFrame.java`
- `src/client/ui/component/NewsTableModel.java`
- `src/client/ui/page/NewsPagePanel.java`
- `src/common/model/MarketNews.java`

功能说明：

- 展示模拟美国市场新闻。
- 新闻包含标题、影响行业、影响幅度。
- 新闻基础数据保存在 `market_news` 表中。
- 主界面打开时新闻数据读入 `newsCache`。
- 页面刷新时优先从内存读取，减少数据库查询。

## 9. 财务页面

相关文件：

- `src/client/ui/MainFrame.java`
- `src/client/ui/page/FinancePagePanel.java`
- `src/common/model/FinancialReport.java`
- `src/server/dao/FinanceDao.java`
- `src/server/service/FinanceService.java`

功能说明：

- 展示当前股票的财务数据。
- 包含季度收入、净利润、毛利率、EPS、PE、市值等指标。
- 财务数据保存在 `financial_reports` 表中。

## 10. 数据库模块

相关文件：

- `src/server/db/DBUtil.java`
- `src/server/dao/`
- `src/server/service/`

功能说明：

- `DBUtil.java` 提供数据库连接能力。
- `dao` 包负责数据库访问。
- `service` 包负责业务逻辑封装。
- 当前部分 UI 逻辑仍直接写在 `MainFrame.java` 中，后续可以继续向 service 层迁移。

## 数据库表说明

| 表名 | 作用 |
| --- | --- |
| `users` | 用户账号、密码、现金、初始资金 |
| `stocks` | 股票代码、名称、行业、状态 |
| `stock_quotes` | 股票快照行情 |
| `kline_bars` | K 线数据 |
| `market_news` | 市场新闻 |
| `financial_reports` | 财务报表 |
| `transactions` | 买入卖出交易记录 |
| `holdings` | 用户持仓 |

## 运行步骤

1. 创建 MySQL 数据库。

```sql
CREATE DATABASE stocksim DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

2. 导入数据库脚本。

```text
sql/stocksim.sql
sql/seed_stocks_news.sql
```

3. 在 IDE 中导入项目。

4. 将 `lib/` 中的 jar 包加入项目依赖。

```text
mysql-connector-j-9.7.0.jar
xchart-4.0.1.jar
```

5. 检查数据库密码。

如果 MySQL 密码不是 `123456`，修改 Java 文件中的数据库连接密码。

6. 运行入口类。

```text
src/client/ClientApp.java
```

## 默认账号

如果使用 `stocksim.sql` 初始化数据库，可以使用：

```text
账号：admin
密码：123456
```

或：

```text
账号：user1
密码：123456
```

## 编译示例

Windows PowerShell 下可以使用：

```powershell
javac -encoding UTF-8 -cp "lib/mysql-connector-j-9.7.0.jar;lib/xchart-4.0.1.jar" -d out (Get-ChildItem -Path src -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
```

运行示例：

```powershell
java -cp "out;lib/mysql-connector-j-9.7.0.jar;lib/xchart-4.0.1.jar" client.ClientApp
```

## 后续可优化方向

- 将 `MainFrame.java` 拆分为多个 UI 面板类。
- 新增 `ReplayMarketService`，专门负责行情回放。
- 新增 `TradeService`，专门负责买入、卖出、持仓、交易记录。
- 新增 `UserService`，专门负责用户资料、密码修改、资产统计。
- 新增 `FinanceService`，专门负责财务数据查询。
- K 线图可以只显示最近一段时间，减少 XChart 重绘压力。

## 建议拆分方案

目前最建议优先拆分 `MainFrame.java`。

推荐顺序：

1. `ReplayMarketService`
   - 读取股票基础信息。
   - 读取 K 线数据。
   - 缓存新闻数据。
   - 提供当前播放点的股票价格、涨跌幅、K 线列表。

2. `TradeService`
   - 处理买入。
   - 处理卖出。
   - 更新用户现金。
   - 更新用户持仓。
   - 写入交易记录。

3. `UserService`
   - 查询用户现金。
   - 查询总盈亏。
   - 修改密码。
   - 查询持仓数量。

4. 页面 Panel 拆分
   - `ChartPagePanel`
   - `NewsPagePanel`
   - `FinancePagePanel`
   - `UserProfilePanel`
   - `TradingPanel`
   - `StockListPanel`

这样可以让 `MainFrame` 只负责窗口布局和页面切换，业务逻辑交给 service 层处理。

## 不提交的文件

以下文件不属于项目源码提交范围：

- `.idea/`
- `out/`
- `ui_mockups/`
- `*.docx`
- `process/*.py`
- `process/*.class`

