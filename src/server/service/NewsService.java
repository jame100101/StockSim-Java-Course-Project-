package server.service;

import server.dao.NewsDao;

public class NewsService {
    private final NewsDao newsDao = new NewsDao();

    public Object[][] getNewsTableData() {
        return newsDao.findNewsTableData();
    }
}
