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

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class RecordListFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private RecordAdapter adapter;
    private RecordDao recordDao;
    private int userId;

    private ActivityResultLauncher<Intent> addEditLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recordDao = new RecordDao(requireContext());
        userId = PreferenceUtil.loadUserId(requireContext());

        addEditLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == requireActivity().RESULT_OK) refresh();
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_record_list, container, false);

        recyclerView = v.findViewById(R.id.recycler_view);
        tvEmpty = v.findViewById(R.id.tv_empty);
        FloatingActionButton fab = v.findViewById(R.id.fab_add);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Adapter with edit + delete callbacks
        adapter = new RecordAdapter(new RecordAdapter.OnRecordActionListener() {
            @Override
            public void onEdit(Record record) {
                Intent intent = new Intent(getActivity(), AddRecordActivity.class);
                intent.putExtra("record_id", record.getId());
                addEditLauncher.launch(intent);
            }

            @Override
            public void onDelete(Record record) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("删除记录")
                        .setMessage("确定要删除这条记录吗？\n" +
                                record.getCategory() + " ¥" + String.format("%.2f", record.getAmount()))
                        .setPositiveButton("删除", (d, w) -> {
                            recordDao.delete(record.getId());
                            refresh();
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        });

        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v2 -> {
            addEditLauncher.launch(new Intent(getActivity(), AddRecordActivity.class));
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Record> records = recordDao.queryAll(userId);
        adapter.setRecords(records);
        tvEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
