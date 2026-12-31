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
import com.aquaflow.customer.interfaces.OnCartActionListener;
import com.aquaflow.customer.models.CartItem;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final OnCartActionListener listener;
    private final List<CartItem> items = new ArrayList<>();

    public CartAdapter(OnCartActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItem> cartItems) {
        items.clear();
        if (cartItems != null) {
            items.addAll(cartItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProduct;
        final TextView tvName;
        final TextView tvVolume;
        final TextView tvUnitPrice;
        final TextView tvLineTotal;
        final TextView tvQty;
        final ImageButton btnMinus;
        final ImageButton btnPlus;
        final ImageButton btnRemove;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivCartProductImage);
            tvName = itemView.findViewById(R.id.tvCartProductName);
            tvVolume = itemView.findViewById(R.id.tvCartProductVolume);
            tvUnitPrice = itemView.findViewById(R.id.tvCartUnitPrice);
            tvLineTotal = itemView.findViewById(R.id.tvCartLineTotal);
            tvQty = itemView.findViewById(R.id.tvQtyValue);
            btnMinus = itemView.findViewById(R.id.btnQtyMinus);
            btnPlus = itemView.findViewById(R.id.btnQtyPlus);
            btnRemove = itemView.findViewById(R.id.btnRemoveItem);
        }

        void bind(CartItem item) {
            UiUtils.bindProductImage(ivProduct, item.getImageResName());
            tvName.setText(item.getProductName());
            tvVolume.setText(item.getVolumeLabel());
            tvUnitPrice.setText(FormatUtils.formatPkr(item.getUnitPricePkr()) + " each");
            tvLineTotal.setText(FormatUtils.formatPkr(item.getLineTotal()));
            tvQty.setText(String.valueOf(item.getQuantity()));

            btnMinus.setOnClickListener(v -> {
                if (listener != null) {
                    if (item.getQuantity() <= 1) {
                        listener.onRemoveItem(item);
                    } else {
                        listener.onQuantityChanged(item, item.getQuantity() - 1);
                    }
                }
            });

            btnPlus.setOnClickListener(v -> {
                if (listener != null && item.getQuantity() < Constants.MAX_ITEM_QTY) {
                    listener.onQuantityChanged(item, item.getQuantity() + 1);
                }
            });

            btnRemove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveItem(item);
                }
            });
        }
    }
}
