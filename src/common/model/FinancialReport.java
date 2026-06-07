package common.model;

public class FinancialReport {
    private int stockId;
    private String reportType;
    private String periodName;
    private double revenue;
    private double netIncome;
    private double grossMargin;
    private double eps;
    private double peRatio;
    private double marketCap;

    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public String getPeriodName() { return periodName; }
    public void setPeriodName(String periodName) { this.periodName = periodName; }
    public double getRevenue() { return revenue; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
    public double getNetIncome() { return netIncome; }
    public void setNetIncome(double netIncome) { this.netIncome = netIncome; }
    public double getGrossMargin() { return grossMargin; }
    public void setGrossMargin(double grossMargin) { this.grossMargin = grossMargin; }
    public double getEps() { return eps; }
    public void setEps(double eps) { this.eps = eps; }
    public double getPeRatio() { return peRatio; }
    public void setPeRatio(double peRatio) { this.peRatio = peRatio; }
    public double getMarketCap() { return marketCap; }
    public void setMarketCap(double marketCap) { this.marketCap = marketCap; }
}
