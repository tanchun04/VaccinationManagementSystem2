package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.ExpandableListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class VaccinationScheduleActivity extends AppCompatActivity {

    private ExpandableListView expandableListView;
    private VaccinationScheduleAdapter adapter;
    private HashMap<String, List<VaccineSchedule>> scheduleData;
    private List<String> ageGroups;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccination_schedule);

        initViews();
        loadVaccinationSchedule();
        setupExpandableListView();
    }

    private void initViews() {
        expandableListView = findViewById(R.id.expandableListView);
        scheduleData = new HashMap<>();
        ageGroups = new ArrayList<>();
    }

    private void loadVaccinationSchedule() {
        // Trẻ sơ sinh (0-12 tháng)
        List<VaccineSchedule> infantSchedule = new ArrayList<>();
        infantSchedule.add(new VaccineSchedule("BCG", "Lao", "Ngay sau sinh", "1 liều", "Miễn phí"));
        infantSchedule.add(new VaccineSchedule("Hepatitis B", "Viêm gan B", "Ngay sau sinh", "3 liều", "Miễn phí"));
        infantSchedule.add(new VaccineSchedule("DTP", "Bạch hầu - Ho gà - Uốn ván", "2 tháng", "3 liều", "Miễn phí"));
        infantSchedule.add(new VaccineSchedule("IPV", "Bại liệt", "2 tháng", "3 liều", "Miễn phí"));
        infantSchedule.add(new VaccineSchedule("Hib", "Viêm màng não", "2 tháng", "3 liều", "Miễn phí"));
        infantSchedule.add(new VaccineSchedule("PCV", "Viêm phổi", "2 tháng", "3 liều", "Trả phí"));
        infantSchedule.add(new VaccineSchedule("Rotavirus", "Tiêu chảy", "2 tháng", "2-3 liều", "Trả phí"));
        infantSchedule.add(new VaccineSchedule("MMR", "Sởi - Quai bị - Rubella", "9 tháng", "1 liều", "Miễn phí"));
        scheduleData.put("Trẻ sơ sinh (0-12 tháng)", infantSchedule);

        // Trẻ em (1-6 tuổi)
        List<VaccineSchedule> childSchedule = new ArrayList<>();
        childSchedule.add(new VaccineSchedule("DTP", "Bạch hầu - Ho gà - Uốn ván", "18 tháng", "1 liều nhắc", "Miễn phí"));
        childSchedule.add(new VaccineSchedule("IPV", "Bại liệt", "18 tháng", "1 liều nhắc", "Miễn phí"));
        childSchedule.add(new VaccineSchedule("MMR", "Sởi - Quai bị - Rubella", "18 tháng", "1 liều nhắc", "Miễn phí"));
        childSchedule.add(new VaccineSchedule("Varicella", "Thủy đậu", "12-15 tháng", "2 liều", "Trả phí"));
        childSchedule.add(new VaccineSchedule("Hepatitis A", "Viêm gan A", "12-23 tháng", "2 liều", "Trả phí"));
        childSchedule.add(new VaccineSchedule("Influenza", "Cúm mùa", "6 tháng - 5 tuổi", "Hàng năm", "Trả phí"));
        childSchedule.add(new VaccineSchedule("DTP", "Bạch hầu - Ho gà - Uốn ván", "4-6 tuổi", "1 liều nhắc", "Miễn phí"));
        scheduleData.put("Trẻ em (1-6 tuổi)", childSchedule);

        // Thanh thiếu niên (7-18 tuổi)
        List<VaccineSchedule> teenSchedule = new ArrayList<>();
        teenSchedule.add(new VaccineSchedule("Tdap", "Bạch hầu - Ho gà - Uốn ván", "11-12 tuổi", "1 liều", "Miễn phí"));
        teenSchedule.add(new VaccineSchedule("HPV", "Ung thư cổ tử cung", "11-12 tuổi", "2-3 liều", "Miễn phí"));
        teenSchedule.add(new VaccineSchedule("Meningococcal", "Viêm màng não", "11-12 tuổi", "1 liều", "Trả phí"));
        teenSchedule.add(new VaccineSchedule("Influenza", "Cúm mùa", "Hàng năm", "1 liều", "Trả phí"));
        teenSchedule.add(new VaccineSchedule("Hepatitis B", "Viêm gan B", "Nếu chưa tiêm", "3 liều", "Miễn phí"));
        scheduleData.put("Thanh thiếu niên (7-18 tuổi)", teenSchedule);

        // Người lớn (19+ tuổi)
        List<VaccineSchedule> adultSchedule = new ArrayList<>();
        adultSchedule.add(new VaccineSchedule("COVID-19", "COVID-19", "18+ tuổi", "2-3 liều", "Miễn phí"));
        adultSchedule.add(new VaccineSchedule("Influenza", "Cúm mùa", "Hàng năm", "1 liều", "Trả phí"));
        adultSchedule.add(new VaccineSchedule("Tdap", "Bạch hầu - Ho gà - Uốn ván", "Mỗi 10 năm", "1 liều", "Miễn phí"));
        adultSchedule.add(new VaccineSchedule("Hepatitis B", "Viêm gan B", "Nếu chưa tiêm", "3 liều", "Miễn phí"));
        adultSchedule.add(new VaccineSchedule("Pneumococcal", "Viêm phổi", "65+ tuổi", "1-2 liều", "Miễn phí"));
        adultSchedule.add(new VaccineSchedule("Shingles", "Zona", "50+ tuổi", "2 liều", "Trả phí"));
        adultSchedule.add(new VaccineSchedule("MMR", "Sởi - Quai bị - Rubella", "Nếu chưa tiêm", "1-2 liều", "Miễn phí"));
        scheduleData.put("Người lớn (19+ tuổi)", adultSchedule);

        // Phụ nữ mang thai
        List<VaccineSchedule> pregnantSchedule = new ArrayList<>();
        pregnantSchedule.add(new VaccineSchedule("Tdap", "Bạch hầu - Ho gà - Uốn ván", "Mỗi lần mang thai", "1 liều", "Miễn phí"));
        pregnantSchedule.add(new VaccineSchedule("Influenza", "Cúm mùa", "Bất kỳ giai đoạn nào", "1 liều", "Miễn phí"));
        pregnantSchedule.add(new VaccineSchedule("Hepatitis B", "Viêm gan B", "Nếu có nguy cơ", "3 liều", "Miễn phí"));
        scheduleData.put("Phụ nữ mang thai", pregnantSchedule);

        // Người cao tuổi (65+ tuổi)
        List<VaccineSchedule> elderlySchedule = new ArrayList<>();
        elderlySchedule.add(new VaccineSchedule("Influenza", "Cúm mùa", "Hàng năm", "1 liều", "Miễn phí"));
        elderlySchedule.add(new VaccineSchedule("Pneumococcal", "Viêm phổi", "65+ tuổi", "2 liều", "Miễn phí"));
        elderlySchedule.add(new VaccineSchedule("Shingles", "Zona", "50+ tuổi", "2 liều", "Trả phí"));
        elderlySchedule.add(new VaccineSchedule("Tdap", "Bạch hầu - Ho gà - Uốn ván", "Mỗi 10 năm", "1 liều", "Miễn phí"));
        scheduleData.put("Người cao tuổi (65+ tuổi)", elderlySchedule);

        ageGroups.addAll(scheduleData.keySet());
    }

    private void setupExpandableListView() {
        adapter = new VaccinationScheduleAdapter(this, ageGroups, scheduleData);
        expandableListView.setAdapter(adapter);

        // Expand all groups by default
        for (int i = 0; i < adapter.getGroupCount(); i++) {
            expandableListView.expandGroup(i);
        }

        expandableListView.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            VaccineSchedule vaccine = (VaccineSchedule) adapter.getChild(groupPosition, childPosition);
            showVaccineDetails(vaccine);
            return true;
        });
    }

    private void showVaccineDetails(VaccineSchedule vaccine) {
        String details = "💉 Chi tiết vaccine\n\n" +
                "🏷️ Tên: " + vaccine.getName() + "\n" +
                "📋 Bệnh phòng: " + vaccine.getDisease() + "\n" +
                "⏰ Thời điểm: " + vaccine.getTiming() + "\n" +
                "📊 Liều lượng: " + vaccine.getDosage() + "\n" +
                "💰 Chi phí: " + vaccine.getCost() + "\n\n" +
                "ℹ️ Lưu ý: Vui lòng tham khảo ý kiến bác sĩ trước khi tiêm chủng.";
        
        Toast.makeText(this, details, Toast.LENGTH_LONG).show();
    }

    // Inner class for VaccineSchedule
    public static class VaccineSchedule {
        private String name;
        private String disease;
        private String timing;
        private String dosage;
        private String cost;

        public VaccineSchedule(String name, String disease, String timing, String dosage, String cost) {
            this.name = name;
            this.disease = disease;
            this.timing = timing;
            this.dosage = dosage;
            this.cost = cost;
        }

        // Getters
        public String getName() { return name; }
        public String getDisease() { return disease; }
        public String getTiming() { return timing; }
        public String getDosage() { return dosage; }
        public String getCost() { return cost; }
    }
}