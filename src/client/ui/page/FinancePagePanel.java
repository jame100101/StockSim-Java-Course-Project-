package client.ui.page;

import javax.swing.*;
import java.awt.*;

public class FinancePagePanel extends JPanel {
    public FinancePagePanel() {
        setLayout(new GridLayout(2, 3, 24, 24));
        setBorder(BorderFactory.createTitledBorder("财务报表"));
    }
}
