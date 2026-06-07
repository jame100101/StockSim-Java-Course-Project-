package client.ui.component;

import javax.swing.table.DefaultTableModel;

public class NewsTableModel extends DefaultTableModel {
    public NewsTableModel(Object[][] data, Object[] columns) {
        super(data, columns);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
