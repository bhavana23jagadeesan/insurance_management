package model;

public class Policy {
    private int id;
    private String name;
    private String type;
    private double premiumAmount;

    public Policy(int id, String name, String type, double premiumAmount) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.premiumAmount = premiumAmount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPremiumAmount() { return premiumAmount; }
    public void setPremiumAmount(double premiumAmount) { this.premiumAmount = premiumAmount; }

    @Override
    public String toString() {
        return "Policy [ID=" + id + ", Name=" + name + ", Type=" + type + ", Premium=" + premiumAmount + "]";
    }
}
