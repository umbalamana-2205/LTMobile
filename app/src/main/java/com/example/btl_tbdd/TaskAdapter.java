package com.example.btl_tbdd;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder>{
    private ArrayList<CongViec> dsCongViec;
    private Listener listener;

    public interface Listener {
        boolean onChecked(CongViec congViec, boolean checked);
        void onMore(CongViec congViec, View anchor);
    }

    public void setListener(Listener listener) { this.listener = listener; }

    public void setData(ArrayList<CongViec> data) {
        dsCongViec = data;
        notifyDataSetChanged();
    }

    public TaskAdapter(ArrayList<CongViec> dsCongViec) {
        this.dsCongViec = dsCongViec;
    }
    public static class TaskViewHolder extends RecyclerView.ViewHolder{
        CheckBox chkDone;
        TextView tvName, tvGroup, tvPriority;
        ImageView imgMore;
        public TaskViewHolder(View itemView){
            super(itemView);
            chkDone = itemView.findViewById(R.id.chkDone);
            tvName = itemView.findViewById(R.id.tvName);
            tvGroup = itemView.findViewById(R.id.tvGroup);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            imgMore = itemView.findViewById(R.id.imgMore);
        }
    }
    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = inflater.inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        CongViec congViec = dsCongViec.get(position);
        holder.tvName.setText(congViec.getTenCongViec());
        holder.tvGroup.setText(congViec.getTenNhom());
        // Bỏ listener cũ trước khi gán lại checkbox của item tái sử dụng.
        holder.chkDone.setOnCheckedChangeListener(null);
        holder.chkDone.setChecked(congViec.getTrangThai() == 1);
        int priority = congViec.getMucDoUuTien();
        holder.tvPriority.setText(priority == 3 ? "Cao" : priority == 2 ? "Vừa" : "Thấp");
        holder.tvPriority.setTextColor(Color.parseColor(priority == 3 ? "#B64545" : priority == 2 ? "#B08020" : "#247D74"));
        // Chỉ xử lý khi người dùng thao tác, không ghi DB khi bind.
        holder.chkDone.setOnClickListener(v -> {
            boolean checked = holder.chkDone.isChecked();
            if (listener != null && listener.onChecked(congViec, checked)) {
                congViec.setTrangThai(checked ? 1 : 0);
            } else {
                holder.chkDone.setChecked(congViec.getTrangThai() == 1);
            }
        });
        holder.imgMore.setOnClickListener(v -> {
            if (listener != null) listener.onMore(congViec, v);
        });
    }

    @Override
    public int getItemCount() {
        return dsCongViec.size();
    }

}
