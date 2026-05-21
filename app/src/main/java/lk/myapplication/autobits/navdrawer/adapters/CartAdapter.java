package lk.myapplication.autobits.navdrawer.adapters;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lk.myapplication.autobits.R;
import lk.myapplication.autobits.navdrawer.models.CartItem;


public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final Context context;
    private final List<CartItem> cartItems;


    private EditText fullNameEditText, phoneNumberEditText, streetAddressEditText, cityStateZipEditText;
    private Button placeOrderButton;
    private FirebaseFirestore db;
    private SharedPreferences sharedPreferences;

    public CartAdapter(Context context, List<CartItem> cartItems) {
        this.context = context;
        this.cartItems = cartItems;
    }

    @Override
    public CartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(CartViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);

        // Bind data to views
        holder.productName.setText(cartItem.getProductName());
        holder.productPrice.setText("Rs. " + cartItem.getProductPrice());
        holder.productQuantity.setText(String.valueOf(cartItem.getProductQuantity()));

        holder.removeItemButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                removeItemFromCart(cartItem.getProductId());

                cartItems.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position,cartItems.size());
            }
        });

        // Load product image using Glide
        Glide.with(context)
                .load(cartItem.getProductImageUrl())
                .into(holder.productImage);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }
    private void removeItemFromCart1(String itemId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        SharedPreferences sharedPreferences = context.getSharedPreferences("UserPrefs",Context.MODE_PRIVATE);

        String userId = sharedPreferences.getString("userId",null);
        db.collection("cart").document(userId) // Assuming each user has a cart document
                .collection("items").document(itemId) // Assuming items are stored in a subcollection
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Item removed from cart", Toast.LENGTH_SHORT).show();
                    //loadCartData(); // Refresh cart data after removal
                    notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Failed to remove item", Toast.LENGTH_SHORT).show()
                );
    }



    private void removeItemFromCart(String productId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        SharedPreferences sharedPreferences = context.getSharedPreferences("UserPrefs",Context.MODE_PRIVATE);
        String userId = sharedPreferences.getString("userId",null);
        DocumentReference cartRef = db.collection("cart").document(userId);

        cartRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                List<Map<String, Object>> items = (List<Map<String, Object>>) documentSnapshot.get("items");

                if (items != null) {
                    Map<String, Object> itemToRemove = null;

                    // Find the item that matches the given productId
                    for (Map<String, Object> item : items) {
                        if (item.get("productId").equals(productId)) {
                            itemToRemove = item;
                            break;
                        }
                    }

                    if (itemToRemove != null) {
                        // Remove the item using arrayRemove()
                        cartRef.update("items", FieldValue.arrayRemove(itemToRemove))
                                .addOnSuccessListener(aVoid -> {


                                    Toast.makeText(context, "Item removed from cart", Toast.LENGTH_SHORT).show();

                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(context, "Failed to remove item", Toast.LENGTH_SHORT).show()
                                );
                    }
                }
            }
        });
    }

    public class p extends AppCompatActivity {


        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_checkout);

            // Initialize views
            fullNameEditText = findViewById(R.id.fullNameEditText);
            phoneNumberEditText = findViewById(R.id.phoneNumberEditText);
            streetAddressEditText = findViewById(R.id.streetAddressEditText);
            placeOrderButton = findViewById(R.id.placeOrderButton);

            // Initialize Firestore and SharedPreferences
            db = FirebaseFirestore.getInstance();
            sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

            // Set the click listener for the "Place Order" button
           // placeOrderButton.setOnClickListener(v -> placeOrder());
        }

        private void placeOrder1() {
            String fullName = fullNameEditText.getText().toString().trim();
            String phoneNumber = phoneNumberEditText.getText().toString().trim();
            String streetAddress = streetAddressEditText.getText().toString().trim();

            // Validate the address fields
            if (fullName.isEmpty() || phoneNumber.isEmpty() || streetAddress.isEmpty()) {
                Toast.makeText(this, "Please fill in all the address fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = sharedPreferences.getString("userId", null);
            if (userId == null) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get cart items
            DocumentReference cartRef = db.collection("cart").document(userId);
            cartRef.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    List<Map<String, Object>> items = (List<Map<String, Object>>) documentSnapshot.get("items");

                    if (items != null && !items.isEmpty()) {
                        double totalPrice = calculateTotalPrice(items);

                        // Create order object
                        Map<String, Object> order = new HashMap<>();
                        order.put("userId", userId);
                        order.put("fullName", fullName);
                        order.put("phoneNumber", phoneNumber);
                        order.put("streetAddress", streetAddress);
                        order.put("items", items);
                        order.put("totalPrice", totalPrice);
                        order.put("status", "Pending");
                        order.put("timestamp", FieldValue.serverTimestamp());

                        // Save the order in the orders collection
                        db.collection("orders").add(order)
                                .addOnSuccessListener(documentReference -> {
                                    // Clear the cart
                                    cartRef.update("items", FieldValue.arrayRemove(items.toArray()))
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(this, "Order placed successfully", Toast.LENGTH_SHORT).show();
                                                finish();  // Go back to previous activity (or home screen)
                                            })
                                            .addOnFailureListener(e -> Toast.makeText(this, "Failed to clear cart", Toast.LENGTH_SHORT).show());
                                })
                                .addOnFailureListener(e -> Toast.makeText(this, "Failed to place order", Toast.LENGTH_SHORT).show());
                    } else {
                        Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                    }
                }
            }).addOnFailureListener(e -> Toast.makeText(this, "Failed to get cart data", Toast.LENGTH_SHORT).show());
        }

        private double calculateTotalPrice(List<Map<String, Object>> items) {
            double totalPrice = 0.0;
            for (Map<String, Object> item : items) {
                if (item.containsKey("price")) {
                    totalPrice += (double) item.get("price");
                }
            }
            return totalPrice;
        }
    }





    public static class CartViewHolder extends RecyclerView.ViewHolder {

        ImageView productImage;
        TextView productName, productPrice, productQuantity;
        Button decreaseQuantity, increaseQuantity;
        ImageView removeItemButton;

        public CartViewHolder(View itemView) {
            super(itemView);

            // Initialize views
            productImage = itemView.findViewById(R.id.cartProductImageView);
            productName = itemView.findViewById(R.id.cartProductNameTextView);
            productPrice = itemView.findViewById(R.id.cartProductPriceTextView);
            productQuantity = itemView.findViewById(R.id.cartProductQuantityTextView);
            decreaseQuantity = itemView.findViewById(R.id.decreaseQuantityButton);
            increaseQuantity = itemView.findViewById(R.id.increaseQuantityButton);
            removeItemButton = itemView.findViewById(R.id.removeItemButton);

            // Optional: Add listeners for buttons if you want to handle quantity changes and item removal
            // decreaseQuantity.setOnClickListener(...);
            // increaseQuantity.setOnClickListener(...);
            // removeItemButton.setOnClickListener(...);
        }
    }
}
