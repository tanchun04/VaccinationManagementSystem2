package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class VaccineAdapter extends RecyclerView.Adapter<VaccineAdapter.VaccineViewHolder> {

    private List<Vaccine> vaccineList;
    private VaccineManagementActivity activity;

    public VaccineAdapter(List<Vaccine> vaccineList, VaccineManagementActivity activity) {
        this.vaccineList = vaccineList;
        this.activity = activity;
    }

    @NonNull
    @Override
    public VaccineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vaccine, parent, false);
        return new VaccineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VaccineViewHolder holder, int position) {
        Vaccine vaccine = vaccineList.get(position);
        holder.bind(vaccine);
    }

    @Override
    public int getItemCount() {
        return vaccineList.size();
    }

    public static class VaccineViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName, tvManufacturer, tvStock, tvPrice, tvDescription;

        public VaccineViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvVaccineName);
            tvManufacturer = itemView.findViewById(R.id.tvManufacturer);
            tvStock = itemView.findViewById(R.id.tvStock);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }

        public void bind(Vaccine vaccine) {
            tvName.setText(vaccine.getName());
            tvManufacturer.setText("NSX: " + vaccine.getManufacturer());
            tvStock.setText("Tồn kho: " + vaccine.getStockQuantity() + " liều");
            tvPrice.setText("Giá: " + String.format("%,.0f VNĐ", vaccine.getPrice()));
            tvDescription.setText(vaccine.getDescription());
        }
    }
}