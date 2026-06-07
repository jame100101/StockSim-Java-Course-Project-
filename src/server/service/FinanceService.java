package server.service;

import server.dao.FinanceDao;

public class FinanceService {
    private final FinanceDao financeDao = new FinanceDao();

    public Object[][] getFinanceData(String symbol) {
        return financeDao.findFinanceData(symbol);
    }
}
