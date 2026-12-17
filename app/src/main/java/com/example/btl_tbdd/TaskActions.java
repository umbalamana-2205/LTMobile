package com.example.btl_tbdd;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.database.sqlite.SQLiteException;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import java.util.ArrayList;
import java.util.Locale;

public class TaskActions implements TaskAdapter.Listener {
    private Context context;
    private Runnable reload;

    public TaskActions(Context context, Runnable reload) {
        this.context = context;
        this.reload = reload;
    }

    private void toast(String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onChecked(CongViec cv, boolean checked) {
        DatabaseManager db = new DatabaseManager(context);
        int trangThai = 0;
        if (checked) trangThai = 1;
        boolean ok = false;
        try {
            db.openToWrite();
            ok = db.capNhatTrangThai(cv.getMaCongViec(), trangThai);
        } catch (SQLiteException e) {
            toast("Không thể cập nhật trạng thái.");
        } finally {
            db.close();
        }
        if (ok) {
            cv.setTrangThai(trangThai);
            reload.run();
        } else {
            toast("Cập nhật không thành công.");
        }
        return ok;
    }

    @Override
    public void onMore(CongViec cv, View anchor) {
        PopupMenu menu = new PopupMenu(context, anchor);
        menu.getMenu().add(0, 1, 0, "Chi tiết");
        menu.getMenu().add(0, 2, 1, "Sửa");
        menu.getMenu().add(0, 3, 2, "Xóa");
        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == 1) showDetail(cv);
                else if (item.getItemId() == 2) showForm(cv, cv.getNgayBatDau());
                else confirmDelete(cv);
                return true;
            }
        });
        menu.show();
    }

    private void showDetail(CongViec cv) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_task_detail, null);
        TextView group = view.findViewById(R.id.tvDetailGroup);
        TextView priority = view.findViewById(R.id.tvDetailPriority);
        TextView date = view.findViewById(R.id.tvDetailDate);
        TextView time = view.findViewById(R.id.tvDetailTime);
        TextView status = view.findViewById(R.id.tvDetailStatus);
        TextView note = view.findViewById(R.id.tvDetailNote);

        group.setText(cv.getTenNhom());
        if (cv.getMucDoUuTien() == 3) {
            priority.setText("Ưu tiên cao");
            priority.setTextColor(Color.parseColor("#B64545"));
        } else if (cv.getMucDoUuTien() == 2) {
            priority.setText("Ưu tiên vừa");
            priority.setTextColor(Color.parseColor("#B08020"));
        } else {
            priority.setText("Ưu tiên thấp");
            priority.setTextColor(Color.parseColor("#247D74"));
        }

        String ngay = DateUtils.hienThi(cv.getNgayBatDau());
        if (!cv.getNgayBatDau().equals(cv.getNgayKetThuc())) {
            ngay += " – " + DateUtils.hienThi(cv.getNgayKetThuc());
        }
        date.setText(ngay);
        if (cv.getGioBatDau() == null || cv.getGioKetThuc() == null) {
            time.setText("Cả ngày");
        } else {
            time.setText(cv.getGioBatDau() + " – " + cv.getGioKetThuc());
        }
        if (cv.getTrangThai() == 1) status.setText("Đã hoàn thành");
        else status.setText("Chưa hoàn thành");
        if (cv.getGhiChu() == null || cv.getGhiChu().trim().isEmpty()) {
            note.setText("Không có ghi chú");
        } else {
            note.setText(cv.getGhiChu());
        }
        new AlertDialog.Builder(context).setTitle(cv.getTenCongViec())
            .setView(view).setPositiveButton("Đóng", null).show();
    }

    private void confirmDelete(CongViec cv) {
        new AlertDialog.Builder(context).setTitle("Xóa công việc?")
            .setMessage(cv.getTenCongViec()).setNegativeButton("Hủy", null)
            .setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    deleteTask(cv);
                }
            }).show();
    }

    private void deleteTask(CongViec cv) {
        DatabaseManager db = new DatabaseManager(context);
        boolean ok = false;
        try {
            db.openToWrite();
            ok = db.xoaCongViec(cv.getMaCongViec());
        } catch (SQLiteException e) {
            toast("Không thể xóa công việc.");
        } finally {
            db.close();
        }
        if (ok) reload.run();
        else toast("Xóa không thành công.");
    }

    public void showForm(CongViec old, String ngayMacDinh) {
        DatabaseManager db = new DatabaseManager(context);
        ArrayList<NhomViec> groups;
        try {
            db.openToRead();
            groups = db.layDanhSach();
        } catch (SQLiteException e) {
            toast("Không thể đọc nhóm việc.");
            return;
        } finally {
            db.close();
        }
        if (groups.isEmpty()) {
            toast("Hãy tạo nhóm việc ở tab Nhóm việc trước.");
            return;
        }

        TaskForm form = new TaskForm(old, ngayMacDinh, groups);
        form.show();
    }

    private class TaskForm {
        private CongViec old;
        private ArrayList<NhomViec> groups;
        private View view;
        private EditText name, note;
        private Spinner group;
        private RadioGroup priority;
        private TextView start, end, startTime, endTime;
        private CheckBox allDay;
        private String ngayBatDau, ngayKetThuc, gioBatDau, gioKetThuc;
        private AlertDialog dialog;

        public TaskForm(CongViec old, String ngayMacDinh, ArrayList<NhomViec> groups) {
            this.old = old;
            this.groups = groups;
            ngayBatDau = ngayMacDinh;
            ngayKetThuc = ngayMacDinh;
            if (old != null) {
                ngayBatDau = old.getNgayBatDau();
                ngayKetThuc = old.getNgayKetThuc();
                gioBatDau = old.getGioBatDau();
                gioKetThuc = old.getGioKetThuc();
            }
        }

        public void show() {
            view = LayoutInflater.from(context).inflate(R.layout.dialog_task, null);
            findViews();
            loadData();
            addEvents();
            String title = "Thêm công việc";
            if (old != null) title = "Sửa công việc";
            dialog = new AlertDialog.Builder(context).setTitle(title).setView(view)
                .setNegativeButton("Hủy", null).setPositiveButton("Lưu", null).create();
            dialog.show();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    save();
                }
            });
        }

        private void findViews() {
            name = view.findViewById(R.id.edtTaskName);
            note = view.findViewById(R.id.edtTaskNote);
            group = view.findViewById(R.id.spTaskGroup);
            priority = view.findViewById(R.id.rgPriority);
            start = view.findViewById(R.id.btnStartDate);
            end = view.findViewById(R.id.btnEndDate);
            startTime = view.findViewById(R.id.btnStartTime);
            endTime = view.findViewById(R.id.btnEndTime);
            allDay = view.findViewById(R.id.chkAllDay);
        }

        private void loadData() {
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
            priority.check(R.id.rbMedium);
            if (old != null) {
                name.setText(old.getTenCongViec());
                note.setText(old.getGhiChu());
                if (old.getMucDoUuTien() == 1) priority.check(R.id.rbLow);
                else if (old.getMucDoUuTien() == 3) priority.check(R.id.rbHigh);
            }
            start.setText(DateUtils.hienThi(ngayBatDau));
            end.setText(DateUtils.hienThi(ngayKetThuc));
            allDay.setChecked(gioBatDau == null && gioKetThuc == null);
            updateTimes();
        }

        private void addEvents() {
            start.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { pickDate(true); }
            });
            end.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { pickDate(false); }
            });
            startTime.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { pickTime(true); }
            });
            endTime.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { pickTime(false); }
            });
            allDay.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean checked) {
                    if (checked) {
                        gioBatDau = null;
                        gioKetThuc = null;
                    }
                    updateTimes();
                }
            });
        }

        private void updateTimes() {
            if (gioBatDau == null) startTime.setText("Chọn giờ");
            else startTime.setText(gioBatDau);
            if (gioKetThuc == null) endTime.setText("Chọn giờ");
            else endTime.setText(gioKetThuc);
            boolean enabled = !allDay.isChecked();
            startTime.setEnabled(enabled);
            endTime.setEnabled(enabled);
            if (enabled) {
                startTime.setAlpha(1f);
                endTime.setAlpha(1f);
            } else {
                startTime.setAlpha(0.5f);
                endTime.setAlpha(0.5f);
            }
        }

        private void pickDate(boolean isStart) {
            String date = ngayKetThuc;
            if (isStart) date = ngayBatDau;
            String[] parts = date.split("-");
            DatePickerDialog picker = new DatePickerDialog(context, new DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(android.widget.DatePicker view, int year, int month, int day) {
                    String value = DateUtils.dinhDang(year, month, day);
                    if (isStart) {
                        ngayBatDau = value;
                        start.setText(DateUtils.hienThi(value));
                        if (ngayBatDau.compareTo(ngayKetThuc) > 0) {
                            ngayKetThuc = ngayBatDau;
                            end.setText(DateUtils.hienThi(ngayKetThuc));
                        }
                    } else {
                        ngayKetThuc = value;
                        end.setText(DateUtils.hienThi(value));
                    }
                }
            }, Integer.parseInt(parts[0]), Integer.parseInt(parts[1])-1, Integer.parseInt(parts[2]));
            picker.show();
        }

        private void pickTime(boolean isStart) {
            String time = gioKetThuc;
            if (isStart) time = gioBatDau;
            int h = 8;
            int m = 0;
            if (time != null) {
                h = Integer.parseInt(time.substring(0, 2));
                m = Integer.parseInt(time.substring(3, 5));
            }
            TimePickerDialog picker = new TimePickerDialog(context, new TimePickerDialog.OnTimeSetListener() {
                @Override
                public void onTimeSet(android.widget.TimePicker view, int hour, int minute) {
                    String value = String.format(Locale.US, "%02d:%02d", hour, minute);
                    if (isStart) gioBatDau = value;
                    else gioKetThuc = value;
                    updateTimes();
                }
            }, h, m, true);
            picker.show();
        }

        private void save() {
            String title = name.getText().toString().trim();
            String memo = note.getText().toString().trim();
            if (title.isEmpty()) {
                name.setError("Nhập tên công việc");
                return;
            }
            if (ngayBatDau.compareTo(ngayKetThuc) > 0) {
                toast("Ngày kết thúc phải từ ngày bắt đầu trở đi.");
                return;
            }
            if (!allDay.isChecked() && (gioBatDau == null || gioKetThuc == null)) {
                toast("Chọn đủ hai giờ hoặc chọn Cả ngày.");
                return;
            }
            if (ngayBatDau.equals(ngayKetThuc) && gioBatDau != null && gioKetThuc != null
                && gioBatDau.compareTo(gioKetThuc) > 0) {
                toast("Giờ kết thúc không được trước giờ bắt đầu.");
                return;
            }
            int groupId = groups.get(group.getSelectedItemPosition()).getMaNhom();
            int p = 2;
            if (priority.getCheckedRadioButtonId() == R.id.rbLow) p = 1;
            else if (priority.getCheckedRadioButtonId() == R.id.rbHigh) p = 3;
            DatabaseManager db = new DatabaseManager(context);
            boolean ok = false;
            try {
                db.openToWrite();
                if (old == null) {
                    ok = db.themCongViec(groupId, title, memo, p, ngayBatDau, ngayKetThuc, gioBatDau, gioKetThuc);
                } else {
                    ok = db.suaCongViec(old.getMaCongViec(), groupId, title, memo, p, ngayBatDau, ngayKetThuc, gioBatDau, gioKetThuc);
                }
            } catch (SQLiteException e) {
                toast("Dữ liệu không hợp lệ hoặc không thể lưu.");
            } finally {
                db.close();
            }
            if (ok) {
                dialog.dismiss();
                reload.run();
            } else {
                toast("Lưu không thành công.");
            }
        }
    }
}
