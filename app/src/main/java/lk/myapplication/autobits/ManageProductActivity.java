package lk.myapplication.autobits;

import android.app.ProgressDialog;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.*;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import java.util.*;

public class ManageProductActivity extends AppCompatActivity {
    private EditText productName, productDescription, productPrice, productQuantity;
    private SearchView searchBar;
    private Spinner categorySpinner;
    private ImageView image1, image2, image3;
    private Button selectImageButton, updateButton, deleteButton;
    private ProgressDialog progressDialog;
    private FirebaseFirestore db;
    private Cloudinary cloudinary;
    private Uri imageUri1, imageUri2, imageUri3;
    private ActivityResultLauncher<String> imagePicker;
    private int currentImageSelection;
    private String productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_product);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            window.setStatusBarColor(getResources().getColor(R.color.yellow));

        }

        db = FirebaseFirestore.getInstance();
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "df5yopuds",
                "api_key", "116949659878496",
                "api_secret", "WIaQr1TfOAliGx-B02ca_HK7Suo"
        ));

        productName = findViewById(R.id.productName);
        productDescription = findViewById(R.id.productDescription);
        productPrice = findViewById(R.id.productPrice);
        productQuantity = findViewById(R.id.productQuantity);
        categorySpinner = findViewById(R.id.categorySpinner);
        image1 = findViewById(R.id.image1);
        image2 = findViewById(R.id.image2);
        image3 = findViewById(R.id.image3);
        selectImageButton = findViewById(R.id.selectImageButton);
        updateButton = findViewById(R.id.updateButton);
        deleteButton = findViewById(R.id.deleteButton);
        searchBar = findViewById(R.id.searchBar);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Processing...");

        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                if (currentImageSelection == 1) {
                    imageUri1 = uri;
                    image1.setImageURI(uri);
                } else if (currentImageSelection == 2) {
                    imageUri2 = uri;
                    image2.setImageURI(uri);
                } else if (currentImageSelection == 3) {
                    imageUri3 = uri;
                    image3.setImageURI(uri);
                }
            }
        });

        loadCategories();

        image1.setOnClickListener(v -> selectImage(1));
        image2.setOnClickListener(v -> selectImage(2));
        image3.setOnClickListener(v -> selectImage(3));

        searchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchProduct(query.trim());
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchProduct(newText.trim());
                return true;
            }
        });

        updateButton.setOnClickListener(v -> updateProduct());
        deleteButton.setOnClickListener(v -> deleteProduct());
    }

    private void loadCategories() {
        db.collection("vehicle_types").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<String> categories = new ArrayList<>();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    categories.add(doc.getString("name"));
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                categorySpinner.setAdapter(adapter);
            }
        });
    }

    private void selectImage(int imageNumber) {
        currentImageSelection = imageNumber;
        imagePicker.launch("image/*");
    }

    private void searchProduct(String query) {
        if (TextUtils.isEmpty(query)) {
            return;
        }

        // Log the query to ensure we're sending the correct data
        Log.d("AutoBitslog", "Searching for: " + query);

        db.collection("product")
                .get()  // Retrieve all products for testing
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Log.d("AutoBitslog", "Document data: " + doc.getData());
                            String name = doc.getString("name");
                            if (name != null && name.toLowerCase().contains(query.toLowerCase())) {
                                populateFields(doc);
                                productId = doc.getId();
                                break;
                            }
                        }
                    } else {
                        Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Search failed. Try again later.", Toast.LENGTH_SHORT).show();
                    Log.e("AutoBitslog", "Error during search", e);
                });
    }




    private void populateFields(DocumentSnapshot document) {
        productName.setText(document.getString("name"));
        productDescription.setText(document.getString("description"));
       // productPrice.setText(document.getString("price"));
        productPrice.setText(document.getDouble("price").toString());
        //productQuantity.setText(document.getString("quantity"));
        productQuantity.setText(document.getLong("quantity").toString());
    }

    private void updateProduct() {
        if (TextUtils.isEmpty(productId)) {
            Toast.makeText(this, "Search for a product first", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();
        new Thread(() -> {
            try {
                Map<String, Object> productData = new HashMap<>();
                productData.put("name", productName.getText().toString().trim());
                productData.put("description", productDescription.getText().toString().trim());
                productData.put("price", productPrice.getText().toString().trim());
                productData.put("quantity", productQuantity.getText().toString().trim());
                db.collection("product").document(productId).update(productData)
                        .addOnSuccessListener(aVoid -> {
                            progressDialog.dismiss();
                            Toast.makeText(this, "Product updated successfully", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            progressDialog.dismiss();
                            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                        });
            } catch (Exception e) {
                progressDialog.dismiss();
                e.printStackTrace();
            }
        }).start();
    }

    private void deleteProduct() {
        if (TextUtils.isEmpty(productId)) {
            Toast.makeText(this, "Search for a product first", Toast.LENGTH_SHORT).show();
            return;
        }
        db.collection("product").document(productId).delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Product deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show());
    }
}
