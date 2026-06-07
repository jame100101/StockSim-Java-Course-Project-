package common.model;

public class Holding {
    private int userId;
    private int stockId;
    private int quantity;
    private double avgPrice;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getAvgPrice() { return avgPrice; }
    public void setAvgPrice(double avgPrice) { this.avgPrice = avgPrice; }
}
