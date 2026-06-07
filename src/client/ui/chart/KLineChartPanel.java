package client.ui.chart;

import javax.swing.*;
import java.awt.*;

public class KLineChartPanel extends JPanel {
    // 备用 K 线组件。当前 MainFrame 已经内置 K 线绘制，这个类用于后续拆分重构
    public KLineChartPanel() {
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        g.drawString("K 线图组件预留区域", 20, 30);
    }
}
