package lk.myapplication.autobits;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import lk.myapplication.autobits.adapters.CheckoutAdapter;
import lk.myapplication.autobits.navdrawer.MainDrawerActivity;
import lk.myapplication.autobits.navdrawer.models.CartItem;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

public class CheckoutActivity extends AppCompatActivity {

    private EditText fullNameEditText, phoneNumberEditText, streetAddressEditText, cityStateZipEditText;
    private TextView totalPriceTextView;
    private Button placeOrderButton;
    private RecyclerView checkoutRecyclerView;
    private CheckoutAdapter checkoutAdapter;
    private List<CartItem> cartItems;
    private FirebaseFirestore db;
    private String userId,fullName,address,mobile;

    private double checkoutTotalPrice;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            window.setStatusBarColor(getResources().getColor(R.color.yellow));

        }

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Get references to UI components
        fullNameEditText = findViewById(R.id.fullNameEditText);
        phoneNumberEditText = findViewById(R.id.phoneNumberEditText);
        streetAddressEditText = findViewById(R.id.streetAddressEditText);
        totalPriceTextView = findViewById(R.id.order_history_total);
        placeOrderButton = findViewById(R.id.placeOrderButton);
        checkoutRecyclerView = findViewById(R.id.checkoutRecyclerView);

        // Initialize RecyclerView
        checkoutRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartItems = new ArrayList<>();
        checkoutAdapter = new CheckoutAdapter(cartItems);
        checkoutRecyclerView.setAdapter(checkoutAdapter);

        // Get userId
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = sharedPreferences.getString("userId", null);

        // Load cart items
        loadCartItems();

        placeOrderButton.setOnClickListener(v -> placeOrder());
    }

    private void loadCartItems() {
        if (userId != null) {
            db.collection("cart").document(userId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            List<HashMap<String, Object>> items = (List<HashMap<String, Object>>) documentSnapshot.get("items");
                            if (items != null) {
                                cartItems.clear();
                                double totalPrice = 0.0;

                                for (HashMap<String, Object> itemMap : items) {
                                    CartItem item = new CartItem(
                                            (String) itemMap.get("productCategory"),
                                            (String) itemMap.get("productId"),
                                            (String) itemMap.get("productImageUrl"),
                                            (String) itemMap.get("productName"),
                                            (double) itemMap.get("productPrice"),
                                            ((Long) itemMap.get("productQuantity")).intValue()
                                    );
                                    cartItems.add(item);
                                    totalPrice += item.getProductPrice() * item.getProductQuantity();
                                }

                                checkoutAdapter.notifyDataSetChanged();
                                totalPriceTextView.setText(String.format("Total: Rs%.2f", totalPrice));
                                checkoutTotalPrice = totalPrice;
                            }
                        }
                    });
        }
    }

    private void placeOrder() {

       // orderId = userId;
        fullName = fullNameEditText.getText().toString();
        mobile = phoneNumberEditText.getText().toString();
        address = streetAddressEditText.getText().toString();

        if (fullName.isEmpty()) {
            Toast.makeText(this, "Please Enter Your Full Name", Toast.LENGTH_SHORT).show();

        }else  if (mobile.isEmpty()) {
            Toast.makeText(this, "Please Enter Your Mobile", Toast.LENGTH_SHORT).show();

        } else if (address.isEmpty()) {
            Toast.makeText(this, "Please Enter Your Address", Toast.LENGTH_SHORT).show();


        }else {

            InitRequest req = new InitRequest();
            req.setMerchantId("1229045");       // Merchant ID
            req.setCurrency("LKR");             // Currency code LKR/USD/GBP/EUR/AUD
            req.setAmount(checkoutTotalPrice);             // Final Amount to be charged
            req.setOrderId("200321011");        // Unique Reference ID
            req.setItemsDescription("Auto Bits");  // Item description title
            req.setCustom1("This is the custom message 1");
            req.setCustom2("This is the custom message 2");
            req.getCustomer().setFirstName("firstName");
            req.getCustomer().setLastName("lastName");
            req.getCustomer().setEmail("email");
            req.getCustomer().setPhone(mobile);
            req.getCustomer().getAddress().setAddress("No.1, Galle Road");
            req.getCustomer().getAddress().setCity("Colombo");
            req.getCustomer().getAddress().setCountry("Sri Lanka");

            Intent intent = new Intent(this, PHMainActivity.class);
            intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
            PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);
            startActivityForResult(intent, 11001);
        }
    }

    private void processAfterPayment() {
        String orderDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());


        Map<String, Object> order = new HashMap<>();
        order.put("userId", userId);
        order.put("userName", fullName);
        order.put("userMobile", mobile);
        order.put("userAddress", address);
        order.put("totalPrice", checkoutTotalPrice);
        order.put("orderDate", orderDate);
        order.put("orderStatus", "Pending");

        List<Map<String, Object>> orderItems = new ArrayList<>();
        for (CartItem item : cartItems) {
            Map<String, Object> orderItem = new HashMap<>();
            orderItem.put("name", item.getProductName());
            orderItem.put("qty", item.getProductQuantity());
            orderItem.put("price", item.getProductPrice());
            orderItems.add(orderItem);
        }
        order.put("orderItems", orderItems);
        String orderId = db.collection("orders").document().getId();

        db.collection("orders").document(orderId)
                .set(order)
                .addOnSuccessListener(aVoid -> {
                    db.collection("cart").document(userId).delete()
                            .addOnSuccessListener(aVoid1 -> {

                                Log.d("Auto Bits", "Cart cleared successfully");
                                Intent intent = new Intent(CheckoutActivity.this, MainDrawerActivity.class);
                               startActivity(intent);
                            })
                            .addOnFailureListener(e -> Log.e("Auto Bits", "Failed to clear cart", e));
                })
                .addOnFailureListener(e -> Log.e("Auto Bits", "Failed to place order", e));
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 11001 && data != null && data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
            PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
            if (resultCode == Activity.RESULT_OK) {
                String msg;
                if (response != null) {
                    if (response.isSuccess()) {
                        msg = "Activity result:" + response.getData().toString();
                        Log.d("Auto Bits", msg);
                        processAfterPayment();

                    } else {
                        msg = "Result:" + response.toString();
                        Log.d("Auto Bits", msg);
                    }
                } else {
                    msg = "Result: no response";
                    Log.d("Auto Bits", msg);
                }

            } else if (resultCode == Activity.RESULT_CANCELED) {
                if (response != null) {

                    Log.d("Auto Bits", response.toString());



                } else {

                    Log.d("Auto Bits", "User Canceled the request");
                }

            }
        }
    }




}
