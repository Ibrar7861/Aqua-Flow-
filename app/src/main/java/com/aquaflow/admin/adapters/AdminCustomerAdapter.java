package com.aquaflow.admin.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.admin.utils.AdminReportCalculator;
import com.aquaflow.admin.utils.AdminUiUtils;
import com.aquaflow.customer.R;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.utils.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter displaying registered AquaFlow customers alongside their order counts and spend.
 */
public class AdminCustomerAdapter extends RecyclerView.Adapter<AdminCustomerAdapter.CustomerViewHolder> {

    public interface OnCustomerClickListener {
        void onCustomerClick(Customer customer, int orderCount, double totalSpend);
    }

    private final OnCustomerClickListener listener;
    private final List<Customer> customers = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();

    public AdminCustomerAdapter(OnCustomerClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<Customer> customerList, List<Order> orderList) {
        customers.clear();
        if (customerList != null) customers.addAll(customerList);
        this.orders = orderList != null ? orderList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_customer, parent, false);
        return new CustomerViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        holder.bind(customers.get(position));
    }

    @Override
    public int getItemCount() {
        return customers.size();
    }

    class CustomerViewHolder extends RecyclerView.ViewHolder {
        final TextView tvInitials, tvName, tvEmail, tvStatusBadge;
        final TextView tvPhone, tvAddress, tvOrdersCount, tvTotalSpend, tvJoined;

        CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvCustInitials);
            tvName = itemView.findViewById(R.id.tvCustName);
            tvEmail = itemView.findViewById(R.id.tvCustEmail);
            tvStatusBadge = itemView.findViewById(R.id.tvCustStatusBadge);
            tvPhone = itemView.findViewById(R.id.tvCustPhone);
            tvAddress = itemView.findViewById(R.id.tvCustAddress);
            tvOrdersCount = itemView.findViewById(R.id.tvCustOrdersCount);
            tvTotalSpend = itemView.findViewById(R.id.tvCustTotalSpend);
            tvJoined = itemView.findViewById(R.id.tvCustJoined);
        }

        void bind(Customer c) {
            tvInitials.setText(FormatUtils.getInitials(c.getFullName()));
            tvName.setText(c.getFullName());
            tvEmail.setText(c.getEmail());

            int bg = ContextCompat.getColor(itemView.getContext(),
                    c.isActive() ? R.color.status_delivered_bg : R.color.status_cancelled_bg);
            int fg = ContextCompat.getColor(itemView.getContext(),
                    c.isActive() ? R.color.status_delivered_fg : R.color.status_cancelled_fg);
            AdminUiUtils.applyPill(tvStatusBadge, c.isActive() ? "Active" : "Inactive", bg, fg);

            tvPhone.setText("Phone: " + (c.getPhone() != null ? c.getPhone() : "—"));
            tvAddress.setText(c.getAddress() != null && !c.getAddress().isEmpty()
                    ? c.getAddress() : "No saved address");

            int orderCount = AdminReportCalculator.countOrdersForCustomer(orders, c.getCustomerId());
            double totalSpend = AdminReportCalculator.calculateCustomerSpend(orders, c.getCustomerId());

            tvOrdersCount.setText(orderCount + (orderCount == 1 ? " order" : " orders"));
            tvTotalSpend.setText(FormatUtils.formatPkr(totalSpend) + " spent");
            tvJoined.setText("Joined " + FormatUtils.formatShortDate(c.getCreatedAt()));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onCustomerClick(c, orderCount, totalSpend);
            });
        }
    }
}
