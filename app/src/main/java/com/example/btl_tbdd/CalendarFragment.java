package com.example.btl_tbdd;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.database.sqlite.SQLiteException;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class CalendarFragment extends Fragment {
    private String ngay = DateUtils.homNay();
    private TaskAdapter adapter;
    private TextView txtDate, empty;
    private TaskActions actions;

    public CalendarFragment() { super(R.layout.fragment_calendar); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view,state);
        if (state != null) ngay = state.getString("ngay", DateUtils.homNay());
        txtDate = view.findViewById(R.id.txtDate);
        empty = view.findViewById(R.id.tvEmptyCalendar);
        RecyclerView rv = view.findViewById(R.id.rvCalendar);
        adapter = new TaskAdapter(new ArrayList<>());
        actions = new TaskActions(requireContext(), this::reload);
        adapter.setListener(actions);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        view.findViewById(R.id.cardDate).setOnClickListener(v -> pickDate());
        view.findViewById(R.id.btnToday).setOnClickListener(v -> { ngay = DateUtils.homNay(); reload(); });
        view.findViewById(R.id.fabAdd).setOnClickListener(v -> actions.showForm(null, ngay));
    }

    @Override public void onResume() { super.onResume(); if (adapter != null) reload(); }

    @Override public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("ngay",ngay);
    }

    private void pickDate() {
        String[] p = ngay.split("-");
        new DatePickerDialog(requireContext(), (picker,y,m,d) -> {
            ngay = DateUtils.dinhDang(y,m,d);
            reload();
        }, Integer.parseInt(p[0]),Integer.parseInt(p[1])-1,Integer.parseInt(p[2])).show();
    }

    private void reload() {
        txtDate.setText(DateUtils.hienThi(ngay));
        DatabaseManager db = new DatabaseManager(requireContext());
        try {
            db.openToRead();
            ArrayList<CongViec> list = db.layDanhSachCongViec(ngay);
            adapter.setData(list);
            empty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        } catch (SQLiteException e) {
            Toast.makeText(requireContext(),"Không thể đọc lịch",Toast.LENGTH_SHORT).show();
        } finally { db.close(); }
    }
}
