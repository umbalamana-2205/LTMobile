package com.example.btl_tbdd;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "TodoList.db", null, 1);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTableNhomViec =
                "CREATE TABLE NHOMVIEC(" +
                        "MANHOM INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "TENNHOM TEXT NOT NULL UNIQUE, " +
                        "MOTA TEXT)";

        String createTableCongViec =
                "CREATE TABLE CONGVIEC(" +
                        "MACONGVIEC INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "MANHOM INTEGER NOT NULL, " +
                        "TENCONGVIEC TEXT NOT NULL, " +
                        "GHICHU TEXT, " +
                        "MUCDOUUTIEN INTEGER NOT NULL, " +
                        "TRANGTHAI INTEGER NOT NULL DEFAULT 0, " +
                        "FOREIGN KEY (MANHOM) REFERENCES NHOMVIEC(MANHOM))";

        String createTableThoiGian =
                "CREATE TABLE THOIGIAN(" +
                        "MACONGVIEC INTEGER PRIMARY KEY, " +
                        "NGAYBATDAU TEXT NOT NULL, " +
                        "NGAYKETTHUC TEXT NOT NULL, " +
                        "GIOBATDAU TEXT, " +
                        "GIOKETTHUC TEXT, " +
                        "FOREIGN KEY (MACONGVIEC) REFERENCES CONGVIEC(MACONGVIEC) ON DELETE CASCADE)";

        db.execSQL(createTableNhomViec);
        db.execSQL(createTableCongViec);
        db.execSQL(createTableThoiGian);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS THOIGIAN");
        db.execSQL("DROP TABLE IF EXISTS CONGVIEC");
        db.execSQL("DROP TABLE IF EXISTS NHOMVIEC");
        onCreate(db);
    }
}