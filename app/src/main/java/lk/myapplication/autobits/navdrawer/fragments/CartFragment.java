package lk.myapplication.autobits.navdrawer.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import lk.myapplication.autobits.CheckoutActivity;
import lk.myapplication.autobits.R;
import lk.myapplication.autobits.navdrawer.adapters.CartAdapter;
import lk.myapplication.autobits.navdrawer.models.CartItem;

public class CartFragment extends Fragment {

    private RecyclerView recyclerView;
    private CartAdapter cartAdapter;
    private List<CartItem> cartItems;
    private FirebaseFirestore db;
    private String userId;
    private TextView totalPriceTextView;
    private Button checkoutButton;

    public CartFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        recyclerView = view.findViewById(R.id.cartRecyclerView);
        totalPriceTextView = view.findViewById(R.id.order_history_total);
        checkoutButton = view.findViewById(R.id.checkoutButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        cartItems = new ArrayList<>();
        cartAdapter = new CartAdapter(getContext(), cartItems);
        recyclerView.setAdapter(cartAdapter);

        SharedPreferences sharedPreferences = getContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = sharedPreferences.getString("userId", null);

        db = FirebaseFirestore.getInstance();

        // Load the cart data
        loadCartData();

        // Handle checkout button click
        checkoutButton.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(getContext(), "Cart is empty!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Proceeding to Checkout!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getContext(), CheckoutActivity.class);
                startActivity(intent);
            }
        });

        return view;
    }

    private void loadCartData() {
        if (userId != null) {
            db.collection("cart").document(userId).get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            DocumentSnapshot doc = task.getResult();
                            if (doc.exists()) {
                                List<HashMap<String, Object>> items = (List<HashMap<String, Object>>) doc.get("items");
                                if (items != null) {
                                    cartItems.clear();
                                    double totalPrice = 0.0;

                                    for (HashMap<String, Object> itemMap : items) {
                                        String productId = (String) itemMap.get("productId");
                                        String productCategory = (String) itemMap.get("productCategory");
                                        String productImageUrl = (String) itemMap.get("productImageUrl");
                                        String productName = (String) itemMap.get("productName");
                                        double productPrice = (double) itemMap.get("productPrice");
                                        int productQuantity = ((Long) itemMap.get("productQuantity")).intValue();

                                        CartItem cartItem = new CartItem(productCategory, productId, productImageUrl, productName, productPrice, productQuantity);
                                        cartItems.add(cartItem);

                                        // Calculate total price
                                        totalPrice += productPrice * productQuantity;
                                    }

                                    cartAdapter.notifyDataSetChanged();

                                    // Update total price in UI
                                    totalPriceTextView.setText(String.format("Total: Rs%.2f", totalPrice));
                                }
                            }
                        } else {
                            Toast.makeText(getActivity(), "Failed to load cart products", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            Toast.makeText(getActivity(), "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }
}
