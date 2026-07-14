package com.example.financeapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class BarChartView extends View {

    private List<BarData> bars = new ArrayList<>();
    private float maxValue;
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float chartLeft, chartTop, chartRight, chartBottom;

    public static class BarData {
        public String label;
        public float income;
        public float expense;
        public BarData(String label, float income, float expense) {
            this.label = label; this.income = income; this.expense = expense;
        }
    }

    public BarChartView(Context context) { super(context); init(); }
    public BarChartView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public BarChartView(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(); }

    private void init() {
        textPaint.setTextSize(22f);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(List<BarData> data) {
        bars.clear();
        maxValue = 0;
        if (data != null) {
            for (BarData b : data) {
                bars.add(b);
                if (b.income > maxValue) maxValue = b.income;
                if (b.expense > maxValue) maxValue = b.expense;
            }
        }
        if (maxValue == 0) maxValue = 100;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (bars.isEmpty()) {
            textPaint.setColor(Color.GRAY);
            canvas.drawText("暂无数据", w / 2f, h / 2f, textPaint);
            return;
        }

        float padLeft = 60f, padRight = 20f, padTop = 30f, padBottom = 80f;
        chartLeft = padLeft;
        chartTop = padTop;
        chartRight = w - padRight;
        chartBottom = h - padBottom;
        float chartH = chartBottom - chartTop;

        int n = bars.size();
        float totalGroupWidth = (chartRight - chartLeft) / n;
        float barWidth = totalGroupWidth * 0.3f;
        float gap = totalGroupWidth * 0.1f;

        for (int i = 0; i < n; i++) {
            BarData b = bars.get(i);
            float cx = chartLeft + totalGroupWidth * i + totalGroupWidth / 2f;

            // expense bar (left side of group)
            float expH = chartH * (b.expense / maxValue);
            barPaint.setColor(Color.parseColor("#E53935"));
            canvas.drawRoundRect(
                    cx - barWidth - gap / 2f, chartBottom - expH,
                    cx - gap / 2f, chartBottom,
                    8f, 8f, barPaint);

            // income bar (right side of group)
            float incH = chartH * (b.income / maxValue);
            barPaint.setColor(Color.parseColor("#43A047"));
            canvas.drawRoundRect(
                    cx + gap / 2f, chartBottom - incH,
                    cx + barWidth + gap / 2f, chartBottom,
                    8f, 8f, barPaint);

            // label
            textPaint.setColor(Color.DKGRAY);
            canvas.drawText(b.label, cx, chartBottom + 28f, textPaint);
        }

        // Legend
        float legY = chartBottom + 56f;
        barPaint.setColor(Color.parseColor("#43A047"));
        canvas.drawRect(chartLeft + 100f, legY - 8f, chartLeft + 128f, legY + 8f, barPaint);
        textPaint.setColor(Color.DKGRAY);
        textPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("收入", chartLeft + 136f, legY + 6f, textPaint);

        barPaint.setColor(Color.parseColor("#E53935"));
        canvas.drawRect(chartLeft + 210f, legY - 8f, chartLeft + 238f, legY + 8f, barPaint);
        canvas.drawText("支出", chartLeft + 246f, legY + 6f, textPaint);

        textPaint.setTextAlign(Paint.Align.CENTER);
    }
}
