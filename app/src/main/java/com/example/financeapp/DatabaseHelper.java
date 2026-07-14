package com.example.financeapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "finance.db";
    private static final int DB_VERSION = 1;

    // ---- Users table ----
    public static final String TABLE_USER = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_EMAIL = "email";
    public static final String COL_CREATED_AT = "created_at";

    private static final String CREATE_TABLE_USER =
            "CREATE TABLE " + TABLE_USER + " (" +
                    COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                    COL_PASSWORD + " TEXT NOT NULL, " +
                    COL_EMAIL + " TEXT, " +
                    COL_CREATED_AT + " TEXT NOT NULL" +
                    ")";

    // ---- Record table ----
    public static final String TABLE_RECORD = "record";
    public static final String COL_REC_ID = "_id";
    public static final String COL_REC_USER_ID = "user_id";
    public static final String COL_REC_TYPE = "type";
    public static final String COL_REC_AMOUNT = "amount";
    public static final String COL_REC_CATEGORY = "category";
    public static final String COL_REC_DATE = "date";
    public static final String COL_REC_NOTE = "note";

    private static final String CREATE_TABLE_RECORD =
            "CREATE TABLE " + TABLE_RECORD + " (" +
                    COL_REC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_REC_USER_ID + " INTEGER NOT NULL, " +
                    COL_REC_TYPE + " INTEGER NOT NULL, " +
                    COL_REC_AMOUNT + " REAL NOT NULL, " +
                    COL_REC_CATEGORY + " TEXT NOT NULL, " +
                    COL_REC_DATE + " TEXT NOT NULL, " +
                    COL_REC_NOTE + " TEXT, " +
                    "FOREIGN KEY(" + COL_REC_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COL_USER_ID + ")" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USER);
        db.execSQL(CREATE_TABLE_RECORD);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORD);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }
}
