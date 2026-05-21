package lk.myapplication.autobits.drawer.fragment.adapter;
import android.content.Context;
import android.graphics.Color;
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
import com.google.firebase.firestore.FirebaseFirestore;


import java.util.List;

import lk.myapplication.autobits.R;
import lk.myapplication.autobits.drawer.model.User;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    private List<User> userList;
    private Context context;
    private FirebaseFirestore db;

    public UserAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.name.setText(user.getName());
        holder.email.setText(user.getEmail());
        holder.mobile.setText(user.getMobile());

        // Load profile image (default if null)
        if (user.getProfileImageUrl() == null || user.getProfileImageUrl().isEmpty()) {
            holder.profileImage.setImageResource(R.drawable.ic_profile);
        } else {
            Glide.with(context).load(user.getProfileImageUrl()).into(holder.profileImage);
        }

        // Set status and button text
        if ("active".equals(user.getStatus())) {
            holder.statusButton.setText("Deactivate");
            holder.statusButton.setBackgroundColor(Color.RED);
        } else {
            holder.statusButton.setText("Activate");
            holder.statusButton.setBackgroundColor(Color.GREEN);
        }

        // Handle status switch
        holder.statusButton.setOnClickListener(v -> {
            String newStatus = "active".equals(user.getStatus()) ? "inactive" : "active";
            db.collection("users").document(user.getId())
                    .update("status", newStatus)
                    .addOnSuccessListener(aVoid -> {
                        user.setStatus(newStatus);
                        notifyItemChanged(position);
                    })
                    .addOnFailureListener(e -> Toast.makeText(context, "Failed to update", Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView name, email, mobile;
        ImageView profileImage;
        Button statusButton;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.userName);
            email = itemView.findViewById(R.id.userEmail);
            mobile = itemView.findViewById(R.id.userMobile);
            profileImage = itemView.findViewById(R.id.userProfileImage);
            statusButton = itemView.findViewById(R.id.userStatusButton);
        }
    }
}
