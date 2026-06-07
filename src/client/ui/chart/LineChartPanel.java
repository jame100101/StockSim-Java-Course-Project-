package client.ui.chart;

import javax.swing.*;
import java.awt.*;

public class LineChartPanel extends JPanel {
    // 备用折线图组件。后续可以从 stock_quotes 或 kline_bars 读取价格走势
    public LineChartPanel() {
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        g.drawString("折线图组件预留区域", 20, 30);
    }
}
