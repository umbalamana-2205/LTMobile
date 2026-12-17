package com.example.btl_tbdd;

import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;
import android.database.sqlite.SQLiteException;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;

public class CalendarFragment extends Fragment {
    private String ngay = DateUtils.homNay();
    private TaskAdapter adapter;
    private TextView txtDate, empty;
    private CalendarView calendarView;
    private View btnToday, fabAdd;
    private RecyclerView rvCalendar;
    private TaskActions actions;

    public CalendarFragment() {
        super(R.layout.fragment_calendar);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        super.onViewCreated(view, state);
        if (state != null) ngay = state.getString("ngay", DateUtils.homNay());
        findViews(view);
        setupList();
        selectDate();
        addEvents();
    }

    private void findViews(View view) {
        txtDate = view.findViewById(R.id.txtDate);
        empty = view.findViewById(R.id.tvEmptyCalendar);
        calendarView = view.findViewById(R.id.calendarView);
        rvCalendar = view.findViewById(R.id.rvCalendar);
        btnToday = view.findViewById(R.id.btnToday);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void setupList() {
        adapter = new TaskAdapter(new ArrayList<CongViec>());
        actions = new TaskActions(requireContext(), new Runnable() {
            @Override public void run() { reload(); }
        });
        adapter.setListener(actions);
        rvCalendar.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCalendar.setAdapter(adapter);
    }

    private void addEvents() {
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int day) {
                ngay = DateUtils.dinhDang(year, month, day);
                reload();
            }
        });
        btnToday.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                ngay = DateUtils.homNay();
                selectDate();
                reload();
            }
        });
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { actions.showForm(null, ngay); }
        });
    }

    private void selectDate() {
        String[] p = ngay.split("-");
        Calendar c = Calendar.getInstance();
        c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1])-1, Integer.parseInt(p[2]), 12, 0, 0);
        calendarView.setDate(c.getTimeInMillis(), false, true);
    }

    @Override public void onResume() {
        super.onResume();
        if (adapter != null) reload();
    }

    @Override public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("ngay", ngay);
    }

    private void reload() {
        txtDate.setText("Công việc ngày " + DateUtils.hienThi(ngay));
        DatabaseManager db = new DatabaseManager(requireContext());
        try {
            db.openToRead();
            ArrayList<CongViec> list = db.layDanhSachCongViec(ngay);
            adapter.setData(list);
            if (list.isEmpty()) empty.setVisibility(View.VISIBLE);
            else empty.setVisibility(View.GONE);
        } catch (SQLiteException e) {
            Toast.makeText(requireContext(), "Không thể đọc lịch", Toast.LENGTH_SHORT).show();
        } finally {
            db.close();
        }
    }
}
