package lk.myapplication.autobits.navdrawer.fragments;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import lk.myapplication.autobits.AboutUsActivity;
import lk.myapplication.autobits.MainActivity;
import lk.myapplication.autobits.OrderHistoryActivity;
import lk.myapplication.autobits.R;
import lk.myapplication.autobits.UpdateProfileActivity;
import lk.myapplication.autobits.UserSigninActivity;
import lk.myapplication.autobits.navdrawer.MainDrawerActivity;

public class ProfileFragment extends Fragment {

    private TextView tvFullName, tvMobile, tvEmail,tvTitle;
    private ImageView profileImageView;
    private Button btnUpdateProfile, btnOrderHistory, btnLogout, btnAboutUs;
    private FirebaseFirestore db;
    private Uri profileImageUri;

    private CardView cardView;

    private String userId; // Store user email instead of UID

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvTitle = view.findViewById(R.id.profile);
        tvFullName = view.findViewById(R.id.tvFullName);
        tvMobile = view.findViewById(R.id.tvMobile);
        tvEmail = view.findViewById(R.id.tvEmail);
        profileImageView = view.findViewById(R.id.profileImageView);
        cardView = view.findViewById(R.id.cardView);
        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile);
        btnOrderHistory = view.findViewById(R.id.btnOrderHistory);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnAboutUs = view.findViewById(R.id.button);

        SharedPreferences sharedPreferences = getContext().getSharedPreferences("UserPrefs",MODE_PRIVATE);
        userId = sharedPreferences.getString("userId",null);

        db = FirebaseFirestore.getInstance();

        // Retrieve the email from arguments or shared preferences (Assume email is passed)
        if (userId != null) {
           // userId = getArguments().getString("userId");
            loadUserData();

            btnLogout.setOnClickListener(v -> {

                // Clear SharedPreferences (User Data)
                SharedPreferences preferences = getContext().getSharedPreferences("UserPrefs", MODE_PRIVATE);
                String userId = preferences.getString("userId",null);


                SharedPreferences.Editor editor = preferences.edit();
                editor.clear();
                editor.apply();

                Intent intent = new Intent(getContext(), MainDrawerActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);



            });


        } else {
            tvTitle.setText("PLEASE SIGN IN");
            tvFullName.setVisibility(View.GONE);
            tvMobile.setVisibility(View.GONE);
            tvEmail.setVisibility(View.GONE);
            profileImageView.setVisibility(View.GONE);
            btnUpdateProfile.setVisibility(View.GONE);
            btnOrderHistory.setVisibility(View.GONE);
            cardView.setVisibility(View.GONE);


            btnLogout.setText("SignIn");
            btnLogout.setBackgroundColor(getResources().getColor(R.color.theme_color3));

            btnLogout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intentgo = new Intent(getContext(), UserSigninActivity.class);
                    startActivity(intentgo);
                }
            });
        }

        setupButtonListeners();
        return view;
    }

    private void loadUserData() {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userId = sharedPreferences.getString("userId", null);
        String email = sharedPreferences.getString("email", null);

        if (userId == null) {
            Log.e("ProfileFragment", "User ID not found in SharedPreferences");
            Toast.makeText(getContext(), "User ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("ProfileFragment", "Fetching user profile for email: " + userId);

        db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Log.e("ProfileFragment", "No matching user found in Firestore.");
                        Toast.makeText(getContext(), "No user data found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Log.d("ProfileFragment", "User data found: " + document.getData());

                        tvFullName.setText("Full Name: " + document.getString("fname"));
                        tvMobile.setText("Mobile: " + document.getString("mobile"));
                        tvEmail.setText("Email: " + document.getString("email"));

                        String profileImageUrl = document.getString("profileImageUrl");
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            Glide.with(getContext()).load(profileImageUrl).into(profileImageView);
                        } else {
                            Glide.with(getContext()).load(R.drawable.profile_image).into(profileImageView);
                            Log.e("ProfileFragment", "Profile image URL is empty or null");
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ProfileFragment", "Error loading profile", e);
                    Toast.makeText(getContext(), "Error loading profile", Toast.LENGTH_SHORT).show();
                });
    }


    private void setupButtonListeners() {
        btnUpdateProfile.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), UpdateProfileActivity.class));
        });

        btnOrderHistory.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), OrderHistoryActivity.class));
        });



        btnAboutUs.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AboutUsActivity.class));
        });

        profileImageView.setOnClickListener(v -> {
            openImagePicker();
        });
    }

    private void updateUserProfile() {
        if (userId == null) {
            return;
        }

        Map<String, Object> userUpdates = new HashMap<>();
        userUpdates.put("fullName", tvFullName.getText().toString());
        userUpdates.put("mobile", tvMobile.getText().toString());
        userUpdates.put("email", tvEmail.getText().toString());

        db.collection("users")
                .whereEqualTo("email", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        db.collection("users").document(document.getId()).update(userUpdates)
                                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Profile updated", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> Toast.makeText(getContext(), "Error updating profile", Toast.LENGTH_SHORT).show());
                    }
                });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 100);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null) {
            profileImageUri = data.getData();
            Glide.with(this).load(profileImageUri).into(profileImageView);
            // new UploadImageTask().execute(getRealPathFromURI(profileImageUri));
        }
    }


}
