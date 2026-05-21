package lk.myapplication.autobits;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class UserSignupActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_user_sign_up);

        db = FirebaseFirestore.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button goToSignin = findViewById(R.id.us_up_button2);
        goToSignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(UserSignupActivity.this, UserSigninActivity.class);
                startActivity(intent);
            }
        });

        Button signUpUser = findViewById(R.id.us_up_button1);
        signUpUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        EditText userSignUpEditText1 = findViewById(R.id.us_up_edittext1);
        EditText userSignUpEditText2 = findViewById(R.id.us_up_edittext2);
        EditText userSignUpEditText3 = findViewById(R.id.us_up_edittext3);
        EditText userSignUpEditText4 = findViewById(R.id.us_up_edittext4);
        EditText userSignUpEditPassword1 = findViewById(R.id.us_up_password1);
        EditText userSignUpEditPassword2 = findViewById(R.id.us_up_password2);

        String fname = userSignUpEditText1.getText().toString().trim();
        String lname = userSignUpEditText2.getText().toString().trim();
        String email = userSignUpEditText3.getText().toString().trim();
        String mobile = userSignUpEditText4.getText().toString().trim();
        String password = userSignUpEditPassword1.getText().toString();
        String confirmPassword = userSignUpEditPassword2.getText().toString();

        if (TextUtils.isEmpty(fname) || TextUtils.isEmpty(lname) || TextUtils.isEmpty(mobile) ||
                TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

//        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
//            Toast.makeText(this, "Enter a valid email!", Toast.LENGTH_SHORT).show();
//            return;
//        }

        if (mobile.length() < 10) {
            Toast.makeText(this, "Enter a valid mobile number!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            return;
        }

        saveUserToFirestore(fname, lname, mobile, email, password);
    }

    private void saveUserToFirestore(String fname, String lname, String mobile, String email, String password) {
        Map<String, Object> user = new HashMap<>();
        user.put("fname", fname);
        user.put("lname", lname);
        user.put("mobile", mobile);
        user.put("email", email);
        user.put("password", password);  // Ideally, encrypt this before saving
        user.put("status", "active");
        user.put("profileImageUrl", ""); // Placeholder for now

        db.collection("users")
                .add(user)
                .addOnSuccessListener(new com.google.android.gms.tasks.OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Toast.makeText(UserSignupActivity.this, "Signup successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(UserSignupActivity.this, UserSigninActivity.class);
                        startActivity(intent);
                        finish();
                    }
                })
                .addOnFailureListener(new com.google.android.gms.tasks.OnFailureListener() {
                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(UserSignupActivity.this, "Signup failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
