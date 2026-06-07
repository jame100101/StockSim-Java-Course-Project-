package common.model;

import java.time.LocalDateTime;

public class KLineBar {
    private int stockId;
    private String intervalType;
    private double openPrice;
    private double highPrice;
    private double lowPrice;
    private double closePrice;
    private long volume;
    private LocalDateTime barTime;

    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }
    public String getIntervalType() { return intervalType; }
    public void setIntervalType(String intervalType) { this.intervalType = intervalType; }
    public double getOpenPrice() { return openPrice; }
    public void setOpenPrice(double openPrice) { this.openPrice = openPrice; }
    public double getHighPrice() { return highPrice; }
    public void setHighPrice(double highPrice) { this.highPrice = highPrice; }
    public double getLowPrice() { return lowPrice; }
    public void setLowPrice(double lowPrice) { this.lowPrice = lowPrice; }
    public double getClosePrice() { return closePrice; }
    public void setClosePrice(double closePrice) { this.closePrice = closePrice; }
    public long getVolume() { return volume; }
    public void setVolume(long volume) { this.volume = volume; }
    public LocalDateTime getBarTime() { return barTime; }
    public void setBarTime(LocalDateTime barTime) { this.barTime = barTime; }
}
