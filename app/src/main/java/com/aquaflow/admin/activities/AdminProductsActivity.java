package com.aquaflow.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aquaflow.admin.adapters.AdminProductAdapter;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.admin.utils.AdminNavigationHelper;
import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Admin Water Products Management screen: add, edit, price/stock update,
 * availability toggle, and delete with full persistence shared with Customer catalog.
 */
public class AdminProductsActivity extends AppCompatActivity implements AdminProductAdapter.OnAdminProductActionListener {

    private static final String[] IMAGE_LABELS = {
            "19L Dispenser Bottle",
            "12L Handle Bottle",
            "6L Family Bottle",
            "1.5L 6-Pack",
            "500ml 12-Pack",
            "330ml Event Case"
    };
    private static final String[] IMAGE_RES_NAMES = {
            "img_bottle_19l",
            "img_bottle_12l",
            "img_bottle_6l",
            "img_pack_1_5l",
            "img_pack_500ml",
            "img_pack_330ml"
    };

    private AdminRepositoryProvider adminProvider;
    private BottomNavigationView bottomNav;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvProducts;
    private AdminProductAdapter adapter;
    private View emptyView, rootView;
    private TextView tvStats;
    private EditText etSearch;
    private ChipGroup chipGroupCat;

    private final List<Product> allProducts = new ArrayList<>();
    private String selectedCategory = Constants.CAT_ALL;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_products);
        rootView = findViewById(R.id.adminProductsRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }

        bindViews();
        setupCategoryChips();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }
        AdminNavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_admin_products);
        loadProducts();
    }

    private void bindViews() {
        bottomNav = findViewById(R.id.adminBottomNav);
        swipeRefresh = findViewById(R.id.swipeAdminProducts);
        swipeRefresh.setColorSchemeResources(R.color.aqua_primary, R.color.aqua_accent);
        rvProducts = findViewById(R.id.rvAdminProducts);
        emptyView = findViewById(R.id.emptyAdminProductsView);
        tvStats = findViewById(R.id.tvAdminProductsStats);
        etSearch = findViewById(R.id.etAdminProductSearch);
        chipGroupCat = findViewById(R.id.chipGroupAdminProdCat);

        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProductAdapter(this);
        rvProducts.setAdapter(adapter);
    }

    private void setupCategoryChips() {
        chipGroupCat.removeAllViews();
        List<String> cats = new ArrayList<>();
        cats.add(Constants.CAT_ALL);
        cats.addAll(adminProvider.getProductRepository().getCategories());

        for (String c : cats) {
            Chip chip = new Chip(this);
            chip.setText(c);
            chip.setCheckable(true);
            chip.setChecked(c.equals(selectedCategory));
            chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
            chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
            chip.setChipStrokeWidth(UiUtils.dpToPx(this, 1));
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(v -> {
                selectedCategory = c;
                applyFilters();
            });
            chipGroupCat.addView(chip);
        }
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadProducts);
        findViewById(R.id.fabAddProduct).setOnClickListener(v -> showProductDialog(null));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadProducts() {
        adminProvider.getProductRepository().getAllProducts(new DataCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                swipeRefresh.setRefreshing(false);
                allProducts.clear();
                if (result != null) allProducts.addAll(result);

                int avail = 0;
                for (Product p : allProducts) {
                    if (p.isAvailable()) avail++;
                }
                tvStats.setText(allProducts.size() + " products • " + avail + " visible to customers");
                applyFilters();
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void applyFilters() {
        List<Product> filtered = new ArrayList<>();
        String q = searchQuery.toLowerCase(Locale.US);

        for (Product p : allProducts) {
            boolean matchesCat = Constants.CAT_ALL.equals(selectedCategory)
                    || selectedCategory.equals(p.getCategory());
            boolean matchesQuery = q.isEmpty()
                    || safeLower(p.getName()).contains(q)
                    || safeLower(p.getVolumeLabel()).contains(q)
                    || safeLower(p.getCategory()).contains(q);
            if (matchesCat && matchesQuery) {
                filtered.add(p);
            }
        }

        adapter.setProducts(filtered);
        boolean empty = filtered.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvProducts.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private String safeLower(String val) {
        return val != null ? val.toLowerCase(Locale.US) : "";
    }

    @Override
    public void onEditProduct(Product product) {
        showProductDialog(product);
    }

    @Override
    public void onDeleteProduct(Product product) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Product?")
                .setMessage("Remove \"" + product.getName() + "\" from the AquaFlow catalog?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) ->
                        adminProvider.getProductRepository().deleteProduct(product.getProductId(),
                                new DataCallback<Boolean>() {
                                    @Override
                                    public void onSuccess(Boolean deleted) {
                                        UiUtils.showSnackbar(rootView, product.getName() + " deleted.");
                                        loadProducts();
                                    }

                                    @Override
                                    public void onError(String message) {
                                        UiUtils.showSnackbar(rootView, message);
                                    }
                                }))
                .show();
    }

    @Override
    public void onToggleAvailability(Product product, boolean available) {
        adminProvider.getProductRepository().updateProductAvailability(
                product.getProductId(), available, new DataCallback<Product>() {
                    @Override
                    public void onSuccess(Product updated) {
                        UiUtils.showSnackbar(rootView, updated.getName()
                                + (updated.isAvailable() ? " is now available." : " marked unavailable."));
                        loadProducts();
                    }

                    @Override
                    public void onError(String message) {
                        UiUtils.showSnackbar(rootView, message);
                        loadProducts();
                    }
                });
    }

    private void showProductDialog(Product existing) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_product, null);
        TextInputLayout tilName = dialogView.findViewById(R.id.tilProdName);
        TextInputLayout tilVolume = dialogView.findViewById(R.id.tilProdVolume);
        TextInputLayout tilPrice = dialogView.findViewById(R.id.tilProdPrice);
        TextInputLayout tilStock = dialogView.findViewById(R.id.tilProdStock);
        TextInputLayout tilShortDesc = dialogView.findViewById(R.id.tilProdShortDesc);

        TextInputEditText etName = dialogView.findViewById(R.id.etProdName);
        TextInputEditText etVolume = dialogView.findViewById(R.id.etProdVolume);
        TextInputEditText etPrice = dialogView.findViewById(R.id.etProdPrice);
        TextInputEditText etStock = dialogView.findViewById(R.id.etProdStock);
        TextInputEditText etShortDesc = dialogView.findViewById(R.id.etProdShortDesc);
        TextInputEditText etDesc = dialogView.findViewById(R.id.etProdDesc);

        Spinner spinnerCat = dialogView.findViewById(R.id.spinnerProdCategory);
        Spinner spinnerImg = dialogView.findViewById(R.id.spinnerProdImage);
        MaterialSwitch switchAvail = dialogView.findViewById(R.id.switchDialogAvailable);
        MaterialSwitch switchPop = dialogView.findViewById(R.id.switchDialogPopular);

        List<String> categories = adminProvider.getProductRepository().getCategories();
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCat.setAdapter(catAdapter);

        ArrayAdapter<String> imgAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, IMAGE_LABELS);
        spinnerImg.setAdapter(imgAdapter);

        boolean isEdit = existing != null;
        if (isEdit) {
            etName.setText(existing.getName());
            etVolume.setText(existing.getVolumeLabel());
            etPrice.setText(String.valueOf(Math.round(existing.getPricePkr())));
            etStock.setText(String.valueOf(existing.getStockQty()));
            etShortDesc.setText(existing.getShortDescription());
            etDesc.setText(existing.getDescription());
            switchAvail.setChecked(existing.isAvailable());
            switchPop.setChecked(existing.isPopular());

            int catIdx = categories.indexOf(existing.getCategory());
            if (catIdx >= 0) spinnerCat.setSelection(catIdx);
            int imgIdx = Arrays.asList(IMAGE_RES_NAMES).indexOf(existing.getImageResName());
            if (imgIdx >= 0) spinnerImg.setSelection(imgIdx);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? "Edit Product" : "Add Water Product")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(isEdit ? "Save Changes" : "Add Product", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            tilName.setError(null);
            tilVolume.setError(null);
            tilPrice.setError(null);
            tilStock.setError(null);
            tilShortDesc.setError(null);

            String name = getText(etName);
            String volume = getText(etVolume);
            String priceStr = getText(etPrice);
            String stockStr = getText(etStock);
            String shortDesc = getText(etShortDesc);
            String desc = getText(etDesc);

            boolean valid = true;
            if (name.length() < 2) {
                tilName.setError("Enter product name.");
                valid = false;
            }
            if (volume.isEmpty()) {
                tilVolume.setError("Enter volume/pack label.");
                valid = false;
            }

            double price = 0;
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) {
                    tilPrice.setError("Enter price > 0.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                tilPrice.setError("Enter valid PKR price.");
                valid = false;
            }

            int stock = 0;
            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    tilStock.setError("Stock cannot be negative.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                tilStock.setError("Enter stock qty.");
                valid = false;
            }

            if (shortDesc.isEmpty()) {
                tilShortDesc.setError("Enter a short summary.");
                valid = false;
            }

            if (!valid) return;

            Product p = isEdit ? existing : new Product();
            p.setName(name);
            p.setVolumeLabel(volume);
            p.setPricePkr(price);
            p.setStockQty(stock);
            p.setCategory(categories.get(spinnerCat.getSelectedItemPosition()));
            p.setImageResName(IMAGE_RES_NAMES[spinnerImg.getSelectedItemPosition()]);
            p.setShortDescription(shortDesc);
            p.setDescription(desc.isEmpty() ? shortDesc : desc);
            p.setAvailable(switchAvail.isChecked());
            p.setPopular(switchPop.isChecked());
            if (!isEdit) {
                p.setPhLevel("7.2 – 7.6");
                p.setTdsLevel("110 – 130 mg/L");
                p.setSealType("Tamper-Evident Heat Seal");
            }

            adminProvider.getProductRepository().saveProduct(p, new DataCallback<Product>() {
                @Override
                public void onSuccess(Product saved) {
                    dialog.dismiss();
                    UiUtils.showSnackbar(rootView, (isEdit ? "Updated " : "Added ") + saved.getName());
                    loadProducts();
                }

                @Override
                public void onError(String message) {
                    UiUtils.showSnackbar(rootView, message);
                }
            });
        }));

        dialog.show();
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void redirectToAdminLogin() {
        Intent intent = new Intent(this, AdminLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
