package com.example.vaccinationmanagementsystem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.TextView;
import java.util.HashMap;
import java.util.List;

public class VaccinationScheduleAdapter extends BaseExpandableListAdapter {

    private Context context;
    private List<String> ageGroups;
    private HashMap<String, List<VaccinationScheduleActivity.VaccineSchedule>> scheduleData;

    public VaccinationScheduleAdapter(Context context, List<String> ageGroups, 
                                    HashMap<String, List<VaccinationScheduleActivity.VaccineSchedule>> scheduleData) {
        this.context = context;
        this.ageGroups = ageGroups;
        this.scheduleData = scheduleData;
    }

    @Override
    public int getGroupCount() {
        return ageGroups.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return scheduleData.get(ageGroups.get(groupPosition)).size();
    }

    @Override
    public Object getGroup(int groupPosition) {
        return ageGroups.get(groupPosition);
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        return scheduleData.get(ageGroups.get(groupPosition)).get(childPosition);
    }

    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        String ageGroup = (String) getGroup(groupPosition);
        
        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.item_age_group, null);
        }
        
        TextView tvAgeGroup = convertView.findViewById(R.id.tvAgeGroup);
        TextView tvVaccineCount = convertView.findViewById(R.id.tvVaccineCount);
        
        tvAgeGroup.setText("👥 " + ageGroup);
        tvVaccineCount.setText("(" + getChildrenCount(groupPosition) + " vaccine)");
        
        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, 
                           View convertView, ViewGroup parent) {
        VaccinationScheduleActivity.VaccineSchedule vaccine = 
            (VaccinationScheduleActivity.VaccineSchedule) getChild(groupPosition, childPosition);
        
        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.item_vaccine_schedule, null);
        }
        
        TextView tvVaccineName = convertView.findViewById(R.id.tvVaccineName);
        TextView tvDisease = convertView.findViewById(R.id.tvDisease);
        TextView tvTiming = convertView.findViewById(R.id.tvTiming);
        TextView tvDosage = convertView.findViewById(R.id.tvDosage);
        TextView tvCost = convertView.findViewById(R.id.tvCost);
        
        tvVaccineName.setText("💉 " + vaccine.getName());
        tvDisease.setText("🦠 " + vaccine.getDisease());
        tvTiming.setText("⏰ " + vaccine.getTiming());
        tvDosage.setText("📊 " + vaccine.getDosage());
        
        // Set cost color
        if (vaccine.getCost().equals("Miễn phí")) {
            tvCost.setText("💰 " + vaccine.getCost());
            tvCost.setTextColor(0xFF4CAF50); // Green
        } else {
            tvCost.setText("💰 " + vaccine.getCost());
            tvCost.setTextColor(0xFFFF9800); // Orange
        }
        
        return convertView;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }
}



