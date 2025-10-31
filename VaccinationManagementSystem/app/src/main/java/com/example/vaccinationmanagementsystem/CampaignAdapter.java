package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CampaignAdapter extends RecyclerView.Adapter<CampaignAdapter.ViewHolder> {
    
    private List<Campaign> campaignList;
    private OnCampaignClickListener listener;
    
    public interface OnCampaignClickListener {
        void onCampaignClick(Campaign campaign);
    }
    
    public CampaignAdapter(List<Campaign> campaignList, OnCampaignClickListener listener) {
        this.campaignList = campaignList;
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
        Campaign campaign = campaignList.get(position);
        
        holder.tvName.setText(campaign.getName());
        String details = "📅 " + campaign.getStartDate() + " - " + campaign.getEndDate();
        if (campaign.getVaccineType() != null && !campaign.getVaccineType().isEmpty()) {
            details += "\n💉 " + campaign.getVaccineType();
        }
        if (campaign.getTargetGroup() != null && !campaign.getTargetGroup().isEmpty()) {
            details += "\n👥 " + campaign.getTargetGroup();
        }
        if (campaign.getTargetGoal() > 0) {
            double progress = campaign.getProgressPercentage();
            details += "\n📊 " + campaign.getCurrentCount() + "/" + campaign.getTargetGoal() + " (" + String.format("%.1f", progress) + "%)";
        }
        holder.tvDetails.setText(details);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCampaignClick(campaign);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return campaignList != null ? campaignList.size() : 0;
    }
    
    public void updateData(List<Campaign> newList) {
        this.campaignList = newList;
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        TextView tvDetails;
        
        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(android.R.id.text1);
            tvDetails = itemView.findViewById(android.R.id.text2);
        }
    }
}

