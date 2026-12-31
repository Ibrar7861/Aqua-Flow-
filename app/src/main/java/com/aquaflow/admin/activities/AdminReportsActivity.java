package com.aquaflow.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aquaflow.admin.models.SalesReport;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.admin.utils.AdminNavigationHelper;
import com.aquaflow.admin.utils.AdminReportCalculator;
import com.aquaflow.admin.utils.SalesChartView;
import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

/**
 * Admin Sales & Delivery Analytics screen with timeframe filtering,
 * custom bar chart, COD reconciliation, status breakdown, and top products.
 */
public class AdminReportsActivity extends AppCompatActivity {

    private AdminRepositoryProvider adminProvider;
    private BottomNavigationView bottomNav;
    private SwipeRefreshLayout swipeRefresh;
    private View rootView;
    private ChipGroup chipGroupRange;
    private SalesChartView salesChartView;

    private TextView tvRealizedRevenue, tvPipelineRevenue, tvTotalOrders, tvUnitsSold;
    private TextView tvCompletionRate, tvCancelRate, tvCodCollected, tvCodPending;
    private LinearLayout llStatusBreakdown, llTopProducts;

    private final List<Order> allOrders = new ArrayList<>();
    private int selectedRange = AdminReportCalculator.RANGE_ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);
        rootView = findViewById(R.id.adminReportsRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }

        bindViews();
        setupRangeChips();
        swipeRefresh.setOnRefreshListener(this::loadOrders);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }
        AdminNavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_admin_reports);
        loadOrders();
    }

    private void bindViews() {
        bottomNav = findViewById(R.id.adminBottomNav);
        swipeRefresh = findViewById(R.id.swipeAdminReports);
        swipeRefresh.setColorSchemeResources(R.color.aqua_primary, R.color.aqua_accent);
        chipGroupRange = findViewById(R.id.chipGroupReportRange);
        salesChartView = findViewById(R.id.salesChartView);

        tvRealizedRevenue = findViewById(R.id.tvReportRealizedRevenue);
        tvPipelineRevenue = findViewById(R.id.tvReportPipelineRevenue);
        tvTotalOrders = findViewById(R.id.tvReportTotalOrders);
        tvUnitsSold = findViewById(R.id.tvReportUnitsSold);
        tvCompletionRate = findViewById(R.id.tvReportCompletionRate);
        tvCancelRate = findViewById(R.id.tvReportCancelRate);
        tvCodCollected = findViewById(R.id.tvReportCodCollected);
        tvCodPending = findViewById(R.id.tvReportCodPending);
        llStatusBreakdown = findViewById(R.id.llReportStatusBreakdown);
        llTopProducts = findViewById(R.id.llReportTopProducts);
    }

    private void setupRangeChips() {
        chipGroupRange.removeAllViews();
        String[] labels = {"All Time", "Today", "Last 7 Days", "Last 30 Days"};
        int[] ranges = {
                AdminReportCalculator.RANGE_ALL,
                AdminReportCalculator.RANGE_TODAY,
                AdminReportCalculator.RANGE_7_DAYS,
                AdminReportCalculator.RANGE_30_DAYS
        };

        for (int i = 0; i < labels.length; i++) {
            int range = ranges[i];
            Chip chip = new Chip(this);
            chip.setText(labels[i]);
            chip.setCheckable(true);
            chip.setChecked(range == selectedRange);
            chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
            chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
            chip.setChipStrokeWidth(UiUtils.dpToPx(this, 1));
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(v -> {
                selectedRange = range;
                renderReport();
            });
            chipGroupRange.addView(chip);
        }
    }

    private void loadOrders() {
        adminProvider.getOrderRepository().getAllOrders(new DataCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                swipeRefresh.setRefreshing(false);
                allOrders.clear();
                if (result != null) allOrders.addAll(result);
                renderReport();
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void renderReport() {
        SalesReport report = AdminReportCalculator.buildSalesReport(allOrders, selectedRange);

        tvRealizedRevenue.setText(FormatUtils.formatPkr(report.getRealizedRevenuePkr()));
        tvPipelineRevenue.setText("Active pipeline: " + FormatUtils.formatPkr(report.getPipelineRevenuePkr())
                + " • Avg order: " + FormatUtils.formatPkr(report.getAverageOrderValuePkr()));

        tvTotalOrders.setText(String.valueOf(report.getTotalOrders()));
        tvUnitsSold.setText(report.getTotalUnitsSold() + " water units ordered");
        tvCompletionRate.setText(report.getCompletionRatePercent() + "%");
        tvCancelRate.setText(report.getCancellationRatePercent() + "% cancelled");

        tvCodCollected.setText(FormatUtils.formatPkr(report.getCodCollectedPkr()));
        tvCodPending.setText(FormatUtils.formatPkr(report.getCodPendingPkr()));

        salesChartView.setPoints(report.getDailyPoints());
        renderStatusBreakdown(report);
        renderTopProducts(report);
    }

    private void renderStatusBreakdown(SalesReport report) {
        llStatusBreakdown.removeAllViews();
        int total = Math.max(1, report.getTotalOrders());

        addBreakdownRow(OrderStatus.PENDING, report.getPendingCount(), total, R.color.status_pending_fg);
        addBreakdownRow(OrderStatus.CONFIRMED, report.getConfirmedCount(), total, R.color.status_confirmed_fg);
        addBreakdownRow(OrderStatus.ASSIGNED_TO_RIDER, report.getAssignedCount(), total, R.color.status_assigned_fg);
        addBreakdownRow(OrderStatus.ON_THE_WAY, report.getOnTheWayCount(), total, R.color.status_ontheway_fg);
        addBreakdownRow(OrderStatus.DELIVERED, report.getDeliveredOrders(), total, R.color.status_delivered_fg);
        addBreakdownRow(OrderStatus.CANCELLED, report.getCancelledOrders(), total, R.color.status_cancelled_fg);
    }

    private void addBreakdownRow(String label, int count, int total, int colorRes) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, UiUtils.dpToPx(this, 6), 0, UiUtils.dpToPx(this, 6));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvLabel = new TextView(this);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvLabel.setText(label);
        tvLabel.setTextSize(13f);
        tvLabel.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

        TextView tvValue = new TextView(this);
        int pct = Math.round((count * 100f) / total);
        tvValue.setText(count + " (" + pct + "%)");
        tvValue.setTextSize(12f);
        tvValue.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

        header.addView(tvLabel);
        header.addView(tvValue);

        LinearProgressIndicator bar = new LinearProgressIndicator(this);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = UiUtils.dpToPx(this, 4);
        bar.setLayoutParams(barLp);
        bar.setMax(100);
        bar.setProgress(pct);
        bar.setTrackThickness(UiUtils.dpToPx(this, 7));
        bar.setTrackCornerRadius(UiUtils.dpToPx(this, 4));
        bar.setTrackColor(ContextCompat.getColor(this, R.color.aqua_surface_tinted));
        bar.setIndicatorColor(ContextCompat.getColor(this, colorRes));

        container.addView(header);
        container.addView(bar);
        llStatusBreakdown.addView(container);
    }

    private void renderTopProducts(SalesReport report) {
        llTopProducts.removeAllViews();
        List<SalesReport.TopProductStat> top = report.getTopProducts();
        if (top.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No product sales recorded in this period.");
            empty.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            empty.setTextSize(13f);
            llTopProducts.addView(empty);
            return;
        }

        int limit = Math.min(5, top.size());
        for (int i = 0; i < limit; i++) {
            SalesReport.TopProductStat stat = top.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, UiUtils.dpToPx(this, 8), 0, UiUtils.dpToPx(this, 8));

            TextView rank = new TextView(this);
            int size = UiUtils.dpToPx(this, 26);
            LinearLayout.LayoutParams rankLp = new LinearLayout.LayoutParams(size, size);
            rank.setLayoutParams(rankLp);
            rank.setGravity(Gravity.CENTER);
            rank.setText(String.valueOf(i + 1));
            rank.setTextSize(12f);
            rank.setTextColor(ContextCompat.getColor(this, R.color.aqua_primary_dark));
            rank.setBackgroundResource(R.drawable.bg_circle_soft_blue);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            infoLp.setMarginStart(UiUtils.dpToPx(this, 10));
            info.setLayoutParams(infoLp);

            TextView name = new TextView(this);
            name.setText(stat.getProductName());
            name.setTextSize(14f);
            name.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

            TextView units = new TextView(this);
            units.setText(stat.getUnitsSold() + " units sold");
            units.setTextSize(11f);
            units.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

            info.addView(name);
            info.addView(units);

            TextView rev = new TextView(this);
            rev.setText(FormatUtils.formatPkr(stat.getRevenuePkr()));
            rev.setTextSize(14f);
            rev.setTextColor(ContextCompat.getColor(this, R.color.aqua_primary));
            rev.setTypeface(null, android.graphics.Typeface.BOLD);

            row.addView(rank);
            row.addView(info);
            row.addView(rev);
            llTopProducts.addView(row);
        }
    }

    private void redirectToAdminLogin() {
        Intent intent = new Intent(this, AdminLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
