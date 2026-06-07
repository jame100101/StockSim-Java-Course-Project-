package client.ui.chart;

import javax.swing.*;

public class XChartKLineAdapter {
    // XChart 是 GitHub 上常用的 Java 图表库，支持 OHLC / Candle 图
    // 由于当前项目 lib 里还没有 xchart.jar，这里先保留适配器说明，避免编译依赖缺失
    // 后续如果要启用：
    // 1. 从 https://github.com/knowm/XChart 下载或引入 XChart jar
    // 2. 放到 lib 目录并在 IDEA 中 Add as Library
    // 3. 在这里把 kline_bars 查询结果转换成 XChart 的 OHLCChart
    public JPanel createPanel() {
        JPanel panel = new JPanel();
        panel.add(new JLabel("XChart K线适配器预留：当前使用 MainFrame 内置 K 线绘制"));
        return panel;
    }
}
