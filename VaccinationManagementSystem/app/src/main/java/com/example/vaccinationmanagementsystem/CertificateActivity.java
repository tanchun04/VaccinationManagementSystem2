package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class CertificateActivity extends AppCompatActivity {

    private RecyclerView recyclerViewCertificates;
    private CertificateAdapter certificateAdapter;
    private List<VaccinationRecord> vaccinationRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_certificate);

        initViews();
        setupRecyclerView();
        loadVaccinationRecords();
    }

    private void initViews() {
        recyclerViewCertificates = findViewById(R.id.recyclerViewCertificates);
    }

    private void setupRecyclerView() {
        recyclerViewCertificates.setLayoutManager(new LinearLayoutManager(this));
        certificateAdapter = new CertificateAdapter(vaccinationRecords);
        recyclerViewCertificates.setAdapter(certificateAdapter);
    }

    private void loadVaccinationRecords() {
        // Dữ liệu mẫu
        vaccinationRecords = new ArrayList<>();
        
        VaccinationRecord record1 = new VaccinationRecord();
        record1.setVaccineName("COVID-19 Vaccine");
        record1.setVaccinationDate("15/03/2024");
        record1.setBatchNumber("PF123456");
        record1.setDoseNumber(1);
        record1.setTotalDoses(2);
        record1.setNextDoseDate("15/04/2024");
        record1.setDoctorName("BS. Nguyễn Văn A");
        record1.setSideEffects("Không có");
        vaccinationRecords.add(record1);
        
        VaccinationRecord record2 = new VaccinationRecord();
        record2.setVaccineName("COVID-19 Vaccine");
        record2.setVaccinationDate("15/04/2024");
        record2.setBatchNumber("PF123457");
        record2.setDoseNumber(2);
        record2.setTotalDoses(2);
        record2.setNextDoseDate("");
        record2.setDoctorName("BS. Nguyễn Văn A");
        record2.setSideEffects("Không có");
        vaccinationRecords.add(record2);
        
        VaccinationRecord record3 = new VaccinationRecord();
        record3.setVaccineName("Cúm mùa");
        record3.setVaccinationDate("01/10/2024");
        record3.setBatchNumber("VG789012");
        record3.setDoseNumber(1);
        record3.setTotalDoses(1);
        record3.setNextDoseDate("");
        record3.setDoctorName("BS. Trần Thị B");
        record3.setSideEffects("Không có");
        vaccinationRecords.add(record3);

        certificateAdapter.updateData(vaccinationRecords);
    }
}