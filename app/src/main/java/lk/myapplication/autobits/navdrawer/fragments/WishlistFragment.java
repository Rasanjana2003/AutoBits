package lk.myapplication.autobits.navdrawer.fragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import java.io.Serializable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lk.myapplication.autobits.R;
import lk.myapplication.autobits.navdrawer.adapters.WishlistAdapter;
import lk.myapplication.autobits.navdrawer.models.WishlistItem;

public class WishlistFragment extends Fragment {
    private RecyclerView recyclerView;
    private WishlistAdapter wishlistAdapter;
    private List<WishlistItem> wishlistItems;
    private FirebaseFirestore db;
    private String userId;

    public WishlistFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        recyclerView = view.findViewById(R.id.recyclerWishlist);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        wishlistItems = new ArrayList<>();
        wishlistAdapter = new WishlistAdapter(getContext(), wishlistItems);
        recyclerView.setAdapter(wishlistAdapter);

        db = FirebaseFirestore.getInstance();
        SharedPreferences sharedPreferences = getContext().getSharedPreferences("UserPrefs",MODE_PRIVATE);
        userId = sharedPreferences.getString("userId",null);


        if (userId!=null) {
            loadWishlistData();
        }else {
            Toast.makeText(getContext(), "User Not Login", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void loadWishlistData() {
        db.collection("wishlist").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<Map<String, Object>> items = (List<Map<String, Object>>) documentSnapshot.get("items");

                        wishlistItems.clear();

                        if (items != null) {
                            for (Map<String, Object> item : items) {
                                wishlistItems.add(new WishlistItem(
                                        (String) item.get("productId"),
                                        (String) item.get("productName"),
                                        (String) item.get("productImageUrl"),
                                        ((Number) item.get("productPrice")).doubleValue()
                                ));
                            }
                        }

                        wishlistAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to load wishlist", Toast.LENGTH_SHORT).show());
    }
}