package com.example.btl_tbdd;

import android.content.Context;
import android.content.ContextWrapper;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import java.util.ArrayList;

@RunWith(AndroidJUnit4.class)
public class DatabaseManagerTest {
    @Test public void crudAndRollback() {
        Context original = InstrumentationRegistry.getInstrumentation().getTargetContext();
        // Mỗi test dùng file riêng, không đụng dữ liệu thật.
        String testName = "TodoList-test-" + System.nanoTime() + ".db";
        Context ctx = new ContextWrapper(original) {
            @Override public SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory) {
                return super.openOrCreateDatabase(testName,mode,factory);
            }
            @Override public SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory, android.database.DatabaseErrorHandler handler) {
                return super.openOrCreateDatabase(testName,mode,factory,handler);
            }
            @Override public java.io.File getDatabasePath(String name) { return super.getDatabasePath(testName); }
        };
        DatabaseManager db = new DatabaseManager(ctx);
        try {
            db.openToWrite();
            assertTrue(db.themNhom("Test",""));
            int id = db.layDanhSach().get(0).getMaNhom();
            assertFalse(db.themCongViec(id,"Rollback","",1,null,"2026-12-17",null,null));
            assertTrue(db.layCongViecTheoNhom(id).isEmpty());
            assertTrue(db.themCongViec(id,"Test task","",2,"2026-12-16","2026-12-18",null,null));
            ArrayList<CongViec> list = db.layDanhSachCongViec("2026-12-17");
            assertEquals(1,list.size());
            assertTrue(db.layDanhSachCongViec("2026-12-19").isEmpty());
            int task = list.get(0).getMaCongViec();
            assertTrue(db.capNhatTrangThai(task,1));
            assertEquals(1,db.layCongViecTheoNhom(id).get(0).getTrangThai());
            assertFalse(db.xoaNhom(id));
            assertTrue(db.suaCongViec(task,id,"Updated","",3,"2026-12-20","2026-12-20",null,null));
            assertTrue(db.layDanhSachCongViec("2026-12-17").isEmpty());
            assertEquals(1,db.layDanhSachCongViec("2026-12-20").size());
            assertTrue(db.xoaCongViec(task));
            assertTrue(db.xoaNhom(id));
        } finally {
            db.close();
            original.deleteDatabase(testName);
        }
    }
}
