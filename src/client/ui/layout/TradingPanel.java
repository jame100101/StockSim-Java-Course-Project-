package client.ui.layout;

import javax.swing.*;
import java.awt.*;

public class TradingPanel extends JPanel {
    // 下方交易控制台预留类
    public TradingPanel() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 24, 22));
        setPreferredSize(new Dimension(0, 120));
    }
}
