package lk.myapplication.autobits;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import lk.myapplication.autobits.navdrawer.models.Product;

public class ProductRegistrationActivity extends AppCompatActivity {
    private EditText priceField, quantityField, descriptionField,nameField;
    private RadioGroup conditionGroup;
    private Spinner vehicleTypeSpinner;
    private ImageView image1, image2, image3;
    private Button registerButton;
    private Uri imageUri1, imageUri2, imageUri3;
    private ProgressDialog progressDialog;
    private FirebaseFirestore db;
    private Cloudinary cloudinary;
    private ActivityResultLauncher<String> imagePicker;
    private int currentImageSelection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_registration);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            window.setStatusBarColor(getResources().getColor(R.color.yellow));

        }



        // Initialize Cloudinary with credentials (Replace with secure method)
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "df5yopuds",
                "api_key", "116949659878496",
                "api_secret", "WIaQr1TfOAliGx-B02ca_HK7Suo"
        ));

        conditionGroup = findViewById(R.id.conditionGroup);
        vehicleTypeSpinner = findViewById(R.id.vehicleTypeSpinner);
        priceField = findViewById(R.id.pr_edittext1);
        quantityField = findViewById(R.id.pr_edittext2);
        descriptionField = findViewById(R.id.pr_edittext3);
        nameField = findViewById(R.id.pr_edittext4);
        image1 = findViewById(R.id.pr_image1);
        image2 = findViewById(R.id.pr_image2);
        image3 = findViewById(R.id.pr_image3);
        registerButton = findViewById(R.id.pr_button2);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Uploading product...");

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize Spinner
        vehicleTypeSpinner = findViewById(R.id.vehicleTypeSpinner);

        // Load vehicle types from Firestore
        loadVehicleTypes();


        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                switch (currentImageSelection) {
                    case 1:
                        imageUri1 = uri;
                        image1.setImageURI(uri);
                        break;
                    case 2:
                        imageUri2 = uri;
                        image2.setImageURI(uri);
                        break;
                    case 3:
                        imageUri3 = uri;
                        image3.setImageURI(uri);
                        break;
                }
            }
        });

        image1.setOnClickListener(v -> selectImage(1));
        image2.setOnClickListener(v -> selectImage(2));
        image3.setOnClickListener(v -> selectImage(3));

        registerButton.setOnClickListener(v -> uploadProduct());

    }

    private void loadVehicleTypes() {
        db.collection("vehicle_types").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                ArrayList<String> vehicleTypes = new ArrayList<>();
                vehicleTypes.add("Select Vehicle Type");

                for (DocumentSnapshot document : task.getResult()) {
                    String vehicleType = document.getString("name"); // Ensure Firestore field name is "name"
                    if (vehicleType != null) {
                        vehicleTypes.add(vehicleType);
                    }
                }

                // Set data to Spinner
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vehicleTypes);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                vehicleTypeSpinner.setAdapter(adapter);

            } else {
                Toast.makeText(this, "Failed to load vehicle types", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void selectImage(int imageNumber) {
        currentImageSelection = imageNumber;
        imagePicker.launch("image/*");
    }

    private void uploadProduct() {
        String price = priceField.getText().toString().trim();
        String name = nameField.getText().toString().trim();
        String quantity = quantityField.getText().toString().trim();
        String description = descriptionField.getText().toString().trim();
        String vehicleType = vehicleTypeSpinner.getSelectedItem().toString();
        RadioButton selectedCondition = findViewById(conditionGroup.getCheckedRadioButtonId());
        String condition = (selectedCondition != null) ? selectedCondition.getText().toString() : "";

        Log.i("AutoBitslog",price);
        Log.i("AutoBitslog",quantity);
        Log.i("AutoBitslog",description);
        Log.i("AutoBitslog",vehicleType);
        Log.i("AutoBitslog",condition);


        // Validate user input
        if (TextUtils.isEmpty(price) || TextUtils.isEmpty(quantity) || TextUtils.isEmpty(description) || TextUtils.isEmpty(condition) || "Select Vehicle Type".equals(vehicleType)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        new Thread(() -> {
            try {
                String imageUrl1 = (imageUri1 != null) ? uploadImage(imageUri1) : null;
                String imageUrl2 = (imageUri2 != null) ? uploadImage(imageUri2) : null;
                String imageUrl3 = (imageUri3 != null) ? uploadImage(imageUri3) : null;

                Map<String, Object> productData = new HashMap<>();
                productData.put("name", name);
                productData.put("price", price);
                productData.put("quantity", quantity);
                productData.put("description", description);
                productData.put("vehicleType", vehicleType);
                productData.put("condition", condition);
                if (imageUrl1 != null) productData.put("image1", imageUrl1);
                if (imageUrl2 != null) productData.put("image2", imageUrl2);
                if (imageUrl3 != null) productData.put("image3", imageUrl3);



                CollectionReference productRef = db.collection("product");
                String productId = productRef.document().getId();

                Product product = new Product();
                product.setProductId(productId);
                product.setName(name);
                product.setPrice(Double.parseDouble(price));
                product.setQuantity(Integer.parseInt(quantity));
                product.setDescription(description);
                product.setVehicleType(vehicleType);
                product.setCondition(condition);
                product.setImage1(imageUrl1);
                product.setImage2(imageUrl2);
                product.setImage3(imageUrl3);

                productRef.document(productId).set(product).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            progressDialog.dismiss();
                            Toast.makeText(ProductRegistrationActivity.this, "Product Registered Successfully", Toast.LENGTH_SHORT).show();
                            resetFields();
                        }
                    }
                });


            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(ProductRegistrationActivity.this, "Image upload failed", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private String uploadImage(Uri imageUri) throws IOException {
        if (imageUri == null) return null;
        InputStream inputStream = getContentResolver().openInputStream(imageUri);
        Map uploadResult = cloudinary.uploader().upload(inputStream, ObjectUtils.emptyMap());
        return (String) uploadResult.get("secure_url");
    }

    private void resetFields() {
        priceField.setText("");
        quantityField.setText("");
        descriptionField.setText("");
        conditionGroup.clearCheck();
        vehicleTypeSpinner.setSelection(0);
        image1.setImageResource(R.drawable.image_upload_removebg_preview);
        image2.setImageResource(R.drawable.image_upload_removebg_preview);
        image3.setImageResource(R.drawable.image_upload_removebg_preview);
        imageUri1 = null;
        imageUri2 = null;
        imageUri3 = null;
    }
}
