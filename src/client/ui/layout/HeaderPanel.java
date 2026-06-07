package client.ui.layout;

import javax.swing.*;
import java.awt.*;

public class HeaderPanel extends JPanel {
    // 主界面顶部区域预留类。当前完整实现集中在 MainFrame，后续可把顶部按钮拆到这里
    public HeaderPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 90));
    }
}
