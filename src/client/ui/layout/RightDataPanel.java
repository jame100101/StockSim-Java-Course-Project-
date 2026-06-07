package client.ui.layout;

import javax.swing.*;
import java.awt.*;

public class RightDataPanel extends JPanel {
    // 右侧股票详细数据栏预留类
    public RightDataPanel() {
        setLayout(new GridLayout(8, 1, 8, 8));
        setPreferredSize(new Dimension(320, 0));
    }
}
