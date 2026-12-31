package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.adapters.OrderAdapter;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.interfaces.OnOrderClickListener;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.NavigationHelper;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class MyOrdersActivity extends AppCompatActivity implements OnOrderClickListener {

    private RepositoryProvider provider;
    private BottomNavigationView bottomNav;
    private RecyclerView rvOrders;
    private OrderAdapter adapter;
    private View emptyView, rootView;
    private TextView tvEmptyTitle, tvEmptyDesc;

    private final List<Order> allOrders = new ArrayList<>();
    private int selectedTab = 0; // 0 = Active, 1 = Previous

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);
        rootView = findViewById(R.id.myOrdersRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        bottomNav = findViewById(R.id.bottomNav);
        rvOrders = findViewById(R.id.rvOrders);
        emptyView = findViewById(R.id.emptyOrdersView);
        tvEmptyTitle = findViewById(R.id.tvEmptyOrdersTitle);
        tvEmptyDesc = findViewById(R.id.tvEmptyOrdersDesc);

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(this);
        rvOrders.setAdapter(adapter);

        TabLayout tabLayout = findViewById(R.id.tabLayoutOrders);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedTab = tab.getPosition();
                renderTabOrders();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        findViewById(R.id.btnOrdersBrowse).setOnClickListener(v ->
                startActivity(new Intent(this, ProductsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        NavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_orders);
        loadOrders();
    }

    private void loadOrders() {
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;

        provider.getOrderRepository().getOrdersForCustomer(customerId, new DataCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                allOrders.clear();
                if (result != null) allOrders.addAll(result);
                renderTabOrders();
            }

            @Override
            public void onError(String message) {
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void renderTabOrders() {
        List<Order> filtered = new ArrayList<>();
        for (Order o : allOrders) {
            boolean active = OrderStatus.isActive(o.getOrderStatus());
            if ((selectedTab == 0 && active) || (selectedTab == 1 && !active)) {
                filtered.add(o);
            }
        }

        adapter.setOrders(filtered);
        boolean empty = filtered.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvOrders.setVisibility(empty ? View.GONE : View.VISIBLE);

        if (empty) {
            if (selectedTab == 0) {
                tvEmptyTitle.setText(R.string.empty_active_orders_title);
                tvEmptyDesc.setText(R.string.empty_active_orders_desc);
            } else {
                tvEmptyTitle.setText(R.string.empty_previous_orders_title);
                tvEmptyDesc.setText(R.string.empty_previous_orders_desc);
            }
        }
    }

    @Override
    public void onOrderClick(Order order) {
        Intent intent = new Intent(this, OrderDetailsActivity.class);
        intent.putExtra(Constants.EXTRA_ORDER_ID, order.getOrderId());
        startActivity(intent);
    }
}
