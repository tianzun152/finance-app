package com.example.financeapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserDao {

    private DatabaseHelper dbHelper;

    public UserDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // 注册用户
    public long register(String username, String password, String email) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 检查用户名是否已存在
        Cursor cursor = db.query(DatabaseHelper.TABLE_USER, null,
                DatabaseHelper.COL_USERNAME + "=?",
                new String[]{username}, null, null, null);
        if (cursor != null && cursor.getCount() > 0) {
            cursor.close();
            return -1; // 用户名已存在
        }
        if (cursor != null) cursor.close();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USERNAME, username);
        values.put(DatabaseHelper.COL_PASSWORD, hashPassword(password));
        values.put(DatabaseHelper.COL_EMAIL, email);
        values.put(DatabaseHelper.COL_CREATED_AT,
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));

        return db.insert(DatabaseHelper.TABLE_USER, null, values);
    }

    // 登录验证
    public int login(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(DatabaseHelper.TABLE_USER,
                    new String[]{DatabaseHelper.COL_USER_ID},
                    DatabaseHelper.COL_USERNAME + "=? AND " + DatabaseHelper.COL_PASSWORD + "=?",
                    new String[]{username, hashPassword(password)},
                    null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return -1;
    }

    // SHA-256 哈希密码
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }
}
