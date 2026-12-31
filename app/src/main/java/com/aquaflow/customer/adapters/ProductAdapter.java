package com.aquaflow.customer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.OnProductActionListener;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reusable RecyclerView adapter for both the Home horizontal Popular Products rail
 * and the full Water Products catalog list (with per-card quantity selector).
 */
public class ProductAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int MODE_HORIZONTAL = 0;
    public static final int MODE_CATALOG = 1;

    private final int mode;
    private final OnProductActionListener listener;
    private final List<Product> items = new ArrayList<>();
    private final Map<String, Integer> selectedQuantities = new HashMap<>();

    public ProductAdapter(int mode, OnProductActionListener listener) {
        this.mode = mode;
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        items.clear();
        if (products != null) {
            items.addAll(products);
        }
        notifyDataSetChanged();
    }

    private int getSelectedQty(String productId) {
        Integer qty = selectedQuantities.get(productId);
        return qty != null ? qty : 1;
    }

    @Override
    public int getItemViewType(int position) {
        return mode;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == MODE_HORIZONTAL) {
            View v = inflater.inflate(R.layout.item_product_horizontal, parent, false);
            return new HorizontalViewHolder(v);
        }
        View v = inflater.inflate(R.layout.item_product_catalog, parent, false);
        return new CatalogViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Product product = items.get(position);
        if (holder instanceof HorizontalViewHolder) {
            ((HorizontalViewHolder) holder).bind(product);
        } else if (holder instanceof CatalogViewHolder) {
            ((CatalogViewHolder) holder).bind(product);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class HorizontalViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProduct;
        final TextView tvName;
        final TextView tvVolume;
        final TextView tvPrice;
        final MaterialButton btnAdd;

        HorizontalViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProductImage);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvVolume = itemView.findViewById(R.id.tvProductVolume);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            btnAdd = itemView.findViewById(R.id.btnQuickAdd);
        }

        void bind(Product product) {
            UiUtils.bindProductImage(ivProduct, product.getImageResName());
            tvName.setText(product.getName());
            tvVolume.setText(product.getVolumeLabel());
            tvPrice.setText(FormatUtils.formatPkr(product.getPricePkr()));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onProductClick(product);
            });
            btnAdd.setOnClickListener(v -> {
                if (listener != null) listener.onAddToCart(product, 1);
            });
        }
    }

    class CatalogViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProduct;
        final TextView tvBadge;
        final TextView tvName;
        final TextView tvVolume;
        final TextView tvDesc;
        final TextView tvPrice;
        final TextView tvQty;
        final ImageButton btnMinus;
        final ImageButton btnPlus;
        final MaterialButton btnAdd;

        CatalogViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProductImage);
            tvBadge = itemView.findViewById(R.id.tvPopularBadge);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvVolume = itemView.findViewById(R.id.tvProductVolume);
            tvDesc = itemView.findViewById(R.id.tvProductDesc);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQty = itemView.findViewById(R.id.tvQtyValue);
            btnMinus = itemView.findViewById(R.id.btnQtyMinus);
            btnPlus = itemView.findViewById(R.id.btnQtyPlus);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }

        void bind(Product product) {
            UiUtils.bindProductImage(ivProduct, product.getImageResName());
            tvBadge.setVisibility(product.isPopular() ? View.VISIBLE : View.GONE);
            tvName.setText(product.getName());
            tvVolume.setText(product.getVolumeLabel());
            tvDesc.setText(product.getShortDescription());
            tvPrice.setText(FormatUtils.formatPkr(product.getPricePkr()));

            int qty = getSelectedQty(product.getProductId());
            tvQty.setText(String.valueOf(qty));

            btnMinus.setOnClickListener(v -> {
                int current = getSelectedQty(product.getProductId());
                if (current > Constants.MIN_ITEM_QTY) {
                    int next = current - 1;
                    selectedQuantities.put(product.getProductId(), next);
                    tvQty.setText(String.valueOf(next));
                }
            });

            btnPlus.setOnClickListener(v -> {
                int current = getSelectedQty(product.getProductId());
                if (current < Constants.MAX_ITEM_QTY) {
                    int next = current + 1;
                    selectedQuantities.put(product.getProductId(), next);
                    tvQty.setText(String.valueOf(next));
                }
            });

            btnAdd.setOnClickListener(v -> {
                int selected = getSelectedQty(product.getProductId());
                if (listener != null) {
                    listener.onAddToCart(product, selected);
                }
                selectedQuantities.put(product.getProductId(), 1);
                tvQty.setText("1");
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onProductClick(product);
            });
        }
    }
}
