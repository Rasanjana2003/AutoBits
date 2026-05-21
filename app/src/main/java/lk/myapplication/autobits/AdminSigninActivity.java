package lk.myapplication.autobits;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import lk.myapplication.autobits.drawer.MainAdminActivity;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;

public class AdminSigninActivity extends AppCompatActivity {

    private EditText etEmail, etVerification;
    private Button btnGetCode, btnSignin;
    private OkHttpClient client;
    private String receivedCode = ""; // Store the verification code from the server
    private static final String SERVER_URL = "https://44c1-45-121-90-188.ngrok-free.app/AutoBits/AdminSignin"; // Change to your actual server URL

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_admin_signin);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            window.setStatusBarColor(getResources().getColor(R.color.yellow));
        }

        etEmail = findViewById(R.id.admin_email_textfield);
        etVerification = findViewById(R.id.admin_verification_textfield);
        btnGetCode = findViewById(R.id.button3);
        btnSignin = findViewById(R.id.button2);
        client = new OkHttpClient();

        btnGetCode.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            if (!email.isEmpty()) {
                sendVerificationCode(email);
            } else {
                Toast.makeText(AdminSigninActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
            }
        });

        btnSignin.setOnClickListener(v -> {
            String enteredCode = etVerification.getText().toString().trim();
            if (enteredCode.equals(receivedCode)) {
                Toast.makeText(AdminSigninActivity.this, "Sign-in successful!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(AdminSigninActivity.this, MainAdminActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(AdminSigninActivity.this, "Incorrect verification code!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendVerificationCode(String email) {
        Gson gson = new Gson();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("email", email);

        RequestBody body = RequestBody.create(gson.toJson(jsonObject), MediaType.get("application/json"));

        Request request = new Request.Builder()
                .url(SERVER_URL)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(AdminSigninActivity.this, "Failed to send code", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        if (jsonResponse.has("verificationCode")) {
                            receivedCode = jsonResponse.getString("verificationCode");
                            runOnUiThread(() -> Toast.makeText(AdminSigninActivity.this, "Verification code sent!", Toast.LENGTH_SHORT).show());
                        } else {
                            runOnUiThread(() -> Toast.makeText(AdminSigninActivity.this, "Error: No verification code received!", Toast.LENGTH_SHORT).show());
                        }
                    } catch (JSONException e) {
                        runOnUiThread(() -> Toast.makeText(AdminSigninActivity.this, "Error parsing response", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(AdminSigninActivity.this, "Error sending code", Toast.LENGTH_SHORT).show());
                }
            }
        });
    }
}