package lk.myapplication.autobits.navdrawer.models;

public class WishlistItem {
    private String productId, productName, productImageUrl;
    private double productPrice;


    public WishlistItem() {
    }

    public WishlistItem(String productId, String productName, String productImageUrl, double productPrice) {
        this.productId = productId;
        this.productName = productName;
        this.productImageUrl = productImageUrl;
        this.productPrice = productPrice;
    }

    // Getters
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductImageUrl() { return productImageUrl; }
    public double getProductPrice() { return productPrice; }
}