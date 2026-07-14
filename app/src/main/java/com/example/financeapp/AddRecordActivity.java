package com.example.financeapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class AddRecordActivity extends AppCompatActivity {

    private AppCompatButton btnExpense, btnIncome;
    private TextInputEditText editAmount;
    private TextView tvCategory, tvDate;
    private TextInputEditText editNote;
    private Button btnSave;
    private Toolbar toolbar;

    private int selectedType = 0;
    private String selectedCategory;
    private String selectedDate;

    private RecordDao recordDao;
    private int userId;
    private int editRecordId = -1; // -1 = 新增模式, >= 0 = 编辑模式

    private static final String[] EXPENSE_CATS = {"餐饮", "交通", "购物", "娱乐", "医疗", "教育", "居家", "其他"};
    private static final String[] INCOME_CATS = {"工资", "兼职", "理财", "红包", "其他"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_record);

        recordDao = new RecordDao(this);
        userId = PreferenceUtil.loadUserId(this);

        if (userId == -1) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Toolbar
        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        btnExpense = findViewById(R.id.btn_type_expense);
        btnIncome = findViewById(R.id.btn_type_income);
        editAmount = findViewById(R.id.edit_amount);
        tvCategory = findViewById(R.id.tv_category);
        tvDate = findViewById(R.id.tv_date);
        editNote = findViewById(R.id.edit_note);
        btnSave = findViewById(R.id.btn_save);

        // 检查是否为编辑模式
        editRecordId = getIntent().getIntExtra("record_id", -1);
        if (editRecordId != -1) {
            toolbar.setTitle("编辑记录");
            loadRecordForEdit(editRecordId);
        } else {
            // 从快捷按钮传入的类型
            selectedType = getIntent().getIntExtra("record_type", 0);
            // 默认日期 = 今天
            Calendar c = Calendar.getInstance();
            selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
            tvDate.setText(selectedDate);
            updateTypeButtons();
        }

        btnExpense.setOnClickListener(v -> { selectedType = 0; updateTypeButtons(); });
        btnIncome.setOnClickListener(v -> { selectedType = 1; updateTypeButtons(); });

        findViewById(R.id.card_category).setOnClickListener(v -> showCategoryPicker());
        findViewById(R.id.card_date).setOnClickListener(v -> showDatePicker());

        // 键盘 IME 优化：金额输入后回车跳到备注
        editAmount.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                editNote.requestFocus();
                return true;
            }
            return false;
        });

        // 备注栏回车直接保存
        editNote.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                saveRecord();
                return true;
            }
            return false;
        });

        btnSave.setOnClickListener(v -> saveRecord());

        // 自动弹出金额键盘
        if (editRecordId == -1) {
            editAmount.requestFocus();
            editAmount.postDelayed(() -> {
                android.view.inputmethod.InputMethodManager imm =
                        (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                imm.showSoftInput(editAmount, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            }, 200);
        }
    }

    private void loadRecordForEdit(int id) {
        Record r = recordDao.queryById(id);
        if (r == null) { finish(); return; }

        selectedType = r.getType();
        selectedCategory = r.getCategory();
        selectedDate = r.getDate();

        editAmount.setText(String.valueOf((int) r.getAmount()));
        tvCategory.setText(selectedCategory);
        tvDate.setText(selectedDate);
        if (r.getNote() != null && !r.getNote().isEmpty()) {
            editNote.setText(r.getNote());
        }

        updateTypeButtons();
    }

    private void updateTypeButtons() {
        if (selectedType == 0) {
            btnExpense.setBackgroundTintList(ColorStateList.valueOf(0xFFE53935));
            btnExpense.setTextColor(0xFFFFFFFF);
            btnIncome.setBackgroundTintList(ColorStateList.valueOf(0xFFF5F5F5));
            btnIncome.setTextColor(0xFF757575);
        } else {
            btnIncome.setBackgroundTintList(ColorStateList.valueOf(0xFF43A047));
            btnIncome.setTextColor(0xFFFFFFFF);
            btnExpense.setBackgroundTintList(ColorStateList.valueOf(0xFFF5F5F5));
            btnExpense.setTextColor(0xFF757575);
        }
    }

    private void showCategoryPicker() {
        String[] cats = (selectedType == 1) ? INCOME_CATS : EXPENSE_CATS;
        new AlertDialog.Builder(this)
                .setTitle("选择分类")
                .setItems(cats, (dialog, which) -> {
                    selectedCategory = cats[which];
                    tvCategory.setText(selectedCategory);
                }).show();
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        if (selectedDate != null) {
            try {
                String[] parts = selectedDate.split("-");
                c.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1,
                        Integer.parseInt(parts[2]));
            } catch (Exception ignored) {}
        }
        new DatePickerDialog(this, (v, y, m, d) -> {
            selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d);
            tvDate.setText(selectedDate);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveRecord() {
        String amtStr = editAmount.getText().toString().trim();
        if (amtStr.isEmpty()) {
            editAmount.setError("请输入金额");
            editAmount.requestFocus();
            return;
        }

        double amt;
        try { amt = Double.parseDouble(amtStr); }
        catch (NumberFormatException e) {
            editAmount.setError("金额格式不正确");
            editAmount.requestFocus();
            return;
        }
        if (amt <= 0) {
            editAmount.setError("金额必须大于0");
            editAmount.requestFocus();
            return;
        }
        if (selectedCategory == null) {
            Toast.makeText(this, "请选择分类", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedDate == null) {
            Toast.makeText(this, "请选择日期", Toast.LENGTH_SHORT).show();
            return;
        }

        String note = editNote.getText().toString().trim();

        if (editRecordId != -1) {
            // 编辑模式
            Record r = new Record(editRecordId, userId, selectedType, amt, selectedCategory, selectedDate, note);
            int result = recordDao.update(r);
            if (result > 0) {
                Toast.makeText(this, "修改成功", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK, new Intent());
                finish();
            } else {
                Toast.makeText(this, "修改失败", Toast.LENGTH_SHORT).show();
            }
        } else {
            // 新增模式
            Record r = new Record(userId, selectedType, amt, selectedCategory, selectedDate, note);
            long result = recordDao.insert(r);
            if (result != -1) {
                Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK, new Intent());
                finish();
            } else {
                Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
