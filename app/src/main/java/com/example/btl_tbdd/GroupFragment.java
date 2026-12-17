package com.example.btl_tbdd;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.database.sqlite.SQLiteException;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class GroupFragment extends Fragment {
    private ArrayList<NhomViec> groups = new ArrayList<>();
    private ListView lvGroup;
    private TextView tvSelected, tvEmpty;
    private Button btnEdit, btnDelete, btnSample;
    private TaskAdapter adapter;
    private NhomViec selected;

    public GroupFragment() { super(R.layout.fragment_group); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view,state);
        lvGroup = view.findViewById(R.id.lvGroup);
        tvSelected = view.findViewById(R.id.tvSelectedGroup);
        tvEmpty = view.findViewById(R.id.tvEmptyGroup);
        btnEdit = view.findViewById(R.id.btnEditGroup);
        btnDelete = view.findViewById(R.id.btnDeleteGroup);
        btnSample = view.findViewById(R.id.btnSample);
        RecyclerView rv = view.findViewById(R.id.rvGroupTasks);
        adapter = new TaskAdapter(new ArrayList<>());
        adapter.setListener(new TaskActions(requireContext(), this::reload));
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        view.findViewById(R.id.btnAddGroup).setOnClickListener(v -> showForm(null));
        btnEdit.setOnClickListener(v -> { if (selected != null) showForm(selected); });
        btnDelete.setOnClickListener(v -> { if (selected != null) confirmDelete(selected); });
        btnSample.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
            .setTitle("Nạp dữ liệu mẫu?").setMessage("Tạo 3 nhóm và 12 công việc theo ngày hiện tại. Chỉ dùng khi chưa có nhóm.")
            .setNegativeButton("Hủy", null).setPositiveButton("Nạp", (d,w) -> {
                DatabaseManager db = new DatabaseManager(requireContext());
                boolean ok = false;
                try { db.openToWrite(); ok = db.napDuLieuMau(); }
                catch (SQLiteException e) { toast("Không thể nạp dữ liệu mẫu."); }
                finally { db.close(); }
                if (ok) { reload(); toast("Đã nạp 12 công việc mẫu."); }
                else toast("Chỉ nạp mẫu khi chưa có nhóm.");
            }).show());
        lvGroup.setOnItemClickListener((parent,row,pos,id) -> {
            selected = groups.get(pos);
            loadTasks();
        });
    }

    @Override public void onResume() { super.onResume(); if (adapter != null) reload(); }

    private void toast(String text) { Toast.makeText(requireContext(),text,Toast.LENGTH_SHORT).show(); }

    private void reload() {
        DatabaseManager db = new DatabaseManager(requireContext());
        int prev = selected == null ? -1 : selected.getMaNhom();
        try { db.openToRead(); groups = db.layDanhSach(); }
        catch (SQLiteException e) { toast("Không thể đọc nhóm."); return; }
        finally { db.close(); }
        selected = groups.isEmpty() ? null : groups.get(0);
        int pos = groups.isEmpty() ? -1 : 0;
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < groups.size(); i++) {
            NhomViec g = groups.get(i);
            names.add(g.getTenNhom() + (g.getMoTa() == null || g.getMoTa().isEmpty() ? "" : "\n" + g.getMoTa()));
            if (g.getMaNhom() == prev) { selected = g; pos = i; }
        }
        lvGroup.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_activated_1,names));
        lvGroup.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        if (pos >= 0) lvGroup.setItemChecked(pos,true);
        btnSample.setEnabled(groups.isEmpty());
        loadTasks();
    }

    private void loadTasks() {
        btnEdit.setEnabled(selected != null);
        btnDelete.setEnabled(selected != null);
        tvSelected.setText(selected == null ? "Công việc theo nhóm" : "Nhóm: " + selected.getTenNhom());
        ArrayList<CongViec> list = new ArrayList<>();
        if (selected != null) {
            DatabaseManager db = new DatabaseManager(requireContext());
            try { db.openToRead(); list = db.layCongViecTheoNhom(selected.getMaNhom()); }
            catch (SQLiteException e) { toast("Không thể đọc công việc."); }
            finally { db.close(); }
        }
        adapter.setData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showForm(NhomViec old) {
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_group,null);
        EditText name = form.findViewById(R.id.edtGroupName);
        EditText note = form.findViewById(R.id.edtGroupNote);
        if (old != null) { name.setText(old.getTenNhom()); note.setText(old.getMoTa()); }
        AlertDialog dialog = new AlertDialog.Builder(requireContext()).setTitle(old == null ? "Thêm nhóm" : "Sửa nhóm")
            .setView(form).setNegativeButton("Hủy",null).setPositiveButton("Lưu",null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String ten = name.getText().toString().trim();
            if (ten.isEmpty()) { name.setError("Nhập tên nhóm"); return; }
            DatabaseManager db = new DatabaseManager(requireContext());
            boolean ok = false;
            try {
                db.openToWrite();
                String moTa = note.getText().toString().trim();
                ok = old == null ? db.themNhom(ten,moTa) : db.suaNhom(old.getMaNhom(),ten,moTa);
            } catch (SQLiteException e) { toast("Không thể lưu nhóm."); }
            finally { db.close(); }
            if (ok) { dialog.dismiss(); reload(); } else name.setError("Tên trùng hoặc không thể lưu");
        });
    }

    private void confirmDelete(NhomViec g) {
        new AlertDialog.Builder(requireContext()).setTitle("Xóa nhóm?")
            .setMessage(g.getTenNhom() + "\nChỉ xóa được nhóm không chứa công việc.")
            .setNegativeButton("Hủy",null).setPositiveButton("Xóa",(d,w) -> {
                DatabaseManager db = new DatabaseManager(requireContext());
                boolean ok = false;
                try { db.openToWrite(); ok = db.xoaNhom(g.getMaNhom()); }
                catch (SQLiteException e) { toast("Không thể xóa nhóm."); }
                finally { db.close(); }
                if (ok) { selected = null; reload(); } else toast("Nhóm còn công việc hoặc không tồn tại.");
            }).show();
    }
}
