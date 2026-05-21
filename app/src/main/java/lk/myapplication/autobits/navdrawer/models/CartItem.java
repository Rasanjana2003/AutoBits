package lk.myapplication.autobits.navdrawer.models;

public class CartItem {
    private String productCategory;
    private String productId;
    private String productImageUrl;
    private String productName;
    private double productPrice;
    private int productQuantity;

    public CartItem() {
        // Empty constructor for Firestore deserialization
    }

    // Constructor with parameters
    public CartItem(String productCategory, String productId, String productImageUrl,
                    String productName, double productPrice, int productQuantity) {
        this.productCategory = productCategory;
        this.productId = productId;
        this.productImageUrl = productImageUrl;
        this.productName = productName;
        this.productPrice = productPrice;
        this.productQuantity = productQuantity;
    }

    // Getters and setters
    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductImageUrl() {
        return productImageUrl;
    }

    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(double productPrice) {
        this.productPrice = productPrice;
    }

    public int getProductQuantity() {
        return productQuantity;
    }

    public void setProductQuantity(int productQuantity) {
        this.productQuantity = productQuantity;
    }
}

