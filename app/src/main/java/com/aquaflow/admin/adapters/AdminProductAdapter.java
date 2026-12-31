package com.aquaflow.admin.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.admin.utils.AdminUiUtils;
import com.aquaflow.customer.R;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.ArrayList;
import java.util.List;

/**
 * Admin catalog adapter allowing inline availability toggling, editing, and deletion.
 */
public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder> {

    public interface OnAdminProductActionListener {
        void onEditProduct(Product product);
        void onDeleteProduct(Product product);
        void onToggleAvailability(Product product, boolean available);
    }

    private final OnAdminProductActionListener listener;
    private final List<Product> products = new ArrayList<>();

    public AdminProductAdapter(OnAdminProductActionListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> list) {
        products.clear();
        if (list != null) products.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(products.get(position));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProduct;
        final TextView tvPopularBadge, tvName, tvAvailBadge, tvMeta, tvPrice, tvStock;
        final MaterialSwitch switchAvail;
        final MaterialButton btnEdit;
        final ImageButton btnDelete;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivAdminProductImage);
            tvPopularBadge = itemView.findViewById(R.id.tvAdminPopularBadge);
            tvName = itemView.findViewById(R.id.tvAdminProductName);
            tvAvailBadge = itemView.findViewById(R.id.tvAdminProductAvailBadge);
            tvMeta = itemView.findViewById(R.id.tvAdminProductMeta);
            tvPrice = itemView.findViewById(R.id.tvAdminProductPrice);
            tvStock = itemView.findViewById(R.id.tvAdminProductStock);
            switchAvail = itemView.findViewById(R.id.switchProductAvailable);
            btnEdit = itemView.findViewById(R.id.btnEditProduct);
            btnDelete = itemView.findViewById(R.id.btnDeleteProduct);
        }

        void bind(Product p) {
            UiUtils.bindProductImage(ivProduct, p.getImageResName());
            tvPopularBadge.setVisibility(p.isPopular() ? View.VISIBLE : View.GONE);
            tvName.setText(p.getName());
            AdminUiUtils.styleAvailabilityBadge(tvAvailBadge, p.isAvailable());
            tvMeta.setText(p.getCategory() + " • " + p.getVolumeLabel());
            tvPrice.setText(FormatUtils.formatPkr(p.getPricePkr()));
            tvStock.setText("Stock: " + p.getStockQty());

            switchAvail.setOnCheckedChangeListener(null);
            switchAvail.setChecked(p.isAvailable());
            switchAvail.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) listener.onToggleAvailability(p, isChecked);
            });

            btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEditProduct(p);
            });
            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteProduct(p);
            });
        }
    }
}
