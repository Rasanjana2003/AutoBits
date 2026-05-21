package lk.myapplication.autobits.drawer.fragment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import lk.myapplication.autobits.R;
import lk.myapplication.autobits.models.OrderItem;

public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.OrderItemViewHolder> {

    private Context context;
    private List<OrderItem> orderItemList;

    public OrderItemAdapter(Context context, List<OrderItem> orderItemList) {
        this.context = context;
        this.orderItemList = orderItemList;
    }

    @NonNull
    @Override
    public OrderItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_item, parent, false);
        return new OrderItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderItemViewHolder holder, int position) {
        OrderItem orderItem = orderItemList.get(position);
        holder.itemNameTextView.setText(orderItem.getName());
        holder.itemQuantityTextView.setText("Quantity: " + String.valueOf(orderItem.getQty()));
    }

    @Override
    public int getItemCount() {
        return orderItemList.size();
    }

    public static class OrderItemViewHolder extends RecyclerView.ViewHolder {

        TextView itemNameTextView, itemQuantityTextView;

        public OrderItemViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views
            itemNameTextView = itemView.findViewById(R.id.productNameTextView);
            itemQuantityTextView = itemView.findViewById(R.id.productQuantityTextView1);
        }
    }
}
