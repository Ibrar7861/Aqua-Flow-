package com.aquaflow.admin.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.admin.utils.AdminUiUtils;
import com.aquaflow.customer.R;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable Admin order card adapter supporting quick Confirm and Assign Rider actions.
 */
public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.AdminOrderViewHolder> {

    public interface OnAdminOrderActionListener {
        void onOrderClick(Order order);
        void onQuickConfirm(Order order);
        void onQuickAssignRider(Order order);
    }

    private final OnAdminOrderActionListener listener;
    private final boolean showQuickActions;
    private final List<Order> orders = new ArrayList<>();

    public AdminOrderAdapter(OnAdminOrderActionListener listener, boolean showQuickActions) {
        this.listener = listener;
        this.showQuickActions = showQuickActions;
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
    public AdminOrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_order, parent, false);
        return new AdminOrderViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminOrderViewHolder holder, int position) {
        holder.bind(orders.get(position));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class AdminOrderViewHolder extends RecyclerView.ViewHolder {
        final TextView tvOrderId, tvOrderStatus, tvCustomerName, tvOrderDate, tvOrderAddress;
        final TextView tvOrderItems, tvOrderSlot, tvRiderTag, tvOrderCount, tvOrderTotal;
        final MaterialButton btnQuickConfirm, btnQuickAssign;

        AdminOrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvAdminOrderId);
            tvOrderStatus = itemView.findViewById(R.id.tvAdminOrderStatus);
            tvCustomerName = itemView.findViewById(R.id.tvAdminCustomerName);
            tvOrderDate = itemView.findViewById(R.id.tvAdminOrderDate);
            tvOrderAddress = itemView.findViewById(R.id.tvAdminOrderAddress);
            tvOrderItems = itemView.findViewById(R.id.tvAdminOrderItems);
            tvOrderSlot = itemView.findViewById(R.id.tvAdminOrderSlot);
            tvRiderTag = itemView.findViewById(R.id.tvAdminRiderTag);
            tvOrderCount = itemView.findViewById(R.id.tvAdminOrderCount);
            tvOrderTotal = itemView.findViewById(R.id.tvAdminOrderTotal);
            btnQuickConfirm = itemView.findViewById(R.id.btnQuickConfirm);
            btnQuickAssign = itemView.findViewById(R.id.btnQuickAssign);
        }

        void bind(Order order) {
            tvOrderId.setText(order.getOrderId());
            UiUtils.styleStatusBadge(tvOrderStatus, order.getOrderStatus());

            String phonePart = order.getCustomerPhone() != null && !order.getCustomerPhone().isEmpty()
                    ? " • " + order.getCustomerPhone() : "";
            tvCustomerName.setText((order.getCustomerName() != null ? order.getCustomerName() : "Customer") + phonePart);
            tvOrderDate.setText(FormatUtils.formatDateTime(order.getCreatedAt()));
            tvOrderAddress.setText(order.getDeliveryAddress());
            tvOrderItems.setText(order.getItemsSummary());
            tvOrderSlot.setText(order.getDeliverySlot() != null ? order.getDeliverySlot() : "ASAP");

            if (order.getAssignedRiderName() != null && !order.getAssignedRiderName().isEmpty()) {
                tvRiderTag.setVisibility(View.VISIBLE);
                AdminUiUtils.applyPill(tvRiderTag,
                        "Rider: " + order.getAssignedRiderName(),
                        ContextCompat.getColor(itemView.getContext(), R.color.status_assigned_bg),
                        ContextCompat.getColor(itemView.getContext(), R.color.status_assigned_fg));
            } else if (OrderStatus.CONFIRMED.equals(order.getOrderStatus())) {
                tvRiderTag.setVisibility(View.VISIBLE);
                AdminUiUtils.applyPill(tvRiderTag,
                        "Needs Rider",
                        ContextCompat.getColor(itemView.getContext(), R.color.status_pending_bg),
                        ContextCompat.getColor(itemView.getContext(), R.color.status_pending_fg));
            } else {
                tvRiderTag.setVisibility(View.GONE);
            }

            int count = order.getTotalItemCount();
            tvOrderCount.setText(count + (count == 1 ? " item" : " items") + " • " + order.getPaymentStatus());
            tvOrderTotal.setText(FormatUtils.formatPkr(order.getTotalAmountPkr()));

            if (showQuickActions && OrderStatus.PENDING.equals(order.getOrderStatus())) {
                btnQuickConfirm.setVisibility(View.VISIBLE);
                btnQuickAssign.setVisibility(View.GONE);
            } else if (showQuickActions && OrderStatus.CONFIRMED.equals(order.getOrderStatus())) {
                btnQuickConfirm.setVisibility(View.GONE);
                btnQuickAssign.setVisibility(View.VISIBLE);
            } else {
                btnQuickConfirm.setVisibility(View.GONE);
                btnQuickAssign.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onOrderClick(order);
            });
            btnQuickConfirm.setOnClickListener(v -> {
                if (listener != null) listener.onQuickConfirm(order);
            });
            btnQuickAssign.setOnClickListener(v -> {
                if (listener != null) listener.onQuickAssignRider(order);
            });
        }
    }
}
