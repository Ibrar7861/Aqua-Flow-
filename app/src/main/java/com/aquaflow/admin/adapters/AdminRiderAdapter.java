package com.aquaflow.admin.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.admin.models.Rider;
import com.aquaflow.admin.utils.AdminReportCalculator;
import com.aquaflow.admin.utils.AdminUiUtils;
import com.aquaflow.customer.R;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.utils.FormatUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter rendering registered delivery riders with live active assignment counts.
 */
public class AdminRiderAdapter extends RecyclerView.Adapter<AdminRiderAdapter.RiderViewHolder> {

    public interface OnRiderActionListener {
        void onRiderClick(Rider rider);
        void onChangeStatusClick(Rider rider);
    }

    private final OnRiderActionListener listener;
    private final List<Rider> riders = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();

    public AdminRiderAdapter(OnRiderActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Rider> riderList, List<Order> orderList) {
        riders.clear();
        if (riderList != null) riders.addAll(riderList);
        this.orders = orderList != null ? orderList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RiderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_rider, parent, false);
        return new RiderViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RiderViewHolder holder, int position) {
        holder.bind(riders.get(position));
    }

    @Override
    public int getItemCount() {
        return riders.size();
    }

    class RiderViewHolder extends RecyclerView.ViewHolder {
        final TextView tvInitials, tvName, tvPhone, tvStatusBadge;
        final TextView tvZone, tvVehicle, tvActiveCount, tvCompletedCount;
        final MaterialButton btnChangeStatus;

        RiderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvRiderInitials);
            tvName = itemView.findViewById(R.id.tvRiderItemName);
            tvPhone = itemView.findViewById(R.id.tvRiderItemPhone);
            tvStatusBadge = itemView.findViewById(R.id.tvRiderStatusBadge);
            tvZone = itemView.findViewById(R.id.tvRiderZone);
            tvVehicle = itemView.findViewById(R.id.tvRiderVehicle);
            tvActiveCount = itemView.findViewById(R.id.tvRiderActiveCount);
            tvCompletedCount = itemView.findViewById(R.id.tvRiderCompletedCount);
            btnChangeStatus = itemView.findViewById(R.id.btnChangeRiderStatus);
        }

        void bind(Rider rider) {
            tvInitials.setText(FormatUtils.getInitials(rider.getFullName()));
            tvName.setText(rider.getFullName());
            tvPhone.setText(rider.getPhone());
            AdminUiUtils.styleRiderStatusBadge(tvStatusBadge, rider.getAvailabilityStatus());
            tvZone.setText(rider.getZone() != null && !rider.getZone().isEmpty() ? rider.getZone() : "All Zones");
            tvVehicle.setText(rider.getVehicleSummary());

            int active = AdminReportCalculator.countActiveOrdersForRider(orders, rider.getRiderId());
            tvActiveCount.setText(active + (active == 1 ? " active order" : " active orders"));
            tvCompletedCount.setText(rider.getCompletedDeliveries() + " completed");

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onRiderClick(rider);
            });
            btnChangeStatus.setOnClickListener(v -> {
                if (listener != null) listener.onChangeStatusClick(rider);
            });
        }
    }
}
