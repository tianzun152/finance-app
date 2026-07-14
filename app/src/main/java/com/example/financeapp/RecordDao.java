package com.example.financeapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class RecordDao {

    private DatabaseHelper dbHelper;

    public RecordDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // 插入一条记录
    public long insert(Record record) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_REC_USER_ID, record.getUserId());
        values.put(DatabaseHelper.COL_REC_TYPE, record.getType());
        values.put(DatabaseHelper.COL_REC_AMOUNT, record.getAmount());
        values.put(DatabaseHelper.COL_REC_CATEGORY, record.getCategory());
        values.put(DatabaseHelper.COL_REC_DATE, record.getDate());
        values.put(DatabaseHelper.COL_REC_NOTE, record.getNote());
        return db.insert(DatabaseHelper.TABLE_RECORD, null, values);
    }

    // 更新一条记录
    public int update(Record record) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_REC_TYPE, record.getType());
        values.put(DatabaseHelper.COL_REC_AMOUNT, record.getAmount());
        values.put(DatabaseHelper.COL_REC_CATEGORY, record.getCategory());
        values.put(DatabaseHelper.COL_REC_DATE, record.getDate());
        values.put(DatabaseHelper.COL_REC_NOTE, record.getNote());
        return db.update(DatabaseHelper.TABLE_RECORD, values,
                DatabaseHelper.COL_REC_ID + "=?",
                new String[]{String.valueOf(record.getId())});
    }

    // 按 ID 查询单条
    public Record queryById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(DatabaseHelper.TABLE_RECORD, null,
                    DatabaseHelper.COL_REC_ID + "=?",
                    new String[]{String.valueOf(id)},
                    null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return cursorToRecord(cursor);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    // 查询某用户的所有记录
    public List<Record> queryAll(int userId) {
        List<Record> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(DatabaseHelper.TABLE_RECORD, null,
                    DatabaseHelper.COL_REC_USER_ID + "=?",
                    new String[]{String.valueOf(userId)},
                    null, null, DatabaseHelper.COL_REC_DATE + " DESC, " +
                    DatabaseHelper.COL_REC_ID + " DESC");
            while (cursor.moveToNext()) {
                list.add(cursorToRecord(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    // 查询最近的 N 条
    public List<Record> queryRecent(int userId, int limit) {
        List<Record> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(DatabaseHelper.TABLE_RECORD, null,
                    DatabaseHelper.COL_REC_USER_ID + "=?",
                    new String[]{String.valueOf(userId)},
                    null, null, DatabaseHelper.COL_REC_DATE + " DESC",
                    String.valueOf(limit));
            while (cursor.moveToNext()) {
                list.add(cursorToRecord(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    // 按月份查询
    public List<Record> queryByMonth(int userId, String yearMonth) {
        List<Record> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(DatabaseHelper.TABLE_RECORD, null,
                    DatabaseHelper.COL_REC_USER_ID + "=? AND " +
                    DatabaseHelper.COL_REC_DATE + " LIKE ?",
                    new String[]{String.valueOf(userId), yearMonth + "%"},
                    null, null, DatabaseHelper.COL_REC_DATE + " DESC");
            while (cursor.moveToNext()) {
                list.add(cursorToRecord(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    // 按类型查询
    public List<Record> queryByType(int userId, int type) {
        List<Record> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(DatabaseHelper.TABLE_RECORD, null,
                    DatabaseHelper.COL_REC_USER_ID + "=? AND " +
                    DatabaseHelper.COL_REC_TYPE + "=?",
                    new String[]{String.valueOf(userId), String.valueOf(type)},
                    null, null, DatabaseHelper.COL_REC_DATE + " DESC");
            while (cursor.moveToNext()) {
                list.add(cursorToRecord(cursor));
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    // 删除记录
    public int delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_RECORD,
                DatabaseHelper.COL_REC_ID + "=?", new String[]{String.valueOf(id)});
    }

    // 按月汇总
    public MonthlySummary getMonthlySummary(int userId, String yearMonth) {
        MonthlySummary summary = new MonthlySummary(0, 0);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT " + DatabaseHelper.COL_REC_TYPE +
                    ", SUM(" + DatabaseHelper.COL_REC_AMOUNT + ") AS total " +
                    "FROM " + DatabaseHelper.TABLE_RECORD + " " +
                    "WHERE " + DatabaseHelper.COL_REC_USER_ID + "=? AND " +
                    DatabaseHelper.COL_REC_DATE + " LIKE ? " +
                    "GROUP BY " + DatabaseHelper.COL_REC_TYPE,
                    new String[]{String.valueOf(userId), yearMonth + "%"});
            while (cursor.moveToNext()) {
                int type = cursor.getInt(0);
                double total = cursor.getDouble(1);
                if (type == 0) summary.setTotalExpense(total);
                else if (type == 1) summary.setTotalIncome(total);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return summary;
    }

    // 获取最近6个月的月度汇总
    public List<MonthlySummary> getRecentMonthsSummary(int userId, String[] months) {
        List<MonthlySummary> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        for (String month : months) {
            MonthlySummary ms = new MonthlySummary(0, 0);
            Cursor cursor = null;
            try {
                cursor = db.rawQuery(
                        "SELECT " + DatabaseHelper.COL_REC_TYPE +
                        ", SUM(" + DatabaseHelper.COL_REC_AMOUNT + ") AS total " +
                        "FROM " + DatabaseHelper.TABLE_RECORD + " " +
                        "WHERE " + DatabaseHelper.COL_REC_USER_ID + "=? AND " +
                        DatabaseHelper.COL_REC_DATE + " LIKE ? " +
                        "GROUP BY " + DatabaseHelper.COL_REC_TYPE,
                        new String[]{String.valueOf(userId), month + "%"});
                while (cursor.moveToNext()) {
                    int type = cursor.getInt(0);
                    double total = cursor.getDouble(1);
                    if (type == 0) ms.setTotalExpense(total);
                    else if (type == 1) ms.setTotalIncome(total);
                }
            } finally {
                if (cursor != null) cursor.close();
            }
            list.add(ms);
        }
        return list;
    }

    private Record cursorToRecord(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REC_ID));
        int userId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REC_USER_ID));
        int type = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REC_TYPE));
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REC_AMOUNT));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REC_CATEGORY));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REC_DATE));
        String note = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REC_NOTE));
        return new Record(id, userId, type, amount, category, date, note);
    }
}
