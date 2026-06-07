package client.ui.layout;

import javax.swing.*;
import java.awt.*;

public class CenterContentPanel extends JPanel {
    // 中间内容区，适合使用 CardLayout 切换图表、新闻、财务、个人中心
    public CenterContentPanel() {
        setLayout(new CardLayout());
    }
}
