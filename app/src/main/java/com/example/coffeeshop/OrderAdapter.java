package com.example.coffeeshop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;

    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.tvOrderName.setText(order.name);
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String dateString = sdf.format(new Date(order.timestamp));
        holder.tvOrderQuantity.setText("Qty: " + order.quantity + " (" + dateString + ")");

        holder.tvOrderPrice.setText("Total: $" + order.totalPrice);

        StringBuilder toppings = new StringBuilder("Toppings: ");
        boolean first = true;
        if (order.toppings != null) {
            for (Map.Entry<String, Boolean> entry : order.toppings.entrySet()) {
                if (entry.getValue()) {
                    if (!first) toppings.append(", ");
                    toppings.append(entry.getKey());
                    first = false;
                }
            }
        }
        if (first) toppings.append("None");
        holder.tvOrderToppings.setText(toppings.toString());
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderName, tvOrderQuantity, tvOrderToppings, tvOrderPrice;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderName = itemView.findViewById(R.id.tvOrderName);
            tvOrderQuantity = itemView.findViewById(R.id.tvOrderQuantity);
            tvOrderToppings = itemView.findViewById(R.id.tvOrderToppings);
            tvOrderPrice = itemView.findViewById(R.id.tvOrderPrice);
        }
    }
}
