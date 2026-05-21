package lk.myapplication.autobits.drawer.fragment.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import lk.myapplication.autobits.R;
import lk.myapplication.autobits.models.Order;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orderList;
    private FirebaseFirestore db;

    public OrderAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manage_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.orderDateTextView.setText(order.getOrderDate());
        holder.totalPriceTextView.setText("Total: Rs " + order.getTotalPrice());
        holder.userNameTextView.setText(order.getUserName());
        holder.userAddressTextView.setText(order.getUserAddress());
        holder.userMobileTextView.setText(order.getUserMobile());

        // Set button colors based on status
        setStatusButtonColors(holder, order.getOrderStatus());

        OrderItemAdapter orderItemAdapter = new OrderItemAdapter(context, order.getOrderItems());
        holder.orderItemsRecyclerView.setLayoutManager(new LinearLayoutManager(context));
        holder.orderItemsRecyclerView.setAdapter(orderItemAdapter);

        // Update the status of the order when a button is clicked
        holder.btnPending.setOnClickListener(v -> updateOrderStatus(order, "Pending", holder));
        holder.btnShipping.setOnClickListener(v -> updateOrderStatus(order, "Shipping", holder));
        holder.btnDelivered.setOnClickListener(v -> updateOrderStatus(order, "Delivered", holder));
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // Update Firestore and change button colors
    private void updateOrderStatus(Order order, String status, OrderViewHolder holder) {
        db.collection("orders").document(order.getOrderId())
                .update("orderStatus", status)
                .addOnSuccessListener(aVoid -> {
                    order.setOrderStatus(status);
                    setStatusButtonColors(holder, status);
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Failed to update", Toast.LENGTH_SHORT).show());
    }

    // Change button colors based on order status
    private void setStatusButtonColors(OrderViewHolder holder, String status) {
        int activeColor = ContextCompat.getColor(context, R.color.theme_color3);
        int defaultColor = ContextCompat.getColor(context, R.color.gray);

        holder.btnPending.setBackgroundTintList(ColorStateList.valueOf(status.equals("Pending") ? activeColor : defaultColor));
        holder.btnShipping.setBackgroundTintList(ColorStateList.valueOf(status.equals("Shipping") ? activeColor : defaultColor));
        holder.btnDelivered.setBackgroundTintList(ColorStateList.valueOf(status.equals("Delivered") ? activeColor : defaultColor));
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {

        TextView orderDateTextView, totalPriceTextView, userNameTextView, userAddressTextView, userMobileTextView;
        Button btnPending, btnShipping, btnDelivered;

        RecyclerView orderItemsRecyclerView;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views
            orderDateTextView = itemView.findViewById(R.id.mg_orderDateTextView);
            totalPriceTextView = itemView.findViewById(R.id.mg_totalPriceTextView);
            userNameTextView = itemView.findViewById(R.id.mg_userNameTextView);
            userAddressTextView = itemView.findViewById(R.id.mg_userAddressTextView);
            userMobileTextView = itemView.findViewById(R.id.mg_userMobileTextView);

            orderItemsRecyclerView = itemView.findViewById(R.id.orderItemsRecyclerView);

            // Initialize buttons
            btnPending = itemView.findViewById(R.id.mg_btnPending);
            btnShipping = itemView.findViewById(R.id.mg_btnShipping);
            btnDelivered = itemView.findViewById(R.id.mg_btnDelivered);
        }
    }
}
