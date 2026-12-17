package com.example.btl_tbdd;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;

import java.util.ArrayList;

public class DatabaseManager {
    private DatabaseHelper helper;
    private SQLiteDatabase database;
    public DatabaseManager(Context context){
        helper = new DatabaseHelper(context);
    }

    public void openToWrite(){
        database = helper.getWritableDatabase();
    }
     public void openToRead(){
        database = helper.getReadableDatabase();
     }
     public void close(){
        if (database != null && database.isOpen()) database.close();
     }
     public boolean themNhom(String tenNhom, String moTa){
         ContentValues content = new ContentValues();
         content.put("TENNHOM", tenNhom);
         content.put("MOTA", moTa);
         long result = database.insert("NHOMVIEC", null, content);
         return result != -1;
     }

     public boolean suaNhom (int maNhom, String tenNhom, String moTa){
        ContentValues content = new ContentValues();
         content.put("TENNHOM", tenNhom);
         content.put("MOTA", moTa);
         try {
             return database.update("NHOMVIEC", content, "MANHOM=?", new String[]{Integer.toString(maNhom)}) > 0;
         } catch (SQLiteConstraintException e) { return false; }
     }

     public boolean xoaNhom(int maNhom){
        try {
            return database.delete("NHOMVIEC", "MANHOM=?", new String[]{Integer.toString(maNhom)}) > 0;
        } catch (SQLiteConstraintException e) { return false; }
     }

     public ArrayList<NhomViec> layDanhSach(){
         ArrayList<NhomViec> dsNhom = new ArrayList<>();
         Cursor cursor = database.rawQuery("SELECT * FROM NHOMVIEC", null);
         if (cursor.moveToFirst()){
             do {
                 int maNhom = cursor.getInt(0);
                 String tenNhom = cursor.getString(1);
                 String moTa = cursor.getString(2);
                 NhomViec nhom = new NhomViec(maNhom, tenNhom, moTa);
                 dsNhom.add(nhom);
             }
             while(cursor.moveToNext());
         }
         cursor.close();
         return  dsNhom;
     }

     public boolean themCongViec(int maNhom, String tenCongViec, String ghiChu, int mucDoUuTien,
                                 String ngayBatDau, String ngayKetThuc, String gioBatDau, String gioKetThuc){
            database.beginTransaction();
            try{
                ContentValues congViec = new ContentValues();
                congViec.put("MANHOM", maNhom);
                congViec.put("TENCONGVIEC", tenCongViec);
                congViec.put("GHICHU", ghiChu);
                congViec.put("MUCDOUUTIEN", mucDoUuTien);
                long maCongViec = database.insert("CONGVIEC", null, congViec);
                if (maCongViec == -1){
                    return false;
                }
                ContentValues thoiGian = new ContentValues();
                thoiGian.put("MACONGVIEC", maCongViec);
                thoiGian.put("NGAYBATDAU", ngayBatDau);
                thoiGian.put("NGAYKETTHUC", ngayKetThuc);
                thoiGian.put("GIOBATDAU", gioBatDau);
                thoiGian.put("GIOKETTHUC", gioKetThuc);
                long result = database.insert("THOIGIAN", null, thoiGian);
                if (result == -1) return false;
                database.setTransactionSuccessful();
                return true;
            }
            finally {
                database.endTransaction();
            }
     }
     public boolean suaCongViec(int maCongViec, int maNhom, String tenCongViec, String ghiChu, int mucDoUuTien,
                                String ngayBatDau, String ngayKetThuc, String gioBatDau, String gioKetThuc){
        database.beginTransaction();
        try{
            ContentValues congViec = new ContentValues();
            congViec.put("MANHOM", maNhom);
            congViec.put("TENCONGVIEC", tenCongViec);
            congViec.put("GHICHU", ghiChu);
            congViec.put("MUCDOUUTIEN", mucDoUuTien);
            int result = database.update("CONGVIEC", congViec, "MACONGVIEC=?", new String[] {Integer.toString(maCongViec)});
            if (result <= 0){
                return false;
            }
            ContentValues thoiGian = new ContentValues();
            thoiGian.put("NGAYBATDAU", ngayBatDau);
            thoiGian.put("NGAYKETTHUC", ngayKetThuc);
            thoiGian.put("GIOBATDAU", gioBatDau);
            thoiGian.put("GIOKETTHUC", gioKetThuc);
            int updateTime = database.update("THOIGIAN", thoiGian, "MACONGVIEC=?", new String[] {Integer.toString(maCongViec)});
            if (updateTime <= 0) return false;
            database.setTransactionSuccessful();
            return true;
        }
        finally {
            database.endTransaction();
        }
    }

    public boolean xoaCongViec(int maCongViec){
            int result = database.delete("CONGVIEC", "MACONGVIEC=?", new String[]{Integer.toString(maCongViec)});
            return result > 0;
    }
    public boolean capNhatTrangThai(int maCongViec, int trangThai){
        if (trangThai != 0 && trangThai != 1) return false;
        ContentValues content = new ContentValues();
        content.put("TRANGTHAI", trangThai);
        int result = database.update("CONGVIEC", content, "MACONGVIEC=?", new String[]{Integer.toString(maCongViec)});
        return result > 0;
    }

    public ArrayList<CongViec> layDanhSachCongViec(String ngay) {
        return docCongViec("WHERE THOIGIAN.NGAYBATDAU <= ? AND THOIGIAN.NGAYKETTHUC >= ?", new String[]{ngay, ngay});
    }

    public ArrayList<CongViec> layCongViecTheoNhom(int maNhom) {
        return docCongViec("WHERE CONGVIEC.MANHOM=?", new String[]{Integer.toString(maNhom)});
    }

    private ArrayList<CongViec> docCongViec(String dieuKien, String[] args) {
        ArrayList<CongViec> dsCongViec = new ArrayList<>();

        String sql = "SELECT CONGVIEC.*, NHOMVIEC.TENNHOM, " +
                "THOIGIAN.NGAYBATDAU, THOIGIAN.NGAYKETTHUC, " +
                "THOIGIAN.GIOBATDAU, THOIGIAN.GIOKETTHUC " +
                "FROM CONGVIEC " +
                "INNER JOIN THOIGIAN ON CONGVIEC.MACONGVIEC = THOIGIAN.MACONGVIEC " +
                "INNER JOIN NHOMVIEC ON CONGVIEC.MANHOM = NHOMVIEC.MANHOM " +
                dieuKien + " ORDER BY THOIGIAN.NGAYBATDAU, THOIGIAN.GIOBATDAU, CONGVIEC.MACONGVIEC";

        Cursor cursor = database.rawQuery(sql, args);

        if (cursor.moveToFirst()) {
            do {
                int maCongViec = cursor.getInt(0);
                int maNhom = cursor.getInt(1);
                String tenCongViec = cursor.getString(2);
                String ghiChu = cursor.getString(3);
                int mucDoUuTien = cursor.getInt(4);
                int trangThai = cursor.getInt(5);
                String tenNhom = cursor.getString(6);
                String ngayBatDau = cursor.getString(7);
                String ngayKetThuc = cursor.getString(8);
                String gioBatDau = cursor.getString(9);
                String gioKetThuc = cursor.getString(10);

                CongViec congViec = new CongViec(
                        maCongViec, maNhom, tenCongViec,
                        tenNhom, ghiChu, mucDoUuTien,
                        trangThai, ngayBatDau, ngayKetThuc,
                        gioBatDau, gioKetThuc
                );

                dsCongViec.add(congViec);

            } while (cursor.moveToNext());
        }

        cursor.close();
        return dsCongViec;
    }

    // Chỉ nạp khi CSDL chưa có nhóm; không ghi đè dữ liệu người dùng.
    public boolean napDuLieuMau() {
        database.beginTransaction();
        try {
            if (!layDanhSach().isEmpty()) return false;
            String[] groups = {"Học tập", "Cá nhân", "Công việc"};
            long[] ids = new long[3];
            for (int i = 0; i < groups.length; i++) {
                ContentValues g = new ContentValues();
                g.put("TENNHOM", groups[i]);
                g.put("MOTA", "Nhóm dữ liệu mẫu");
                ids[i] = database.insert("NHOMVIEC", null, g);
                if (ids[i] == -1) return false;
            }
            String[] titles = {"Ôn Java", "Làm bài Android", "Đọc tài liệu SQLite", "Mua đồ", "Gửi báo cáo",
                    "Ôn bài cũ", "Dọn bàn học", "Học trên lớp", "Nộp bài tập", "Tập thể dục", "Họp nhóm", "Làm đồ án"};
            int[] starts = {0,0,0,0,0,-2,-1,1,2,3,4,-1};
            int[] ends = {0,0,0,0,0,-2,-1,1,2,3,4,2};
            int[] groupIndex = {0,0,0,1,2,0,1,0,0,1,2,0};
            for (int i = 0; i < titles.length; i++) {
                ContentValues cv = new ContentValues();
                cv.put("MANHOM", ids[groupIndex[i]]);
                cv.put("TENCONGVIEC", titles[i]);
                cv.put("GHICHU", "Dữ liệu mẫu");
                cv.put("MUCDOUUTIEN", i % 3 + 1);
                cv.put("TRANGTHAI", i == 0 || i == 5 ? 1 : 0);
                long id = database.insert("CONGVIEC", null, cv);
                if (id == -1) return false;
                ContentValues tg = new ContentValues();
                tg.put("MACONGVIEC", id);
                tg.put("NGAYBATDAU", DateUtils.ngayCachHomNay(starts[i]));
                tg.put("NGAYKETTHUC", DateUtils.ngayCachHomNay(ends[i]));
                if (i == 7) { tg.put("GIOBATDAU", "07:00"); tg.put("GIOKETTHUC", "09:00"); }
                if (database.insert("THOIGIAN", null, tg) == -1) return false;
            }
            database.setTransactionSuccessful();
            return true;
        } finally {
            database.endTransaction();
        }
    }
}
