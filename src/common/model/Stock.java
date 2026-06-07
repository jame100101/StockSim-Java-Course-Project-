package common.model;

public class Stock {
    private int id;
    private String symbol;
    private String name;
    private String industry;
    private String status;

    public Stock() {
    }

    public Stock(int id, String symbol, String name, String industry, String status) {
        this.id = id;
        this.symbol = symbol;
        this.name = name;
        this.industry = industry;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
