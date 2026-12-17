package com.example.btl_tbdd;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.database.sqlite.SQLiteException;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class TaskFragment extends Fragment {
    private ArrayList<CongViec> all = new ArrayList<>();
    private TaskAdapter adapter;
    private TaskActions actions;
    private TextView tvDate, tvCount, tvEmpty;
    private ProgressBar pbProcess;
    private EditText edtSearch;
    private ChipGroup cgGroup;
    private int selectedGroup = -1;
    private int sortMode = 0;

    public TaskFragment() { super(R.layout.fragment_task); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        findViews(view);
        addEvents(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) reload();
    }

    private void findViews(View view) {
        tvDate = view.findViewById(R.id.tvDate);
        tvCount = view.findViewById(R.id.tvCount);
        tvEmpty = view.findViewById(R.id.tvEmptyTask);
        pbProcess = view.findViewById(R.id.pbProcess);
        edtSearch = view.findViewById(R.id.edtSearch);
        cgGroup = view.findViewById(R.id.cgGroup);
        RecyclerView rv = view.findViewById(R.id.rvTask);
        adapter = new TaskAdapter(new ArrayList<>());
        actions = new TaskActions(requireContext(), this::reload);
        adapter.setListener(actions);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
    }

    private void addEvents(View view) {
        view.findViewById(R.id.fabTaskAdd).setOnClickListener(v -> actions.showForm(null, DateUtils.homNay()));
        view.findViewById(R.id.tvSort).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(requireContext(), v);
            menu.getMenu().add(0,0,0,"Theo thời gian");
            menu.getMenu().add(0,1,1,"Ưu tiên cao trước");
            menu.getMenu().add(0,2,2,"Tên A–Z");
            menu.getMenu().add(0,3,3,"Chưa hoàn thành trước");
            menu.setOnMenuItemClickListener(item -> {
                sortMode = item.getItemId();
                applyFilter();
                return true;
            });
            menu.show();
        });
        edtSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) { applyFilter(); }
            public void afterTextChanged(Editable s) {}
        });
    }

    private void reload() {
        tvDate.setText("Hôm nay, " + DateUtils.hienThi(DateUtils.homNay()));
        DatabaseManager db = new DatabaseManager(requireContext());
        try {
            db.openToRead();
            all = db.layDanhSachCongViec(DateUtils.homNay());
            buildChips(db.layDanhSach());
        } catch (SQLiteException e) {
            Toast.makeText(requireContext(),"Không thể đọc dữ liệu",Toast.LENGTH_SHORT).show();
            return;
        } finally { db.close(); }
        int done = 0;
        for (CongViec cv : all) if (cv.getTrangThai() == 1) done++;
        tvCount.setText(done + " / " + all.size());
        pbProcess.setProgress(all.isEmpty() ? 0 : done * 100 / all.size());
        applyFilter();
    }

    private void buildChips(ArrayList<NhomViec> groups) {
        boolean exists = false;
        for (NhomViec g : groups) if (g.getMaNhom() == selectedGroup) exists = true;
        if (!exists) selectedGroup = -1;
        cgGroup.removeAllViews();
        addChip("Tất cả", -1);
        for (NhomViec g : groups) addChip(g.getTenNhom(), g.getMaNhom());
    }

    private void addChip(String name, int id) {
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(name);
        chip.setCheckable(true);
        cgGroup.addView(chip);
        chip.setChecked(id == selectedGroup);
        chip.setOnClickListener(v -> { selectedGroup = id; chip.setChecked(true); applyFilter(); });
    }

    private void applyFilter() {
        String q = edtSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        ArrayList<CongViec> shown = new ArrayList<>();
        for (CongViec cv : all) {
            if ((selectedGroup == -1 || cv.getMaNhom() == selectedGroup) &&
                cv.getTenCongViec().toLowerCase(Locale.ROOT).contains(q)) shown.add(cv);
        }
        if (sortMode == 1) shown.sort(Comparator.comparingInt(CongViec::getMucDoUuTien).reversed());
        else if (sortMode == 2) shown.sort(Comparator.comparing(CongViec::getTenCongViec, String.CASE_INSENSITIVE_ORDER));
        else if (sortMode == 3) shown.sort(Comparator.comparingInt(CongViec::getTrangThai));
        adapter.setData(shown);
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
