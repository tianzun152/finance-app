package com.example.financeapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatisticsFragment extends Fragment {

    private PieChartView pieChartView;
    private BarChartView barChartView;
    private TextView tvTotalIncome, tvTotalExpense, tvBalance;
    private TextView tvMonthLabel;
    private RecordDao recordDao;
    private int userId;

    private static final Map<String, Integer> CAT_COLORS = new HashMap<>();
    static {
        CAT_COLORS.put("餐饮", 0xFFFF6384);
        CAT_COLORS.put("交通", 0xFF36A2EB);
        CAT_COLORS.put("购物", 0xFFFFCE56);
        CAT_COLORS.put("娱乐", 0xFF4BC0C0);
        CAT_COLORS.put("医疗", 0xFFFF9F40);
        CAT_COLORS.put("教育", 0xFF7B68EE);
        CAT_COLORS.put("居家", 0xFF2E8B57);
        CAT_COLORS.put("工资", 0xFF9966FF);
        CAT_COLORS.put("兼职", 0xFF20B2AA);
        CAT_COLORS.put("理财", 0xFFDAA520);
        CAT_COLORS.put("红包", 0xFFFF6B6B);
        CAT_COLORS.put("其他", 0xFF90A4AE);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recordDao = new RecordDao(requireContext());
        userId = PreferenceUtil.loadUserId(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_statistics, container, false);

        tvTotalIncome = v.findViewById(R.id.tv_stat_income);
        tvTotalExpense = v.findViewById(R.id.tv_stat_expense);
        tvBalance = v.findViewById(R.id.tv_stat_balance);
        tvMonthLabel = v.findViewById(R.id.tv_month_label);
        pieChartView = v.findViewById(R.id.pie_chart);
        barChartView = v.findViewById(R.id.bar_chart);

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        String month = sdf.format(new Date());
        tvMonthLabel.setText(month + " 统计分析");

        MonthlySummary summary = recordDao.getMonthlySummary(userId, month);
        tvTotalIncome.setText(String.format("¥%.2f", summary.getTotalIncome()));
        tvTotalExpense.setText(String.format("¥%.2f", summary.getTotalExpense()));
        double bal = summary.getBalance();
        if (bal >= 0) {
            tvBalance.setText(String.format("¥%.2f", bal));
            tvBalance.setTextColor(0xFF43A047);
        } else {
            tvBalance.setText(String.format("-¥%.2f", Math.abs(bal)));
            tvBalance.setTextColor(0xFFE53935);
        }

        // Pie chart - expense breakdown
        List<Record> records = recordDao.queryByMonth(userId, month);
        Map<String, Float> catMap = new HashMap<>();
        for (Record r : records) {
            if (r.getType() == 0) {
                String cat = r.getCategory();
                catMap.put(cat, catMap.getOrDefault(cat, 0f) + (float) r.getAmount());
            }
        }
        List<PieChartView.SliceData> slices = new ArrayList<>();
        for (Map.Entry<String, Float> e : catMap.entrySet()) {
            int color = CAT_COLORS.getOrDefault(e.getKey(), 0xFF90A4AE);
            slices.add(new PieChartView.SliceData(e.getKey(), e.getValue(), color));
        }
        pieChartView.setData(slices);

        // Bar chart - recent 6 months
        String[] months = new String[6];
        SimpleDateFormat msdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        for (int i = 5; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.MONTH, -i);
            months[5 - i] = msdf.format(cal.getTime());
        }
        List<MonthlySummary> summaries = recordDao.getRecentMonthsSummary(userId, months);
        List<BarChartView.BarData> bars = new ArrayList<>();
        for (int i = 0; i < months.length; i++) {
            String[] parts = months[i].split("-");
            String shortLabel = parts[0].substring(2) + "/" + parts[1];
            MonthlySummary s = summaries.get(i);
            bars.add(new BarChartView.BarData(shortLabel,
                    (float) s.getTotalIncome(), (float) s.getTotalExpense()));
        }
        barChartView.setData(bars);
    }
}
