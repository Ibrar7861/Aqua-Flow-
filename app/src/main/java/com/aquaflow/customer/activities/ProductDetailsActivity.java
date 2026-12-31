package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

public class ProductDetailsActivity extends AppCompatActivity {

    private RepositoryProvider provider;
    private Product product;
    private int quantity = 1;
    private TextView tvQty, tvTotal;
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);
        rootView = findViewById(R.id.productDetailsRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvQty = findViewById(R.id.tvDetailQty);
        tvTotal = findViewById(R.id.tvDetailTotal);

        String productId = getIntent().getStringExtra(Constants.EXTRA_PRODUCT_ID);
        if (productId == null) {
            UiUtils.showToast(this, "Product not found.");
            finish();
            return;
        }

        provider.getProductRepository().getProductById(productId, new DataCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                product = result;
                bindProduct(result);
            }

            @Override
            public void onError(String message) {
                UiUtils.showToast(ProductDetailsActivity.this, message);
                finish();
            }
        });

        findViewById(R.id.btnDetailMinus).setOnClickListener(v -> {
            if (quantity > Constants.MIN_ITEM_QTY) {
                quantity--;
                updateTotals();
            }
        });

        findViewById(R.id.btnDetailPlus).setOnClickListener(v -> {
            if (quantity < Constants.MAX_ITEM_QTY) {
                quantity++;
                updateTotals();
            }
        });

        findViewById(R.id.btnDetailAddToCart).setOnClickListener(v -> {
            if (product == null) return;
            String customerId = provider.getAuthRepository().getCurrentCustomerId();
            if (customerId == null) return;
            provider.getCartRepository().addToCart(customerId, product, quantity);
            UiUtils.showSnackbarWithAction(rootView,
                    quantity + "× " + product.getName() + " added to cart",
                    "View Cart",
                    view -> startActivity(new Intent(this, CartActivity.class)));
        });
    }

    private void bindProduct(Product p) {
        ImageView iv = findViewById(R.id.ivDetailProductImage);
        UiUtils.bindProductImage(iv, p.getImageResName());

        ((TextView) findViewById(R.id.tvDetailCategory)).setText(p.getCategory());
        ((TextView) findViewById(R.id.tvDetailName)).setText(p.getName());
        ((TextView) findViewById(R.id.tvDetailVolume)).setText(p.getVolumeLabel());
        ((TextView) findViewById(R.id.tvDetailUnitPrice)).setText(FormatUtils.formatPkr(p.getPricePkr()));
        ((TextView) findViewById(R.id.tvDetailDescription)).setText(p.getDescription());
        ((TextView) findViewById(R.id.tvDetailPh)).setText(p.getPhLevel());
        ((TextView) findViewById(R.id.tvDetailTds)).setText(p.getTdsLevel());
        ((TextView) findViewById(R.id.tvDetailSeal)).setText(p.getSealType());

        TextView tvAvail = findViewById(R.id.tvDetailAvailability);
        if (p.isAvailable() && p.getStockQty() > 0) {
            tvAvail.setText("In Stock (" + p.getStockQty() + ")");
            tvAvail.setTextColor(getColor(R.color.status_delivered_fg));
        } else {
            tvAvail.setText("Out of Stock");
            tvAvail.setTextColor(getColor(R.color.status_cancelled_fg));
            findViewById(R.id.btnDetailAddToCart).setEnabled(false);
        }

        updateTotals();
    }

    private void updateTotals() {
        if (product == null) return;
        tvQty.setText(String.valueOf(quantity));
        tvTotal.setText(FormatUtils.formatPkr(product.getPricePkr() * quantity));
    }
}
