package client.ui.component;

import javax.swing.*;
import java.awt.*;

public class AppButton extends JButton {
    // 统一按钮样式，避免每个界面重复设置字体
    public AppButton(String text) {
        super(text);
        setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        setFocusPainted(false);
    }
}
