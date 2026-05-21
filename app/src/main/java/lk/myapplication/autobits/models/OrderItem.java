package lk.myapplication.autobits.models;

public class OrderItem {
    private String name;
    private int qty;
    private double price;

    // Constructor
    public OrderItem(String name, int qty, double price) {
        this.name = name;
        this.qty = qty;
        this.price = price;
    }

    // Default constructor for Firestore
    public OrderItem() {}

    // Getters and Setters
    public String getName() {
        return name;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
