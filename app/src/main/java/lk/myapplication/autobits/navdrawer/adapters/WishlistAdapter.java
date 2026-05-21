package lk.myapplication.autobits.navdrawer.adapters;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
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

import lk.myapplication.autobits.R;
import lk.myapplication.autobits.navdrawer.models.WishlistItem;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.ViewHolder> {
    private Context context;
    private List<WishlistItem> wishlistItems;
    private FirebaseFirestore db;
    private String userId;

    public WishlistAdapter(Context context, List<WishlistItem> wishlistItems) {
        this.context = context;
        this.wishlistItems = wishlistItems;
        this.db = FirebaseFirestore.getInstance();
        SharedPreferences sharedPreferences = context.getSharedPreferences("UserPrefs",MODE_PRIVATE);
        this.userId = sharedPreferences.getString("userId",null);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_wishlist, parent, false);
        return new ViewHolder(view);


    }



    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WishlistItem item = wishlistItems.get(position);
        holder.tvProductName.setText(item.getProductName());
        holder.tvProductPrice.setText("Rs." + item.getProductPrice());

        // Load Image using Glide
        Glide.with(context).load(item.getProductImageUrl()).into(holder.ivProductImage);

        // Move to Cart Button Click

        // Remove from Wishlist Button Click
        holder.btnRemoveWishlist.setOnClickListener(v -> removeFromWishlist(item, position));
    }

    @Override
    public int getItemCount() {
        return wishlistItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName, tvProductPrice;
        Button btnMoveToCart, btnRemoveWishlist;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            btnRemoveWishlist = itemView.findViewById(R.id.btnRemoveWishlist);
        }
    }



    private void removeFromWishlist(WishlistItem item, int position) {
        DocumentReference wishlistRef = db.collection("wishlist").document(userId);

        wishlistRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                List<Map<String, Object>> items = (List<Map<String, Object>>) documentSnapshot.get("items");

                if (items != null) {
                    for (Map<String, Object> obj : items) {
                        if (obj.get("productId").equals(item.getProductId())) {

                            // Remove from Wishlist
                            wishlistRef.update("items", FieldValue.arrayRemove(obj))
                                    .addOnSuccessListener(aVoid -> {
                                        wishlistItems.remove(position);
                                        notifyItemRemoved(position);
                                        Toast.makeText(context, "Removed from Wishlist", Toast.LENGTH_SHORT).show();
                                    });

                            break;
                        }
                    }
                }
            }
        });
    }
}
