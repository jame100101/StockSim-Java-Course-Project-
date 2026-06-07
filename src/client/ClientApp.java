package client;

import javax.swing.*;

public class ClientApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { //线程处理防卡死
            new LoginFrame().setVisible(true);
        });
    }
}
