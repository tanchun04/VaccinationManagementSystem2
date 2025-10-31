package com.example.vaccinationmanagementsystem;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class VaccineSearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private LinearLayout layoutSearchResults;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private List<Vaccine> vaccineList;
    private List<Vaccine> filteredVaccines;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccine_search);

        initViews();
        loadVaccines();
        setupSearchListener();
    }

    private void initViews() {
        etSearch = findViewById(R.id.etSearch);
        layoutSearchResults = findViewById(R.id.layoutSearchResults);
        
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        vaccineList = new ArrayList<>();
        filteredVaccines = new ArrayList<>();
    }

    private void loadVaccines() {
        // Tạo danh sách vaccine mẫu
        vaccineList.clear();
        
        // COVID-19 Vaccines
        vaccineList.add(new Vaccine("COVID-19 (Pfizer)", "Phòng ngừa COVID-19", 
            "mRNA", "2 liều, cách nhau 3-4 tuần", "Miễn phí", "12+ tuổi", 
            "Sốt, đau cơ, mệt mỏi", "95% hiệu quả"));
        vaccineList.add(new Vaccine("COVID-19 (Moderna)", "Phòng ngừa COVID-19", 
            "mRNA", "2 liều, cách nhau 4 tuần", "Miễn phí", "18+ tuổi", 
            "Sốt, đau cơ, mệt mỏi", "94% hiệu quả"));
        vaccineList.add(new Vaccine("COVID-19 (AstraZeneca)", "Phòng ngừa COVID-19", 
            "Vector virus", "2 liều, cách nhau 8-12 tuần", "Miễn phí", "18+ tuổi", 
            "Sốt, đau cơ, mệt mỏi", "70% hiệu quả"));

        // Flu Vaccines
        vaccineList.add(new Vaccine("Cúm mùa (Vaxigrip)", "Phòng ngừa cúm mùa", 
            "Bất hoạt", "1 liều hàng năm", "Trả phí", "6 tháng+ tuổi", 
            "Đau nhẹ tại chỗ tiêm", "60-70% hiệu quả"));
        vaccineList.add(new Vaccine("Cúm mùa (Influvac)", "Phòng ngừa cúm mùa", 
            "Bất hoạt", "1 liều hàng năm", "Trả phí", "6 tháng+ tuổi", 
            "Đau nhẹ tại chỗ tiêm", "60-70% hiệu quả"));

        // Hepatitis Vaccines
        vaccineList.add(new Vaccine("Viêm gan B (Engerix-B)", "Phòng ngừa viêm gan B", 
            "Tái tổ hợp", "3 liều (0, 1, 6 tháng)", "Miễn phí", "Mọi lứa tuổi", 
            "Đau nhẹ tại chỗ tiêm", "95% hiệu quả"));
        vaccineList.add(new Vaccine("Viêm gan A (Havrix)", "Phòng ngừa viêm gan A", 
            "Bất hoạt", "2 liều cách nhau 6-12 tháng", "Trả phí", "12 tháng+ tuổi", 
            "Đau nhẹ tại chỗ tiêm", "95% hiệu quả"));

        // Childhood Vaccines
        vaccineList.add(new Vaccine("BCG", "Phòng ngừa lao", 
            "Sống giảm độc lực", "1 liều", "Miễn phí", "Sơ sinh", 
            "Sưng nhẹ tại chỗ tiêm", "80% hiệu quả"));
        vaccineList.add(new Vaccine("DTP", "Bạch hầu - Ho gà - Uốn ván", 
            "Bất hoạt", "3 liều + nhắc lại", "Miễn phí", "2 tháng+ tuổi", 
            "Sốt nhẹ, quấy khóc", "95% hiệu quả"));
        vaccineList.add(new Vaccine("MMR", "Sởi - Quai bị - Rubella", 
            "Sống giảm độc lực", "2 liều", "Miễn phí", "12 tháng+ tuổi", 
            "Sốt nhẹ, phát ban", "95% hiệu quả"));

        // Other Vaccines
        vaccineList.add(new Vaccine("HPV (Gardasil)", "Ung thư cổ tử cung", 
            "Tái tổ hợp", "2-3 liều", "Miễn phí", "9-26 tuổi", 
            "Đau nhẹ tại chỗ tiêm", "90% hiệu quả"));
        vaccineList.add(new Vaccine("Thủy đậu (Varilrix)", "Phòng ngừa thủy đậu", 
            "Sống giảm độc lực", "2 liều", "Trả phí", "12 tháng+ tuổi", 
            "Sốt nhẹ, phát ban", "90% hiệu quả"));

        filteredVaccines.addAll(vaccineList);
        displayVaccines();
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterVaccines(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterVaccines(String query) {
        filteredVaccines.clear();
        
        if (query.isEmpty()) {
            filteredVaccines.addAll(vaccineList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Vaccine vaccine : vaccineList) {
                if (vaccine.getName().toLowerCase().contains(lowerQuery) ||
                    vaccine.getDisease().toLowerCase().contains(lowerQuery) ||
                    vaccine.getType().toLowerCase().contains(lowerQuery)) {
                    filteredVaccines.add(vaccine);
                }
            }
        }
        
        displayVaccines();
    }

    private void displayVaccines() {
        layoutSearchResults.removeAllViews();
        
        if (filteredVaccines.isEmpty()) {
            TextView tvNoResults = new TextView(this);
            tvNoResults.setText("🔍 Không tìm thấy vaccine nào\n\nHãy thử từ khóa khác");
            tvNoResults.setTextSize(16);
            tvNoResults.setTextColor(getResources().getColor(R.color.text_secondary));
            tvNoResults.setGravity(android.view.Gravity.CENTER);
            tvNoResults.setPadding(32, 64, 32, 64);
            layoutSearchResults.addView(tvNoResults);
            return;
        }
        
        for (Vaccine vaccine : filteredVaccines) {
            View vaccineView = createVaccineView(vaccine);
            layoutSearchResults.addView(vaccineView);
        }
    }

    private View createVaccineView(Vaccine vaccine) {
        View view = getLayoutInflater().inflate(R.layout.item_vaccine_search, null);
        
        TextView tvName = view.findViewById(R.id.tvVaccineName);
        TextView tvDisease = view.findViewById(R.id.tvVaccineDisease);
        TextView tvType = view.findViewById(R.id.tvVaccineType);
        TextView tvDosage = view.findViewById(R.id.tvVaccineDosage);
        TextView tvAge = view.findViewById(R.id.tvVaccineAge);
        TextView tvSideEffects = view.findViewById(R.id.tvVaccineSideEffects);
        TextView tvEffectiveness = view.findViewById(R.id.tvVaccineEffectiveness);
        TextView tvCost = view.findViewById(R.id.tvVaccineCost);
        
        tvName.setText("💉 " + vaccine.getName());
        tvDisease.setText("🦠 " + vaccine.getDisease());
        tvType.setText("🧬 " + vaccine.getType());
        tvDosage.setText("📊 " + vaccine.getDosage());
        tvAge.setText("👶 " + vaccine.getAge());
        tvSideEffects.setText("⚠️ " + vaccine.getSideEffects());
        tvEffectiveness.setText("📈 " + vaccine.getEffectiveness());
        
        // Set cost color
        if (vaccine.getCost().equals("Miễn phí")) {
            tvCost.setText("💰 " + vaccine.getCost());
            tvCost.setTextColor(getResources().getColor(R.color.primary_color));
        } else {
            tvCost.setText("💰 " + vaccine.getCost());
            tvCost.setTextColor(getResources().getColor(R.color.warning_color));
        }
        
        // Set click listener
        view.setOnClickListener(v -> showVaccineDetails(vaccine));
        
        return view;
    }

    private void showVaccineDetails(Vaccine vaccine) {
        String details = "💉 Chi tiết vaccine\n\n" +
                "🏷️ Tên: " + vaccine.getName() + "\n" +
                "🦠 Bệnh phòng: " + vaccine.getDisease() + "\n" +
                "🧬 Loại: " + vaccine.getType() + "\n" +
                "📊 Liều lượng: " + vaccine.getDosage() + "\n" +
                "👶 Độ tuổi: " + vaccine.getAge() + "\n" +
                "⚠️ Tác dụng phụ: " + vaccine.getSideEffects() + "\n" +
                "📈 Hiệu quả: " + vaccine.getEffectiveness() + "\n" +
                "💰 Chi phí: " + vaccine.getCost() + "\n\n" +
                "ℹ️ Lưu ý: Vui lòng tham khảo ý kiến bác sĩ trước khi tiêm chủng.";
        
        Toast.makeText(this, details, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

    // Inner class for Vaccine
    public static class Vaccine {
        private String name;
        private String disease;
        private String type;
        private String dosage;
        private String cost;
        private String age;
        private String sideEffects;
        private String effectiveness;

        public Vaccine(String name, String disease, String type, String dosage, 
                      String cost, String age, String sideEffects, String effectiveness) {
            this.name = name;
            this.disease = disease;
            this.type = type;
            this.dosage = dosage;
            this.cost = cost;
            this.age = age;
            this.sideEffects = sideEffects;
            this.effectiveness = effectiveness;
        }

        // Getters
        public String getName() { return name; }
        public String getDisease() { return disease; }
        public String getType() { return type; }
        public String getDosage() { return dosage; }
        public String getCost() { return cost; }
        public String getAge() { return age; }
        public String getSideEffects() { return sideEffects; }
        public String getEffectiveness() { return effectiveness; }
    }
}