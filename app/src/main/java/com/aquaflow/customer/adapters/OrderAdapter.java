package com.aquaflow.customer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.OnOrderClickListener;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final OnOrderClickListener listener;
    private final List<Order> orders = new ArrayList<>();

    public OrderAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    public void setOrders(List<Order> list) {
        orders.clear();
        if (list != null) {
            orders.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(orders.get(position));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        final TextView tvOrderId;
        final TextView tvOrderDate;
        final TextView tvOrderStatus;
        final TextView tvItemsSummary;
        final TextView tvTotalAmount;
        final TextView tvItemCount;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvItemsSummary = itemView.findViewById(R.id.tvOrderItemsSummary);
            tvTotalAmount = itemView.findViewById(R.id.tvOrderTotal);
            tvItemCount = itemView.findViewById(R.id.tvOrderItemCount);
        }

        void bind(Order order) {
            tvOrderId.setText(order.getOrderId());
            tvOrderDate.setText(FormatUtils.formatDateTime(order.getCreatedAt()));
            UiUtils.styleStatusBadge(tvOrderStatus, order.getOrderStatus());
            tvItemsSummary.setText(order.getItemsSummary());
            tvTotalAmount.setText(FormatUtils.formatPkr(order.getTotalAmountPkr()));
            int count = order.getTotalItemCount();
            tvItemCount.setText(count + (count == 1 ? " item" : " items"));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onOrderClick(order);
            });
        }
    }
}
