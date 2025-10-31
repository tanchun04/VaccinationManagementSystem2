package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class VaccineBatchAdapter extends RecyclerView.Adapter<VaccineBatchAdapter.ViewHolder> {
    
    private List<VaccineBatch> batchList;
    private OnBatchClickListener listener;
    
    public interface OnBatchClickListener {
        void onBatchClick(VaccineBatch batch);
    }
    
    public VaccineBatchAdapter(List<VaccineBatch> batchList, OnBatchClickListener listener) {
        this.batchList = batchList;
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
        VaccineBatch batch = batchList.get(position);
        
        holder.tvBatchNumber.setText("Lô: " + batch.getBatchNumber());
        
        int available = batch.getQuantity() - batch.getUsedQuantity() - batch.getWastedQuantity();
        String details = "Tổng: " + batch.getQuantity() + 
                        " | Còn: " + available +
                        " | HSD: " + batch.getExpiryDate();
        
        holder.tvDetails.setText(details);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBatchClick(batch);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return batchList != null ? batchList.size() : 0;
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBatchNumber;
        TextView tvDetails;
        
        ViewHolder(View itemView) {
            super(itemView);
            tvBatchNumber = itemView.findViewById(android.R.id.text1);
            tvDetails = itemView.findViewById(android.R.id.text2);
        }
    }
}


