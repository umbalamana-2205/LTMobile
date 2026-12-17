package com.example.btl_tbdd;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.database.sqlite.SQLiteException;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class GroupFragment extends Fragment {
    private ArrayList<NhomViec> groups = new ArrayList<>();
    private RecyclerView rvGroups, rvTasks;
    private TextView tvSelected, tvEmpty, tvNoGroups;
    private View fabAdd;
    private GroupAdapter groupAdapter;
    private TaskAdapter adapter;
    private NhomViec selected;

    public GroupFragment() { super(R.layout.fragment_group); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view,state);
        findViews(view);
        setupLists();
        addEvents();
    }

    private void findViews(View view) {
        rvGroups = view.findViewById(R.id.rvGroups);
        rvTasks = view.findViewById(R.id.rvGroupTasks);
        tvSelected = view.findViewById(R.id.tvSelectedGroup);
        tvEmpty = view.findViewById(R.id.tvEmptyGroup);
        tvNoGroups = view.findViewById(R.id.tvNoGroups);
        fabAdd = view.findViewById(R.id.fabGroupAdd);
    }

    private void setupLists() {
        groupAdapter = new GroupAdapter(new GroupAdapter.Listener() {
            @Override public void onSelect(NhomViec group) {
                selected = group;
                groupAdapter.setData(groups, group.getMaNhom());
                loadTasks();
            }
            @Override public void onMore(NhomViec group, View anchor) {
                showMenu(group, anchor);
            }
        });
        rvGroups.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvGroups.setAdapter(groupAdapter);
        adapter = new TaskAdapter(new ArrayList<CongViec>());
        adapter.setListener(new TaskActions(requireContext(), new Runnable() {
            @Override public void run() { reload(); }
        }));
        rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTasks.setAdapter(adapter);
    }

    private void addEvents() {
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showForm(null); }
        });
    }

    @Override public void onResume() {
        super.onResume();
        if (adapter != null) reload();
    }

    private void showMenu(NhomViec group, View anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add(0,1,0,"Sửa nhóm");
        menu.getMenu().add(0,2,1,"Xóa nhóm");
        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == 1) showForm(group);
                else confirmDelete(group);
                return true;
            }
        });
        menu.show();
    }

    private void toast(String text) {
        Toast.makeText(requireContext(),text,Toast.LENGTH_SHORT).show();
    }

    private void reload() {
        DatabaseManager db = new DatabaseManager(requireContext());
        int prev = -1;
        if (selected != null) prev = selected.getMaNhom();
        try {
            db.openToRead();
            groups = db.layDanhSach();
        } catch (SQLiteException e) {
            toast("Không thể đọc nhóm.");
            return;
        } finally { db.close(); }
        selected = null;
        if (!groups.isEmpty()) selected = groups.get(0);
        for (int i = 0; i < groups.size(); i++) {
            if (groups.get(i).getMaNhom() == prev) selected = groups.get(i);
        }
        int id = -1;
        if (selected != null) id = selected.getMaNhom();
        groupAdapter.setData(groups,id);
        if (groups.isEmpty()) tvNoGroups.setVisibility(View.VISIBLE);
        else tvNoGroups.setVisibility(View.GONE);
        loadTasks();
    }

    private void loadTasks() {
        ArrayList<CongViec> list = new ArrayList<>();
        if (selected == null) {
            tvSelected.setText("Công việc theo nhóm");
        } else {
            tvSelected.setText("Nhóm: " + selected.getTenNhom());
            DatabaseManager db = new DatabaseManager(requireContext());
            try {
                db.openToRead();
                list = db.layCongViecTheoNhom(selected.getMaNhom());
            } catch (SQLiteException e) { toast("Không thể đọc công việc."); }
            finally { db.close(); }
        }
        adapter.setData(list);
        if (list.isEmpty()) tvEmpty.setVisibility(View.VISIBLE);
        else tvEmpty.setVisibility(View.GONE);
    }

    private void showForm(NhomViec old) {
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_group,null);
        EditText name = form.findViewById(R.id.edtGroupName);
        EditText note = form.findViewById(R.id.edtGroupNote);
        String title = "Thêm nhóm";
        if (old != null) {
            title = "Sửa nhóm";
            name.setText(old.getTenNhom());
            note.setText(old.getMoTa());
        }
        AlertDialog dialog = new AlertDialog.Builder(requireContext()).setTitle(title)
            .setView(form).setNegativeButton("Hủy",null).setPositiveButton("Lưu",null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveGroup(old,name,note,dialog); }
        });
    }

    private void saveGroup(NhomViec old, EditText name, EditText note, AlertDialog dialog) {
        String ten = name.getText().toString().trim();
        if (ten.isEmpty()) {
            name.setError("Nhập tên nhóm");
            return;
        }
        DatabaseManager db = new DatabaseManager(requireContext());
        boolean ok = false;
        try {
            db.openToWrite();
            String moTa = note.getText().toString().trim();
            if (old == null) ok = db.themNhom(ten,moTa);
            else ok = db.suaNhom(old.getMaNhom(),ten,moTa);
        } catch (SQLiteException e) { toast("Không thể lưu nhóm."); }
        finally { db.close(); }
        if (ok) {
            dialog.dismiss();
            reload();
        } else name.setError("Tên trùng hoặc không thể lưu");
    }

    private void confirmDelete(NhomViec group) {
        new AlertDialog.Builder(requireContext()).setTitle("Xóa nhóm?")
            .setMessage(group.getTenNhom() + "\nChỉ xóa được nhóm không chứa công việc.")
            .setNegativeButton("Hủy",null)
            .setPositiveButton("Xóa",new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface dialog, int which) { deleteGroup(group); }
            }).show();
    }

    private void deleteGroup(NhomViec group) {
        DatabaseManager db = new DatabaseManager(requireContext());
        boolean ok = false;
        try {
            db.openToWrite();
            ok = db.xoaNhom(group.getMaNhom());
        } catch (SQLiteException e) { toast("Không thể xóa nhóm."); }
        finally { db.close(); }
        if (ok) {
            selected = null;
            reload();
        } else toast("Nhóm còn công việc hoặc không tồn tại.");
    }
}
