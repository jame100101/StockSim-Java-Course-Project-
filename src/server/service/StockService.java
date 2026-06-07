package server.service;

import server.dao.StockDao;

public class StockService {
    private final StockDao stockDao = new StockDao();

    public Object[][] getStockTableData() {
        return stockDao.findStockTableData();
    }

    public String[] getRightData(String symbol) {
        return stockDao.findRightData(symbol);
    }

    public String getHeaderStockInfo(String symbol) {
        return stockDao.findHeaderStockInfo(symbol);
    }
}
