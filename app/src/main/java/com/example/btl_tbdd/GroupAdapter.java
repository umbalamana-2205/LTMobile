package com.example.btl_tbdd;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.GroupViewHolder> {
    private ArrayList<NhomViec> groups = new ArrayList<>();
    private int selectedId = -1;
    private Listener listener;

    public interface Listener {
        void onSelect(NhomViec group);
        void onMore(NhomViec group, View anchor);
    }

    public GroupAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(ArrayList<NhomViec> groups, int selectedId) {
        this.groups = groups;
        this.selectedId = selectedId;
        notifyDataSetChanged();
    }

    public static class GroupViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView name, note;
        ImageView more;
        public GroupViewHolder(View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardGroup);
            name = itemView.findViewById(R.id.tvGroupName);
            note = itemView.findViewById(R.id.tvGroupNote);
            more = itemView.findViewById(R.id.imgGroupMore);
        }
    }

    @NonNull @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_group, parent, false);
        return new GroupViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        NhomViec group = groups.get(position);
        holder.name.setText(group.getTenNhom());
        holder.note.setText(group.getMoTa());
        if (group.getMoTa() == null || group.getMoTa().isEmpty()) holder.note.setVisibility(View.GONE);
        else holder.note.setVisibility(View.VISIBLE);
        int color = R.color.white;
        if (group.getMaNhom() == selectedId) color = R.color.teal_light;
        holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),color));
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { listener.onSelect(group); }
        });
        holder.more.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { listener.onMore(group,v); }
        });
    }

    @Override public int getItemCount() { return groups.size(); }
}
