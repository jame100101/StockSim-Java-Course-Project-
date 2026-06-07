package client.ui.layout;

import javax.swing.*;
import java.awt.*;

public class StockListPanel extends JPanel {
    // 左侧股票列表区域预留类
    public StockListPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(360, 0));
    }
}
