package com.example.vaccinationmanagementsystem;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CampaignManagementActivity extends AppCompatActivity {
    
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private List<Campaign> campaignList;
    private RecyclerView rvCampaigns;
    private Button btnAddCampaign;
    private TextView tvTotalCampaigns;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campaign_management);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        
        // Check admin permission
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Only admin can manage campaigns", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        loadCampaigns();
    }
    
    private void initViews() {
        rvCampaigns = findViewById(R.id.rvCampaigns);
        btnAddCampaign = findViewById(R.id.btnAddCampaign);
        tvTotalCampaigns = findViewById(R.id.tvTotalCampaigns);
        
        rvCampaigns.setLayoutManager(new LinearLayoutManager(this));
        campaignList = new ArrayList<>();
        
        // Setup adapter
        CampaignAdapter adapter = new CampaignAdapter(campaignList, campaign -> {
            Toast.makeText(this, "Campaign: " + campaign.getName(), Toast.LENGTH_SHORT).show();
        });
        rvCampaigns.setAdapter(adapter);
        
        btnAddCampaign.setOnClickListener(v -> showAddCampaignDialog());
        
        if (tvTotalCampaigns != null) {
            tvTotalCampaigns.setText("Total Campaigns: 0");
        }
    }
    
    private void loadCampaigns() {
        try {
            campaignList.clear();
            List<Campaign> campaignsFromDB = databaseHelper.getActiveCampaigns();
            
            if (campaignsFromDB != null && !campaignsFromDB.isEmpty()) {
                campaignList.addAll(campaignsFromDB);
            }
            
            if (tvTotalCampaigns != null) {
                tvTotalCampaigns.setText("Total Campaigns: " + campaignList.size());
            }
            
            if (rvCampaigns != null && rvCampaigns.getAdapter() != null) {
                rvCampaigns.getAdapter().notifyDataSetChanged();
            }
            
            Toast.makeText(this, "Loaded " + campaignList.size() + " campaigns", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    private void showAddCampaignDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_campaign, null);
        builder.setView(dialogView);
        
        EditText etName = dialogView.findViewById(R.id.etCampaignName);
        EditText etDescription = dialogView.findViewById(R.id.etCampaignDescription);
        EditText etStartDate = dialogView.findViewById(R.id.etStartDate);
        EditText etEndDate = dialogView.findViewById(R.id.etEndDate);
        Spinner spAgeGroup = dialogView.findViewById(R.id.spAgeGroup);
        CheckBox cbHighRisk = dialogView.findViewById(R.id.cbHighRisk);
        
        // Setup age group spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"All", "0-5", "6-12", "13-17", "18-59", "60+"});
        spAgeGroup.setAdapter(adapter);
        
        // Date pickers
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate));
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate));
        
        builder.setPositiveButton("Create", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String startDate = etStartDate.getText().toString().trim();
            String endDate = etEndDate.getText().toString().trim();
            String ageGroup = spAgeGroup.getSelectedItem().toString();
            boolean highRisk = cbHighRisk.isChecked();
            
            if (name.isEmpty() || startDate.isEmpty() || endDate.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }
            
            Campaign campaign = new Campaign(name, description, startDate, endDate, ageGroup, highRisk);
            campaign.setCreatedBy(sessionManager.getUserId());
            
            long result = databaseHelper.addCampaign(campaign);
            if (result > 0) {
                Toast.makeText(this, "Campaign created successfully!", Toast.LENGTH_SHORT).show();
                loadCampaigns();
            } else {
                Toast.makeText(this, "Error creating campaign", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String date = year + "-" + String.format("%02d", month + 1) + "-" + String.format("%02d", dayOfMonth);
                    editText.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }
}

