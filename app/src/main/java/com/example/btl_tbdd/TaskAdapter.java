package com.example.btl_tbdd;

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
        return
    }

    @Override
    public int getItemCount() {
        return dsCongViec.size();
    }

}
