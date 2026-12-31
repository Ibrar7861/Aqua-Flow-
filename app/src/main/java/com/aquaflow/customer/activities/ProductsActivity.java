package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.adapters.ProductAdapter;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.interfaces.OnProductActionListener;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.NavigationHelper;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Water Products catalog screen with live search, category filtering, sorting,
 * inline quantity selectors, and Add to Cart actions.
 */
public class ProductsActivity extends AppCompatActivity implements OnProductActionListener {

    private static final int SORT_DEFAULT = 0;
    private static final int SORT_PRICE_LOW = 1;
    private static final int SORT_PRICE_HIGH = 2;

    private RepositoryProvider provider;
    private BottomNavigationView bottomNav;
    private RecyclerView rvProducts;
    private ProductAdapter adapter;
    private View emptyView, rootView;
    private EditText etSearch;
    private ImageButton btnClearSearch;
    private TextView tvResultsCount;
    private ChipGroup chipGroupFilter;

    private final List<Product> allProducts = new ArrayList<>();
    private String selectedCategory = Constants.CAT_ALL;
    private String searchQuery = "";
    private int sortMode = SORT_DEFAULT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);
        rootView = findViewById(R.id.productsRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        bottomNav = findViewById(R.id.bottomNav);
        rvProducts = findViewById(R.id.rvProducts);
        emptyView = findViewById(R.id.emptyProductsView);
        etSearch = findViewById(R.id.etProductSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        tvResultsCount = findViewById(R.id.tvResultsCount);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);

        readIncomingFilters(getIntent());

        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(ProductAdapter.MODE_CATALOG, this);
        rvProducts.setAdapter(adapter);

        setupCategoryChips();
        setupSearchAndSort();
        loadProducts();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        readIncomingFilters(intent);
        if (etSearch != null) {
            etSearch.setText(searchQuery);
        }
        setupCategoryChips();
        applyFilters();
    }

    @Override
    protected void onResume() {
        super.onResume();
        NavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_products);
    }

    private void readIncomingFilters(Intent intent) {
        if (intent == null) return;
        String cat = intent.getStringExtra(Constants.EXTRA_CATEGORY);
        if (cat != null && !cat.isEmpty()) {
            selectedCategory = cat;
        }
        String query = intent.getStringExtra(Constants.EXTRA_SEARCH_QUERY);
        if (query != null) {
            searchQuery = query.trim();
        }
    }

    private void setupCategoryChips() {
        chipGroupFilter.removeAllViews();
        List<String> categories = provider.getProductRepository().getCategories();

        for (String category : categories) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setChecked(category.equals(selectedCategory));
            chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
            chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
            chip.setChipStrokeWidth(UiUtils.dpToPx(this, 1));
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(v -> {
                selectedCategory = category;
                applyFilters();
            });
            chipGroupFilter.addView(chip);
        }
    }

    private void setupSearchAndSort() {
        if (!searchQuery.isEmpty()) {
            etSearch.setText(searchQuery);
            btnClearSearch.setVisibility(View.VISIBLE);
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                btnClearSearch.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnClearSearch.setOnClickListener(v -> etSearch.setText(""));

        findViewById(R.id.btnResetFilters).setOnClickListener(v -> {
            selectedCategory = Constants.CAT_ALL;
            searchQuery = "";
            sortMode = SORT_DEFAULT;
            etSearch.setText("");
            setupCategoryChips();
            applyFilters();
        });

        findViewById(R.id.btnSort).setOnClickListener(this::showSortMenu);
    }

    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, SORT_DEFAULT, 0, "Recommended");
        menu.getMenu().add(0, SORT_PRICE_LOW, 1, "Price: Low to High");
        menu.getMenu().add(0, SORT_PRICE_HIGH, 2, "Price: High to Low");
        menu.setOnMenuItemClickListener(item -> {
            sortMode = item.getItemId();
            applyFilters();
            return true;
        });
        menu.show();
    }

    private void loadProducts() {
        provider.getProductRepository().getAllProducts(new DataCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                allProducts.clear();
                if (result != null) allProducts.addAll(result);
                applyFilters();
            }

            @Override
            public void onError(String message) {
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void applyFilters() {
        List<Product> filtered = new ArrayList<>();
        String qLower = searchQuery.toLowerCase(Locale.US);

        for (Product p : allProducts) {
            boolean matchesCat = Constants.CAT_ALL.equals(selectedCategory)
                    || selectedCategory.equals(p.getCategory());
            boolean matchesQuery = qLower.isEmpty()
                    || p.getName().toLowerCase(Locale.US).contains(qLower)
                    || p.getVolumeLabel().toLowerCase(Locale.US).contains(qLower)
                    || p.getShortDescription().toLowerCase(Locale.US).contains(qLower);

            if (matchesCat && matchesQuery) {
                filtered.add(p);
            }
        }

        if (sortMode == SORT_PRICE_LOW) {
            Collections.sort(filtered, Comparator.comparingDouble(Product::getPricePkr));
        } else if (sortMode == SORT_PRICE_HIGH) {
            Collections.sort(filtered, (a, b) -> Double.compare(b.getPricePkr(), a.getPricePkr()));
        } else {
            Collections.sort(filtered, Comparator.comparingInt(Product::getSortOrder));
        }

        adapter.setProducts(filtered);
        int count = filtered.size();
        tvResultsCount.setText(count + (count == 1 ? " product available" : " products available"));

        boolean isEmpty = filtered.isEmpty();
        emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvProducts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, ProductDetailsActivity.class);
        intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getProductId());
        startActivity(intent);
    }

    @Override
    public void onAddToCart(Product product, int quantity) {
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;
        provider.getCartRepository().addToCart(customerId, product, quantity);
        NavigationHelper.updateCartBadge(this, bottomNav);
        UiUtils.showSnackbarWithAction(rootView,
                quantity + "× " + product.getName() + " added to cart",
                "View Cart",
                v -> startActivity(new Intent(this, CartActivity.class)));
    }
}
