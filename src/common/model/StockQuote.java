package common.model;

import java.time.LocalDateTime;

public class StockQuote {
    private int stockId;
    private double currentPrice;
    private double changeAmount;
    private double changePercent;
    private double openPrice;
    private double highPrice;
    private double lowPrice;
    private double previousClose;
    private long volume;
    private LocalDateTime quoteTime;

    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }
    public double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }
    public double getChangeAmount() { return changeAmount; }
    public void setChangeAmount(double changeAmount) { this.changeAmount = changeAmount; }
    public double getChangePercent() { return changePercent; }
    public void setChangePercent(double changePercent) { this.changePercent = changePercent; }
    public double getOpenPrice() { return openPrice; }
    public void setOpenPrice(double openPrice) { this.openPrice = openPrice; }
    public double getHighPrice() { return highPrice; }
    public void setHighPrice(double highPrice) { this.highPrice = highPrice; }
    public double getLowPrice() { return lowPrice; }
    public void setLowPrice(double lowPrice) { this.lowPrice = lowPrice; }
    public double getPreviousClose() { return previousClose; }
    public void setPreviousClose(double previousClose) { this.previousClose = previousClose; }
    public long getVolume() { return volume; }
    public void setVolume(long volume) { this.volume = volume; }
    public LocalDateTime getQuoteTime() { return quoteTime; }
    public void setQuoteTime(LocalDateTime quoteTime) { this.quoteTime = quoteTime; }
}
