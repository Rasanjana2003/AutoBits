package lk.myapplication.autobits;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class UpdateProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView profileImageView;
    private Uri imageUri;
    private FirebaseFirestore db;
    private Cloudinary cloudinary;
    private EditText fnameField, lnameField, mobileField, emailField, passwordField, newPasswordField;
    private SharedPreferences sharedPreferences;

    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_profile);

        db = FirebaseFirestore.getInstance();

        profileImageView = findViewById(R.id.profileImageView);;
        Button updateProfileUser = findViewById(R.id.us_up_pro_button1);

        fnameField = findViewById(R.id.us_up_pro_edittext1);
        lnameField = findViewById(R.id.us_up_pro_edittext2);
        mobileField = findViewById(R.id.us_up_pro_edittext3);
        emailField = findViewById(R.id.us_up_pro_edittext4);
        passwordField = findViewById(R.id.us_up_pro_password1);
        newPasswordField = findViewById(R.id.us_up_pro_password2);

        // Set email field as non-editable
        emailField.setEnabled(false);

        // Load user data from SharedPreferences
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = sharedPreferences.getString("userId",null);
        loadUserData();

        // Initialize Cloudinary
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "df5yopuds",
                "api_key", "116949659878496",
                "api_secret", "WIaQr1TfOAliGx-B02ca_HK7Suo"
        ));

        profileImageView.setOnClickListener(v -> openGallery());


        updateProfileUser.setOnClickListener(v -> updateProfile());
    }

    private void loadUserData() {
        String fname = sharedPreferences.getString("firstName", "");
        String lname = sharedPreferences.getString("lastName", "");
        String mobile = sharedPreferences.getString("mobile", "");
        String email = sharedPreferences.getString("email", "");
        String profileImageUrl = sharedPreferences.getString("profileImageUrl", "");

        fnameField.setText(fname);
        lnameField.setText(lname);
        mobileField.setText(mobile);
        emailField.setText(email);

        if (!TextUtils.isEmpty(profileImageUrl)) {
            Picasso.get().load(profileImageUrl).into(profileImageView);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            profileImageView.setImageURI(imageUri);
        }
    }

    private void updateProfile() {
        String fname = fnameField.getText().toString().trim();
        String lname = lnameField.getText().toString().trim();
        String mobile = mobileField.getText().toString().trim();
        String email = emailField.getText().toString().trim(); // Email is loaded from SharedPreferences
        String password = passwordField.getText().toString().trim();
        String newPassword = newPasswordField.getText().toString().trim();

        if (TextUtils.isEmpty(fname) || TextUtils.isEmpty(lname) || TextUtils.isEmpty(mobile) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(newPassword)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

//        if (!password.equals(newPassword)) {
//            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
//            return;
//        }

//        progressBar.setVisibility(View.VISIBLE);

        // Upload image if selected, then update Firestore
        new Thread(() -> {
            String imageUrl = null;
            if (imageUri != null) {
                try {
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    Map uploadResult = cloudinary.uploader().upload(inputStream, ObjectUtils.emptyMap());
                    imageUrl = (String) uploadResult.get("secure_url");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }else {
                imageUrl="";
            }

            String finalImageUrl = imageUrl;
            runOnUiThread(() -> updateFirestore(email, fname, lname, mobile, newPassword, finalImageUrl));
        }).start();
    }

    private void updateFirestore(String email, String fname, String lname, String mobile, String password, String imageUrl) {
        DocumentReference userRef = db.collection("users").document(userId);
        Map<String, Object> userUpdates = new HashMap<>();
        userUpdates.put("fname", fname);
        userUpdates.put("lname", lname);
        userUpdates.put("mobile", mobile);
        userUpdates.put("password", password);

        if (imageUrl != null) {
            userUpdates.put("profileImageUrl", imageUrl);
        }

        userRef.update(userUpdates)
                .addOnSuccessListener(aVoid -> {
//                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(UpdateProfileActivity.this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show();

                    // Save updated data in SharedPreferences
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("firstName", fname);
                    editor.putString("lastName", lname);
                    editor.putString("mobile", mobile);
                    editor.putString("profileImageUrl", imageUrl);
                    editor.apply();

                })
                .addOnFailureListener(e -> {
//                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(UpdateProfileActivity.this, "Update Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}