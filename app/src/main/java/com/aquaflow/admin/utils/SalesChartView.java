package com.aquaflow.admin.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.aquaflow.admin.models.SalesReport;
import com.aquaflow.customer.R;
import com.aquaflow.customer.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight, custom-drawn Material bar chart showing recent daily AquaFlow sales
 * in the brand's deep-blue to cyan gradient palette.
 */
public class SalesChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final List<SalesReport.DailySalesPoint> points = new ArrayList<>();

    public SalesChartView(Context context) {
        super(context);
        init(context);
    }

    public SalesChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SalesChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        gridPaint.setColor(ContextCompat.getColor(context, R.color.divider_color));
        gridPaint.setStrokeWidth(UiUtils.dpToPx(context, 1));

        emptyBarPaint.setColor(ContextCompat.getColor(context, R.color.aqua_surface_tinted));

        labelPaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));
        labelPaint.setTextSize(UiUtils.dpToPx(context, 11));
        labelPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(ContextCompat.getColor(context, R.color.aqua_primary_dark));
        valuePaint.setTextSize(UiUtils.dpToPx(context, 10));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setFakeBoldText(true);
    }

    public void setPoints(List<SalesReport.DailySalesPoint> data) {
        points.clear();
        if (data != null) {
            points.addAll(data);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        float topPad = UiUtils.dpToPx(getContext(), 22);
        float bottomPad = UiUtils.dpToPx(getContext(), 26);
        float sidePad = UiUtils.dpToPx(getContext(), 10);
        float chartBottom = height - bottomPad;
        float chartHeight = Math.max(1f, chartBottom - topPad);

        // Horizontal grid lines
        for (int i = 0; i <= 3; i++) {
            float y = topPad + (chartHeight * i / 3f);
            canvas.drawLine(sidePad, y, width - sidePad, y, gridPaint);
        }

        if (points.isEmpty()) {
            labelPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("No sales data in selected period", width / 2f, height / 2f, labelPaint);
            return;
        }

        double maxRev = 0;
        for (SalesReport.DailySalesPoint p : points) {
            if (p.getRevenuePkr() > maxRev) {
                maxRev = p.getRevenuePkr();
            }
        }
        if (maxRev <= 0) maxRev = 1000;

        int n = points.size();
        float usableW = width - (2 * sidePad);
        float slotW = usableW / n;
        float barW = Math.min(UiUtils.dpToPx(getContext(), 26), slotW * 0.52f);
        float radius = UiUtils.dpToPx(getContext(), 7);

        int startColor = ContextCompat.getColor(getContext(), R.color.aqua_accent);
        int endColor = ContextCompat.getColor(getContext(), R.color.aqua_primary_dark);

        for (int i = 0; i < n; i++) {
            SalesReport.DailySalesPoint p = points.get(i);
            float centerX = sidePad + slotW * i + slotW / 2f;
            float left = centerX - barW / 2f;
            float right = centerX + barW / 2f;

            // Background track
            rect.set(left, topPad, right, chartBottom);
            canvas.drawRoundRect(rect, radius, radius, emptyBarPaint);

            double ratio = p.getRevenuePkr() / maxRev;
            if (p.getRevenuePkr() > 0) {
                float barHeight = (float) Math.max(UiUtils.dpToPx(getContext(), 8), chartHeight * ratio);
                float barTop = chartBottom - barHeight;
                rect.set(left, barTop, right, chartBottom);

                barPaint.setShader(new LinearGradient(
                        left, barTop, left, chartBottom,
                        startColor, endColor, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(rect, radius, radius, barPaint);

                String shortVal = formatCompactPkr(p.getRevenuePkr());
                canvas.drawText(shortVal, centerX, barTop - UiUtils.dpToPx(getContext(), 5), valuePaint);
            }

            canvas.drawText(p.getLabel(), centerX, height - UiUtils.dpToPx(getContext(), 7), labelPaint);
        }
    }

    private String formatCompactPkr(double amount) {
        if (amount >= 1000) {
            return String.format(java.util.Locale.US, "%.1fk", amount / 1000.0);
        }
        return String.valueOf(Math.round(amount));
    }
}
