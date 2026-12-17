package com.example.btl_tbdd;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.database.sqlite.SQLiteException;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import java.util.ArrayList;
import java.util.Locale;

public class TaskActions implements TaskAdapter.Listener {
    private final Context context;
    private final Runnable reload;

    public TaskActions(Context context, Runnable reload) {
        this.context = context;
        this.reload = reload;
    }

    private void toast(String msg) { Toast.makeText(context, msg, Toast.LENGTH_SHORT).show(); }

    @Override
    public boolean onChecked(CongViec cv, boolean checked) {
        DatabaseManager db = new DatabaseManager(context);
        boolean ok = false;
        try {
            db.openToWrite();
            ok = db.capNhatTrangThai(cv.getMaCongViec(), checked ? 1 : 0);
        } catch (SQLiteException e) {
            toast("Không thể cập nhật trạng thái.");
        } finally { db.close(); }
        if (ok) {
            cv.setTrangThai(checked ? 1 : 0);
            reload.run();
        } else toast("Cập nhật không thành công.");
        return ok;
    }

    @Override
    public void onMore(CongViec cv, View anchor) {
        PopupMenu menu = new PopupMenu(context, anchor);
        menu.getMenu().add("Chi tiết");
        menu.getMenu().add("Sửa");
        menu.getMenu().add("Xóa");
        menu.setOnMenuItemClickListener(item -> {
            String action = item.getTitle().toString();
            if (action.equals("Chi tiết")) {
                String times = cv.getGioBatDau() == null ? "Cả ngày" :
                    cv.getGioBatDau() + " – " + cv.getGioKetThuc();
                new AlertDialog.Builder(context).setTitle(cv.getTenCongViec())
                    .setMessage("Nhóm: " + cv.getTenNhom() + "\nThời gian: " +
                        DateUtils.hienThi(cv.getNgayBatDau()) + " – " +
                        DateUtils.hienThi(cv.getNgayKetThuc()) + "\nGiờ: " + times +
                        "\nGhi chú: " + (cv.getGhiChu() == null ? "" : cv.getGhiChu()))
                    .setPositiveButton("Đóng", null).show();
            } else if (action.equals("Sửa")) showForm(cv, cv.getNgayBatDau());
            else new AlertDialog.Builder(context).setTitle("Xóa công việc?")
                .setMessage(cv.getTenCongViec()).setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d,w) -> {
                    DatabaseManager db = new DatabaseManager(context);
                    boolean ok = false;
                    try { db.openToWrite(); ok = db.xoaCongViec(cv.getMaCongViec()); }
                    catch (SQLiteException e) { toast("Không thể xóa công việc."); }
                    finally { db.close(); }
                    if (ok) reload.run(); else toast("Xóa không thành công.");
                }).show();
            return true;
        });
        menu.show();
    }

    public void showForm(CongViec old, String ngayMacDinh) {
        DatabaseManager db = new DatabaseManager(context);
        ArrayList<NhomViec> groups;
        try { db.openToRead(); groups = db.layDanhSach(); }
        catch (SQLiteException e) { toast("Không thể đọc nhóm việc."); return; }
        finally { db.close(); }

        if (groups.isEmpty()) { toast("Hãy tạo nhóm việc ở tab Nhóm việc trước."); return; }
        View form = LayoutInflater.from(context).inflate(R.layout.dialog_task, null);
        EditText name = form.findViewById(R.id.edtTaskName);
        EditText note = form.findViewById(R.id.edtTaskNote);
        Spinner group = form.findViewById(R.id.spTaskGroup);
        Spinner priority = form.findViewById(R.id.spPriority);
        TextView start = form.findViewById(R.id.btnStartDate);
        TextView end = form.findViewById(R.id.btnEndDate);
        TextView startTime = form.findViewById(R.id.btnStartTime);
        TextView endTime = form.findViewById(R.id.btnEndTime);
        String[] dates = {old == null ? ngayMacDinh : old.getNgayBatDau(),
            old == null ? ngayMacDinh : old.getNgayKetThuc()};
        String[] times = {old == null ? null : old.getGioBatDau(),
            old == null ? null : old.getGioKetThuc()};
        ArrayList<String> names = new ArrayList<>();
        int selected = 0;
        for (int i = 0; i < groups.size(); i++) {
            names.add(groups.get(i).getTenNhom());
            if (old != null && groups.get(i).getMaNhom() == old.getMaNhom()) selected = i;
        }
        ArrayAdapter<String> groupAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, names);
        groupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        group.setAdapter(groupAdapter);
        group.setSelection(selected);
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item,
            new String[]{"Thấp", "Vừa", "Cao"});
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        priority.setAdapter(priorityAdapter);
        priority.setSelection(old == null ? 1 : Math.max(0, Math.min(2, old.getMucDoUuTien() - 1)));
        if (old != null) { name.setText(old.getTenCongViec()); note.setText(old.getGhiChu()); }
        start.setText(DateUtils.hienThi(dates[0]));
        end.setText(DateUtils.hienThi(dates[1]));
        startTime.setText(times[0] == null ? "Chọn giờ" : times[0]);
        endTime.setText(times[1] == null ? "Chọn giờ" : times[1]);
        start.setOnClickListener(v -> pickDate(start, dates, 0));
        end.setOnClickListener(v -> pickDate(end, dates, 1));
        startTime.setOnClickListener(v -> pickTime(startTime, times, 0));
        endTime.setOnClickListener(v -> pickTime(endTime, times, 1));
        form.findViewById(R.id.btnClearTime).setOnClickListener(v -> {
            times[0] = times[1] = null;
            startTime.setText("Chọn giờ"); endTime.setText("Chọn giờ");
        });
        AlertDialog dialog = new AlertDialog.Builder(context)
            .setTitle(old == null ? "Thêm công việc" : "Sửa công việc")
            .setView(form).setNegativeButton("Hủy", null).setPositiveButton("Lưu", null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String title = name.getText().toString().trim();
            String memo = note.getText().toString().trim();
            if (title.isEmpty()) { name.setError("Nhập tên công việc"); return; }
            if (dates[0].compareTo(dates[1]) > 0) { toast("Ngày kết thúc phải từ ngày bắt đầu trở đi."); return; }
            if ((times[0] == null) != (times[1] == null)) { toast("Chọn đủ hai giờ hoặc bỏ cả hai."); return; }
            if (dates[0].equals(dates[1]) && times[0] != null && times[0].compareTo(times[1]) > 0) {
                toast("Giờ kết thúc không được trước giờ bắt đầu."); return;
            }
            int groupId = groups.get(group.getSelectedItemPosition()).getMaNhom();
            int p = priority.getSelectedItemPosition() + 1;
            boolean ok = false;
            try {
                db.openToWrite();
                if (old == null) ok = db.themCongViec(groupId, title, memo, p, dates[0], dates[1], times[0], times[1]);
                else ok = db.suaCongViec(old.getMaCongViec(), groupId, title, memo, p, dates[0], dates[1], times[0], times[1]);
            } catch (SQLiteException e) { toast("Dữ liệu không hợp lệ hoặc không thể lưu."); }
            finally { db.close(); }
            if (ok) { dialog.dismiss(); reload.run(); } else toast("Lưu không thành công.");
        });
    }

    private void pickDate(TextView view, String[] dates, int index) {
        String[] parts = dates[index].split("-");
        new DatePickerDialog(context, (picker,y,m,d) -> {
            dates[index] = DateUtils.dinhDang(y,m,d);
            view.setText(DateUtils.hienThi(dates[index]));
        }, Integer.parseInt(parts[0]), Integer.parseInt(parts[1])-1, Integer.parseInt(parts[2])).show();
    }

    private void pickTime(TextView view, String[] times, int index) {
        int h = times[index] == null ? 8 : Integer.parseInt(times[index].substring(0,2));
        int m = times[index] == null ? 0 : Integer.parseInt(times[index].substring(3,5));
        new TimePickerDialog(context, (picker,hour,minute) -> {
            times[index] = String.format(Locale.US,"%02d:%02d",hour,minute);
            view.setText(times[index]);
        }, h, m, true).show();
    }
}
