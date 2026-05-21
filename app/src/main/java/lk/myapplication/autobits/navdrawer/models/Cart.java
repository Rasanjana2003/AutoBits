package lk.myapplication.autobits.navdrawer.models;

import java.util.List;

public class Cart {
    private String userId;
    private List<CartItem> items;


    public Cart() {
    }

    // Constructor, Getters, and Setters
    public Cart(String userId, List<CartItem> items) {
        this.userId = userId;
        this.items = items;

    }

    public String getUserId() {
        return userId;
    }

    public List<CartItem> getItems() {
        return items;
    }


}
