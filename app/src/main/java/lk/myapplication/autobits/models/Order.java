package lk.myapplication.autobits.models;

import java.util.List;

public class Order {
    private String orderId;
    private String userId;
    private String userName;
    private String userMobile;
    private String userAddress;
    private double totalPrice;
    private String orderDate;
    private String orderStatus;
    private List<OrderItem> orderItems;

    // Constructor
    public Order(String orderId, String userId, String userName, String userMobile,
                 String userAddress, double totalPrice, String orderDate,
                 String orderStatus, List<OrderItem> orderItems) {
        this.orderId = orderId;
        this.userId = userId;
        this.userName = userName;
        this.userMobile = userMobile;
        this.userAddress = userAddress;
        this.totalPrice = totalPrice;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
        this.orderItems = orderItems;
    }

    // Default constructor for Firestore
    public Order() {}

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserMobile() {
        return userMobile;
    }

    public void setUserMobile(String userMobile) {
        this.userMobile = userMobile;
    }

    public String getUserAddress() {
        return userAddress;
    }

    public void setUserAddress(String userAddress) {
        this.userAddress = userAddress;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }
}
