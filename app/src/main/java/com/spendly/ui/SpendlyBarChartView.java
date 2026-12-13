package com.spendly.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import com.spendly.R;
import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight, database-backed bar chart view styled in Spendly's sage-green and cream palette.
 */
public class SpendlyBarChartView extends View {

    public static class BarEntry {
        public final String label;
        public final long valuePaise;
        public final int colorResId;

        public BarEntry(String label, long valuePaise, int colorResId) {
            this.label = label;
            this.valuePaise = Math.max(0L, valuePaise);
            this.colorResId = colorResId;
        }
    }

    private final List<BarEntry> entries = new ArrayList<>();
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();

    public SpendlyBarChartView(Context context) {
        super(context);
        init(context);
    }

    public SpendlyBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SpendlyBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        labelPaint.setColor(ContextCompat.getColor(context, R.color.spendly_text_secondary));
        labelPaint.setTextSize(11f * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(ContextCompat.getColor(context, R.color.spendly_text_primary));
        valuePaint.setTextSize(10f * density);
        valuePaint.setTextAlign(Paint.Align.CENTER);

        gridPaint.setColor(ContextCompat.getColor(context, R.color.spendly_border));
        gridPaint.setStrokeWidth(1f * density);
    }

    public void setData(List<BarEntry> newEntries) {
        entries.clear();
        if (newEntries != null) {
            entries.addAll(newEntries);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        float density = getResources().getDisplayMetrics().density;
        float topPad = 24f * density;
        float bottomPad = 28f * density;
        float sidePad = 12f * density;
        float chartHeight = height - topPad - bottomPad;
        if (chartHeight <= 0) return;

        // Baseline
        float baseY = height - bottomPad;
        canvas.drawLine(sidePad, baseY, width - sidePad, baseY, gridPaint);

        if (entries.isEmpty()) {
            labelPaint.setTextSize(13f * density);
            canvas.drawText("No data to display", width / 2f, height / 2f, labelPaint);
            labelPaint.setTextSize(11f * density);
            return;
        }

        long maxVal = 1L;
        for (BarEntry e : entries) {
            if (e.valuePaise > maxVal) {
                maxVal = e.valuePaise;
            }
        }

        int count = entries.size();
        float availableWidth = width - 2 * sidePad;
        float slotWidth = availableWidth / count;
        float barWidth = Math.min(36f * density, slotWidth * 0.55f);
        float radius = 6f * density;

        for (int i = 0; i < count; i++) {
            BarEntry entry = entries.get(i);
            float centerX = sidePad + slotWidth * i + slotWidth / 2f;
            float ratio = (float) entry.valuePaise / (float) maxVal;
            float barHeight = Math.max(entry.valuePaise > 0 ? 4f * density : 0f, chartHeight * ratio);

            barPaint.setColor(ContextCompat.getColor(getContext(), entry.colorResId));
            barRect.set(
                    centerX - barWidth / 2f,
                    baseY - barHeight,
                    centerX + barWidth / 2f,
                    baseY
            );
            canvas.drawRoundRect(barRect, radius, radius, barPaint);

            // Value above bar
            String valLabel = formatCompactRupees(entry.valuePaise);
            canvas.drawText(valLabel, centerX, baseY - barHeight - 6f * density, valuePaint);

            // Label below bar
            String label = entry.label.length() > 8 ? entry.label.substring(0, 7) + "…" : entry.label;
            canvas.drawText(label, centerX, height - 8f * density, labelPaint);
        }
    }

    private String formatCompactRupees(long paise) {
        long rupees = paise / 100;
        if (rupees >= 100000) {
            return String.format(java.util.Locale.US, "₹%.1fL", rupees / 100000.0);
        } else if (rupees >= 1000) {
            return String.format(java.util.Locale.US, "₹%.1fk", rupees / 1000.0);
        } else {
            return "₹" + rupees;
        }
    }
}
