package common.model;

public class User {
    private int id;
    private String username;
    private String password;
    private String role;
    private double cash;
    private double initialCash;
    private String status;

    public User() {
    }

    public User(int id, String username, String role, double cash, double initialCash, String status) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.cash = cash;
        this.initialCash = initialCash;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public double getCash() { return cash; }
    public void setCash(double cash) { this.cash = cash; }
    public double getInitialCash() { return initialCash; }
    public void setInitialCash(double initialCash) { this.initialCash = initialCash; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
