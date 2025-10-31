package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CenterAdapter extends RecyclerView.Adapter<CenterAdapter.ViewHolder> {
    
    private List<VaccinationCenter> centerList;
    private OnCenterClickListener listener;
    
    public interface OnCenterClickListener {
        void onCenterClick(VaccinationCenter center);
        void onEditClick(VaccinationCenter center);
        void onDeleteClick(VaccinationCenter center);
    }
    
    public CenterAdapter(List<VaccinationCenter> centerList, OnCenterClickListener listener) {
        this.centerList = centerList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VaccinationCenter center = centerList.get(position);
        
        holder.tvName.setText(center.getName());
        holder.tvDetails.setText(
            "📍 " + center.getAddress() + "\n" +
            "📞 " + center.getPhone() + "\n" +
            "⏰ " + center.getOperatingHours() + "\n" +
            "👥 Công suất: " + center.getDailyCapacity() + " người/ngày\n" +
            "✅ " + (center.isActive() ? "Đang hoạt động" : "Tạm ngưng")
        );
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCenterClick(center);
            }
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(center);
            }
            return true;
        });
    }
    
    @Override
    public int getItemCount() {
        return centerList.size();
    }
    
    public void updateData(List<VaccinationCenter> newList) {
        this.centerList = newList;
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails;
        
        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(android.R.id.text1);
            tvDetails = itemView.findViewById(android.R.id.text2);
        }
    }
}




