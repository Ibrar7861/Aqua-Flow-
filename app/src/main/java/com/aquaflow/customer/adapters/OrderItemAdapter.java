package com.aquaflow.customer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Compact line-item adapter reused in Checkout, Order Confirmation, and Order Details.
 */
public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.ViewHolder> {

    private final List<OrderItem> items = new ArrayList<>();

    public void setItems(List<OrderItem> orderItems) {
        items.clear();
        if (orderItems != null) {
            items.addAll(orderItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_line, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivThumb;
        final TextView tvName;
        final TextView tvMeta;
        final TextView tvLineTotal;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivOrderItemThumb);
            tvName = itemView.findViewById(R.id.tvOrderItemName);
            tvMeta = itemView.findViewById(R.id.tvOrderItemMeta);
            tvLineTotal = itemView.findViewById(R.id.tvOrderItemTotal);
        }

        void bind(OrderItem item) {
            UiUtils.bindProductImage(ivThumb, item.getImageResName());
            tvName.setText(item.getProductName());
            tvMeta.setText(item.getQuantity() + " × " + FormatUtils.formatPkr(item.getUnitPricePkr()));
            tvLineTotal.setText(FormatUtils.formatPkr(item.getLineTotalPkr()));
        }
    }
}
