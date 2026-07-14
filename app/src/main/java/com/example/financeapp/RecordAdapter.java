package com.example.financeapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RecordAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_RECORD = 1;

    // 混合列表：包含 DateHeader 和 Record
    private final List<Object> items = new ArrayList<>();
    private final OnRecordActionListener listener;

    // 分类颜色
    private static final Map<String, Integer> CAT_BG_COLORS = new HashMap<>();
    static {
        CAT_BG_COLORS.put("餐饮", 0x22FF6384);
        CAT_BG_COLORS.put("交通", 0x2236A2EB);
        CAT_BG_COLORS.put("购物", 0x22FFCE56);
        CAT_BG_COLORS.put("娱乐", 0x224BC0C0);
        CAT_BG_COLORS.put("医疗", 0x22FF9F40);
        CAT_BG_COLORS.put("教育", 0x227B68EE);
        CAT_BG_COLORS.put("居家", 0x222E8B57);
        CAT_BG_COLORS.put("工资", 0x229966FF);
        CAT_BG_COLORS.put("兼职", 0x2220B2AA);
        CAT_BG_COLORS.put("理财", 0x22DAA520);
        CAT_BG_COLORS.put("红包", 0x22FF6B6B);
        CAT_BG_COLORS.put("其他", 0x2290A4AE);
    }

    private static final Map<String, Integer> CAT_ICON_COLORS = new HashMap<>();
    static {
        CAT_ICON_COLORS.put("餐饮", 0xFFFF6384);
        CAT_ICON_COLORS.put("交通", 0xFF36A2EB);
        CAT_ICON_COLORS.put("购物", 0xFFFFCE56);
        CAT_ICON_COLORS.put("娱乐", 0xFF4BC0C0);
        CAT_ICON_COLORS.put("医疗", 0xFFFF9F40);
        CAT_ICON_COLORS.put("教育", 0xFF7B68EE);
        CAT_ICON_COLORS.put("居家", 0xFF2E8B57);
        CAT_ICON_COLORS.put("工资", 0xFF9966FF);
        CAT_ICON_COLORS.put("兼职", 0xFF20B2AA);
        CAT_ICON_COLORS.put("理财", 0xFFDAA520);
        CAT_ICON_COLORS.put("红包", 0xFFFF6B6B);
        CAT_ICON_COLORS.put("其他", 0xFF90A4AE);
    }

    public interface OnRecordActionListener {
        void onEdit(Record record);
        void onDelete(Record record);
    }

    public RecordAdapter(OnRecordActionListener listener) {
        this.listener = listener;
    }

    public void setRecords(List<Record> records) {
        items.clear();
        String lastDate = "";
        for (Record r : records) {
            if (!r.getDate().equals(lastDate)) {
                items.add(new DateHeader(r.getDate()));
                lastDate = r.getDate();
            }
            items.add(r);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int pos) {
        return items.get(pos) instanceof DateHeader ? TYPE_HEADER : TYPE_RECORD;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_date_header, parent, false);
            return new HeaderHolder(v);
        } else {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_record, parent, false);
            return new RecordHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
        if (holder instanceof HeaderHolder) {
            ((HeaderHolder) holder).bind((DateHeader) items.get(pos));
        } else {
            Record r = (Record) items.get(pos);
            ((RecordHolder) holder).bind(r);
            // 点击编辑
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(r);
            });
            // 长按删除
            holder.itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onDelete(r);
                return true;
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // ---- Date Header Item ----
    static class DateHeader {
        String date;
        DateHeader(String date) { this.date = date; }
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvDayOfWeek, tvSummary;
        HeaderHolder(View v) {
            super(v);
            tvDate = v.findViewById(R.id.tv_header_date);
            tvDayOfWeek = v.findViewById(R.id.tv_header_day);
            tvSummary = v.findViewById(R.id.tv_header_summary);
        }
        void bind(DateHeader h) {
            String display = formatDateHeader(h.date);
            // 解析日期获取星期几
            String[] parts = display.split(" ", 2);
            tvDate.setText(parts[0]);
            if (parts.length > 1) {
                tvDayOfWeek.setText(parts[1]);
                tvDayOfWeek.setVisibility(View.VISIBLE);
            } else {
                tvDayOfWeek.setVisibility(View.GONE);
            }
            tvSummary.setVisibility(View.GONE);
        }
    }

    // ---- Record Item ----
    static class RecordHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvCategory, tvDate, tvAmount, tvNote;
        View iconBg;
        RecordHolder(View v) {
            super(v);
            tvIcon = v.findViewById(R.id.tv_icon);
            tvCategory = v.findViewById(R.id.tv_category);
            tvDate = v.findViewById(R.id.tv_date);
            tvAmount = v.findViewById(R.id.tv_amount);
            tvNote = v.findViewById(R.id.tv_note);
            iconBg = v.findViewById(R.id.icon_bg);
        }
        void bind(Record r) {
            tvIcon.setText(getCategoryIcon(r.getCategory()));
            tvCategory.setText(r.getCategory());
            tvDate.setText(r.getDate());

            // 彩色图标背景
            int iconColor = CAT_ICON_COLORS.getOrDefault(r.getCategory(), 0xFF90A4AE);
            int bgColor = CAT_BG_COLORS.getOrDefault(r.getCategory(), 0x2290A4AE);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            bg.setColor(bgColor);
            bg.setStroke(2, iconColor);
            iconBg.setBackground(bg);

            if (r.getType() == 0) {
                tvAmount.setText("-¥" + String.format("%.2f", r.getAmount()));
                tvAmount.setTextColor(Color.parseColor("#E53935"));
            } else {
                tvAmount.setText("+¥" + String.format("%.2f", r.getAmount()));
                tvAmount.setTextColor(Color.parseColor("#43A047"));
            }

            if (r.getNote() != null && !r.getNote().isEmpty()) {
                tvNote.setText(r.getNote());
                tvNote.setVisibility(View.VISIBLE);
            } else {
                tvNote.setVisibility(View.GONE);
            }
        }
    }

    // ---- Helpers ----
    private static String formatDateHeader(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date d = sdf.parse(date);
            Calendar cal = Calendar.getInstance();
            Calendar today = Calendar.getInstance();
            cal.setTime(d);

            // Reset time for comparison
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);
            Calendar yesterday = (Calendar) today.clone();
            yesterday.add(Calendar.DAY_OF_MONTH, -1);

            SimpleDateFormat dateFmt = new SimpleDateFormat("MM月dd日", Locale.getDefault());
            String dateStr = dateFmt.format(d);

            if (cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) {
                return dateStr + " 今天";
            }
            if (cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)) {
                return dateStr + " 昨天";
            }
            String[] weekDays = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
            return dateStr + " " + weekDays[cal.get(Calendar.DAY_OF_WEEK) - 1];
        } catch (ParseException e) {
            return date;
        }
    }

    private static String getCategoryIcon(String cat) {
        if (cat == null) return "❓";
        switch (cat) {
            case "餐饮": return "🍴";
            case "交通": return "🚌";
            case "购物": return "🛍";
            case "娱乐": return "🎮";
            case "医疗": return "🏥";
            case "教育": return "📚";
            case "居家": return "🏠";
            case "工资": return "💰";
            case "兼职": return "💼";
            case "理财": return "📈";
            case "红包": return "🧧";
            default: return "❓";
        }
    }
}
