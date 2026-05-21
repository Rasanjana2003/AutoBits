package lk.myapplication.autobits;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import lk.myapplication.autobits.navdrawer.models.Cart;
import lk.myapplication.autobits.navdrawer.models.CartItem;
import lk.myapplication.autobits.navdrawer.models.Product;
import lk.myapplication.autobits.navdrawer.models.WishlistItem;

public class SingleProductActivity extends AppCompatActivity {

    private ImageView productImageView;
    private TextView productNameTextView, productCategoryTextView, productDescriptionTextView;
    private TextView productPriceTextView, productAvailableQuantityTextView, productQuantityTextView;
    private Button increaseQuantityButton, decreaseQuantityButton, AddtoCarttButton, WishlistButton;

    private TabLayout tabLayout;

    private ViewPager2 viewPager;
    private FirebaseFirestore db;
    private String productId,image1;

    private  double price;
    private int currentQuantity = 1;
    private int availableQuantity = 0;
    private Cloudinary cloudinary; // FIXED: Declare Cloudinary globally

    private Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_product);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            window.setStatusBarColor(getResources().getColor(R.color.white));

        }
// Check internet connection
        if (!isInternetAvailable()) {
            showNoInternetDialog();
            return;
        }

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize Cloudinary
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "df5yopuds",
                "api_key", "116949659878496",
                "api_secret", "WIaQr1TfOAliGx-B02ca_HK7Suo"
        ));

        // Get productId from intent
        productId = getIntent().getStringExtra("PRODUCT_ID");

        // Initialize Views
        viewPager = findViewById(R.id.productImageView);
        productNameTextView = findViewById(R.id.productNameTextView);
        productCategoryTextView = findViewById(R.id.productCategoryTextView);
        productDescriptionTextView = findViewById(R.id.productDescriptionTextView);
        productPriceTextView = findViewById(R.id.productPriceTextView);
        productAvailableQuantityTextView = findViewById(R.id.productAvailableQuantityTextView);
        productQuantityTextView = findViewById(R.id.productQuantityTextView1);
        increaseQuantityButton = findViewById(R.id.increaseQuantityButton);
        decreaseQuantityButton = findViewById(R.id.decreaseQuantityButton);
        AddtoCarttButton = findViewById(R.id.updateProductButton);
        WishlistButton = findViewById(R.id.deleteProductButton);
        tabLayout=findViewById(R.id.tabLayout);


        // Load Product Data
        loadProductDetails();

        // Quantity Stepper Logic
        increaseQuantityButton.setOnClickListener(v -> increaseQuantity());
        decreaseQuantityButton.setOnClickListener(v -> decreaseQuantity());

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs",MODE_PRIVATE);
        String userId = sharedPreferences.getString("userId",null);
        // Update & Delete Actions
        WishlistButton.setOnClickListener(v -> {
            WishlistItem wishlistProduct = new WishlistItem(productId,productNameTextView.getText().toString(),image1,price);

            addToWishlist(userId,product);

        });
        AddtoCarttButton.setOnClickListener(v -> addToCart(userId));
    }

    private void loadProductDetails() {
        if (productId == null) {
            Toast.makeText(this, "Product ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        DocumentReference productRef = db.collection("product").document(productId); // FIXED: Consistent collection name
        productRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {

                product = documentSnapshot.toObject(Product.class);
                // Retrieve data
                String name = documentSnapshot.getString("name");
                String category = documentSnapshot.getString("category");
                String description = documentSnapshot.getString("description");
                image1 = documentSnapshot.getString("image1");
                String image2 = documentSnapshot.getString("image2");
                String image3 = documentSnapshot.getString("image3");
                price = documentSnapshot.getDouble("price");
                availableQuantity = Objects.requireNonNull(documentSnapshot.getLong("quantity")).intValue();

                // Update UI
                productNameTextView.setText(name);
                productCategoryTextView.setText(category);
                productDescriptionTextView.setText(description);
                productPriceTextView.setText(String.format("Price: Rs.%.2f", price));
                productAvailableQuantityTextView.setText(String.format("Available: %d", availableQuantity));

                // Load Image using Glide

                setupViewPager();

                //Glide.with(this).load(image1).into(productImageView);
            } else {
                Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error loading product", Toast.LENGTH_SHORT).show()
        );
    }

    // Method to check internet connection
    private boolean isInternetAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
        return false;
    }

    // Show No Internet Dialog
    private void showNoInternetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("No Internet Connection")
                .setMessage("Please check your internet connection and try again.")
                .setCancelable(false)
                .setPositiveButton("Retry", (dialog, which) -> {
                    if (isInternetAvailable()) {
                        recreate(); // Restart the activity
                    } else {
                        showNoInternetDialog(); // Show dialog again if still no internet
                    }
                })
                .setNegativeButton("Exit", (dialog, which) -> finish())
                .show();
    }





    private void increaseQuantity() {
        if (currentQuantity < availableQuantity) {
            currentQuantity++;
            productQuantityTextView.setText(String.valueOf(currentQuantity));
        } else {
            Toast.makeText(this, "Not enough stock available", Toast.LENGTH_SHORT).show();
        }
    }

    private void decreaseQuantity() {
        if (currentQuantity > 1) {
            currentQuantity--;
            productQuantityTextView.setText(String.valueOf(currentQuantity));
        }
    }

    private void wishlist() {


    }


    private void addToWishlist(String userId, Product product) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference wishlistRef = db.collection("wishlist").document(userId);

        wishlistRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                List<Map<String, Object>> wishlistItemsList = new ArrayList<>();

                if (document.exists()) {
                    wishlistItemsList = (List<Map<String, Object>>) document.get("items");
                }

                // Convert maps to WishlistItem objects
                List<WishlistItem> wishlistItems = new ArrayList<>();
                if (wishlistItemsList != null) {
                    for (Map<String, Object> itemMap : wishlistItemsList) {
                        wishlistItems.add(convertMapToWishlistItem(itemMap));
                    }
                }

                // Check if the product is already in the wishlist
                boolean itemExists = false;
                for (WishlistItem item : wishlistItems) {
                    if (item.getProductId().equals(product.getProductId())) {
                        itemExists = true;
                        break;
                    }
                }

                if (!itemExists) {
                    // Convert Product to WishlistItem and add it
                    WishlistItem newItem = new WishlistItem(product.getProductId(),
                            product.getName(),
                            product.getImage1(),
                            product.getPrice());
                    wishlistItems.add(newItem);

                    // If the document doesn't exist, use `set()` instead of `update()`
                    wishlistRef.set(Collections.singletonMap("items", wishlistItems))
                            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Added to Wishlist", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> {
                                Log.e("FirestoreError", "Error adding to Wishlist: " + e.getMessage());
                                Toast.makeText(this, "Failed to add to Wishlist: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                } else {
                    Toast.makeText(this, "Product is already in Wishlist", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }



    private WishlistItem convertMapToWishlistItem(Map<String, Object> itemMap) {
        String productId = (String) itemMap.get("productId");
        String productName = (String) itemMap.get("productName");
        double productPrice = (Double) itemMap.get("productPrice");
        String productImageUrl = (String) itemMap.get("productImageUrl");


        return new WishlistItem(productId,productName,productImageUrl,productPrice);
    }



    private void addToCart(String userId) {


        String productId = product.getProductId();
        String productName = product.getName();
        double productPrice = product.getPrice();
        String productImageUrl = product.getImage1(); // Assuming the first image is the main one
        String productCategory = product.getVehicleType();
        int productQuantity = Integer.parseInt(productQuantityTextView.getText().toString()); // Quantity selected by the user

        // Create a new product item for the cart
        CartItem newItem = new CartItem(productCategory,productId,productImageUrl,productName,productPrice,productQuantity);

        // Get reference to the user's cart document
        DocumentReference cartRef = FirebaseFirestore.getInstance().collection("cart").document(userId);

        // Fetch the existing cart or create a new one if it doesn't exist
        cartRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();

                // If the cart already exists, update it
                if (document.exists()) {
                    List<Map<String, Object>> items = (List<Map<String, Object>>) document.get("items");

                    // Convert each map to a CartItem
                    List<CartItem> cartItems = new ArrayList<>();
                    for (Map<String, Object> itemMap : items) {
                        CartItem item = convertMapToCartItem(itemMap);
                        cartItems.add(item);
                    }

                    // Check if the item already exists in the cart
                    boolean itemExists = false;
                    for (CartItem item : cartItems) {
                        if (item.getProductId().equals(productId)) {
                            item.setProductQuantity(item.getProductQuantity() + productQuantity); // Update the quantity
                            itemExists = true;
                            Toast.makeText(this, "Quantity Updated", Toast.LENGTH_SHORT).show();
                            break;
                        }
                    }

                    // If the item is new, add it to the cart
                    if (!itemExists) {
                        cartItems.add(newItem);
                        Toast.makeText(this, "Add To Cart successfull", Toast.LENGTH_SHORT).show();
                    }

                    // Update the cart with the new items and recalculate the total price

                    cartRef.update("items", cartItems);

                } else {
                    // Create a new cart document for the user
                    List<CartItem> items = new ArrayList<>();
                    items.add(newItem);


                    cartRef.set(new Cart(userId, items));
                }
            } else {
                // Handle error
            }
        });
    }


    private CartItem convertMapToCartItem(Map<String, Object> itemMap) {
        String productId = (String) itemMap.get("productId");
        String productName = (String) itemMap.get("productName");
//        double productPrice = ((Long) itemMap.get("productPrice")).doubleValue();
        double productPrice = (Double) itemMap.get("productPrice");
        int productQuantity = ((Long) itemMap.get("productQuantity")).intValue(); // Handle Long to int conversion
        String productImageUrl = (String) itemMap.get("productImageUrl");
        String productCategory = (String) itemMap.get("productCategory");

        return new CartItem(productCategory,productId,productImageUrl,productName,productPrice,productQuantity);
    }






    private void setupViewPager() {
        if (product != null && product.getImage1() != null) {
            List<String> productImages = new ArrayList<>();
            productImages.add(product.getImage1());
            productImages.add(product.getImage2());
            productImages.add(product.getImage3());
            ProductImageAdapter adapter = new ProductImageAdapter(productImages);
            viewPager.setAdapter(adapter);
            new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
                @Override
                public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                }
            }).attach();        }
    }





    private static class ProductImageAdapter extends RecyclerView.Adapter<ProductImageAdapter.ImageViewHolder> {

        private List<String> imageUrls;

        public ProductImageAdapter(List<String> imageUrls) {
            this.imageUrls = imageUrls;
        }

        @Override
        public ImageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_image, parent, false);
            return new ImageViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ImageViewHolder holder, int position) {
            String imageUrl = imageUrls.get(position);
            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .into(holder.imageView);
        }

        @Override
        public int getItemCount() {
            return imageUrls.size();
        }

        public static class ImageViewHolder extends RecyclerView.ViewHolder {

            ImageView imageView;

            public ImageViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.product_image);
            }
        }
    }

}
