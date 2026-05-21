package lk.myapplication.autobits;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.myapplication.autobits.navdrawer.MainDrawerActivity;

public class UserSigninActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_sign_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance(); // Initialize Firestore

        Button goToSignup = findViewById(R.id.us_in_button2);
        goToSignup.setOnClickListener(view -> {
            Intent intent = new Intent(UserSigninActivity.this, UserSignupActivity.class);
            startActivity(intent);
        });

        Button signInUser = findViewById(R.id.us_in_button1);
        signInUser.setOnClickListener(view -> {
            EditText emailEditText = findViewById(R.id.us_in_edittext1);
            EditText passwordEditText = findViewById(R.id.us_in_password1);

            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(UserSigninActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            signInUser(email, password);
        });
    }

    private void signInUser(String email, String password) {
        db.collection("users")
                .whereEqualTo("email", email)
                .whereEqualTo("password", password)
                .limit(1) // To get only one document
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);
                        String storedPassword = document.getString("password");
                        String status = document.getString("status");

                        if (storedPassword != null && storedPassword.equals(password)) {
                            if (status != null && status.equals("active")) {
                                // Retrieve User Details
                                String userId = document.getId(); // Firestore Document ID
                                String fname = document.getString("fname");
                                String lname = document.getString("lname");
                                String mobile = document.getString("mobile");
//                                 email = document.getString("email");

                                // Save User Details in SharedPreferences
                                saveUserToPreferences(userId, fname, lname, email, mobile);

                                Toast.makeText(UserSigninActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                                // Redirect to Home Page
                                Intent intent = new Intent(UserSigninActivity.this, MainDrawerActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(UserSigninActivity.this, "Your account is inactive", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(UserSigninActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(UserSigninActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("FirestoreError", "Error signing in", e);
                    Toast.makeText(UserSigninActivity.this, "Login failed. Try again.", Toast.LENGTH_SHORT).show();
                });
    }
    private void saveUserToPreferences(String userId, String fname, String lname, String email, String mobile) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putString("userId", userId);
        editor.putString("firstName", fname);
        editor.putString("lastName", lname);
        editor.putString("email", email);
        editor.putString("mobile", mobile);

        editor.apply(); // Save data asynchronously
    }

}
