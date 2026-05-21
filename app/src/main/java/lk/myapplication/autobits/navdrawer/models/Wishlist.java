package lk.myapplication.autobits.navdrawer.models;

import java.util.HashMap;
import java.util.Map;
public class Wishlist {

    private String wishlistItemId;
    private String userId;
    private String productId;
    private String productName;
    private double productPrice;
    private String imageUrl;

    public Wishlist() {
        // Required empty constructor for Firestore
    }

    public Wishlist(String wishlistItemId, String userId, String productId, String productName, double productPrice, String imageUrl) {
        this.wishlistItemId = wishlistItemId;
        this.userId = userId;
        this.productId = productId;
        this.productName = productName;
        this.productPrice = productPrice;
        this.imageUrl = imageUrl;
    }

    public String getWishlistItemId() { return wishlistItemId; }
    public String getUserId() { return userId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getProductPrice() { return productPrice; }
    public String getImageUrl() { return imageUrl; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("productId", productId);
        map.put("productName", productName);
        map.put("productPrice", productPrice);
        map.put("imageUrl", imageUrl);
        return map;
    }
}
