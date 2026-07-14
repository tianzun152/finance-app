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

public class PieChartView extends View {

    private List<SliceData> slices = new ArrayList<>();
    private final Paint slicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint legendPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private float totalValue;

    public static class SliceData {
        public String label;
        public float value;
        public int color;
        public SliceData(String label, float value, int color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    public PieChartView(Context context) { super(context); init(); }
    public PieChartView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public PieChartView(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(); }

    private void init() {
        slicePaint.setStyle(Paint.Style.FILL);
        labelPaint.setColor(Color.WHITE);
        labelPaint.setTextSize(26f);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setFakeBoldText(true);
        legendPaint.setTextSize(24f);
        legendPaint.setTextAlign(Paint.Align.LEFT);
    }

    public void setData(List<SliceData> data) {
        slices.clear();
        totalValue = 0;
        if (data != null) {
            for (SliceData s : data) {
                if (s.value > 0) { slices.add(s); totalValue += s.value; }
            }
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f - 40f;
        float radius = Math.min(cx, cy) - 50f;
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);

        if (totalValue == 0 || slices.isEmpty()) {
            slicePaint.setColor(Color.LTGRAY);
            canvas.drawArc(oval, 0, 360, true, slicePaint);
            legendPaint.setColor(Color.GRAY);
            canvas.drawText("暂无支出数据", cx - legendPaint.measureText("暂无支出数据") / 2f, cy + 14, legendPaint);
            return;
        }

        float startAngle = -90f;
        for (SliceData s : slices) {
            float sweep = s.value / totalValue * 360f;
            slicePaint.setColor(s.color);
            canvas.drawArc(oval, startAngle, sweep + 0.5f, true, slicePaint);

            float mid = startAngle + sweep / 2f;
            int pct = Math.round(s.value / totalValue * 100f);
            if (pct >= 5) {
                float lx = cx + (float) Math.cos(Math.toRadians(mid)) * radius * 0.6f;
                float ly = cy + (float) Math.sin(Math.toRadians(mid)) * radius * 0.6f;
                canvas.drawText(pct + "%", lx, ly + 8, labelPaint);
            }
            startAngle += sweep;
        }

        // Legend
        float lx = 24f, ly = cy + radius + 36f;
        float cr = 10f;
        for (SliceData s : slices) {
            slicePaint.setColor(s.color);
            canvas.drawCircle(lx + cr, ly, cr, slicePaint);
            legendPaint.setColor(Color.DKGRAY);
            int pct = Math.round(s.value / totalValue * 100f);
            String txt = s.label + "  ¥" + String.format("%.0f", s.value) + " (" + pct + "%)";
            canvas.drawText(txt, lx + cr + 24f, ly + 8, legendPaint);
            ly += 38f;
        }
    }
}
