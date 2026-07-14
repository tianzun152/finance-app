package com.example.financeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private TextView tvIncome, tvExpense, tvBalance, tvMonthLabel;
    private RecyclerView recyclerView;
    private RecordAdapter adapter;
    private RecordDao recordDao;
    private int userId;

    private MaterialCardView cardExpense, cardIncome;
    private View placeholderEmpty;

    private ActivityResultLauncher<Intent> addRecordLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recordDao = new RecordDao(requireContext());
        userId = PreferenceUtil.loadUserId(requireContext());

        addRecordLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == requireActivity().RESULT_OK) {
                        refresh();
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_dashboard, container, false);

        tvIncome = v.findViewById(R.id.tv_dash_income);
        tvExpense = v.findViewById(R.id.tv_dash_expense);
        tvBalance = v.findViewById(R.id.tv_dash_balance);
        tvMonthLabel = v.findViewById(R.id.tv_month_label);
        recyclerView = v.findViewById(R.id.recycler_recent);
        cardExpense = v.findViewById(R.id.card_quick_expense);
        cardIncome = v.findViewById(R.id.card_quick_income);
        placeholderEmpty = v.findViewById(R.id.placeholder_empty);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new RecordAdapter(new RecordAdapter.OnRecordActionListener() {
            @Override
            public void onEdit(Record record) {
                Intent intent = new Intent(getActivity(), AddRecordActivity.class);
                intent.putExtra("record_id", record.getId());
                addRecordLauncher.launch(intent);
            }

            @Override
            public void onDelete(Record record) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("删除记录")
                        .setMessage("确定删除这条记录吗？")
                        .setPositiveButton("删除", (d, w) -> {
                            recordDao.delete(record.getId());
                            refresh();
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        });
        recyclerView.setAdapter(adapter);

        cardExpense.setOnClickListener(v2 -> openAddRecord(0));
        cardIncome.setOnClickListener(v2 -> openAddRecord(1));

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
        tvMonthLabel.setText(month + " 财务概览");

        MonthlySummary summary = recordDao.getMonthlySummary(userId, month);
        tvIncome.setText(String.format("¥%.2f", summary.getTotalIncome()));
        tvExpense.setText(String.format("¥%.2f", summary.getTotalExpense()));
        double bal = summary.getBalance();
        if (bal >= 0) {
            tvBalance.setText(String.format("¥%.2f", bal));
            tvBalance.setTextColor(0xFF43A047);
        } else {
            tvBalance.setText(String.format("-¥%.2f", Math.abs(bal)));
            tvBalance.setTextColor(0xFFE53935);
        }

        List<Record> recent = recordDao.queryRecent(userId, 5);
        adapter.setRecords(recent);
        placeholderEmpty.setVisibility(recent.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openAddRecord(int type) {
        Intent intent = new Intent(getActivity(), AddRecordActivity.class);
        intent.putExtra("record_type", type);
        addRecordLauncher.launch(intent);
    }
}
