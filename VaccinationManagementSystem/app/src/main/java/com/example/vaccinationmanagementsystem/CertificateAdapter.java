package com.example.vaccinationmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CertificateAdapter extends RecyclerView.Adapter<CertificateAdapter.CertificateViewHolder> {

    private List<VaccinationRecord> vaccinationRecords;

    public CertificateAdapter(List<VaccinationRecord> vaccinationRecords) {
        this.vaccinationRecords = vaccinationRecords;
    }

    @NonNull
    @Override
    public CertificateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_certificate, parent, false);
        return new CertificateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CertificateViewHolder holder, int position) {
        VaccinationRecord record = vaccinationRecords.get(position);
        holder.bind(record);
    }

    @Override
    public int getItemCount() {
        return vaccinationRecords != null ? vaccinationRecords.size() : 0;
    }

    public void updateData(List<VaccinationRecord> newRecords) {
        this.vaccinationRecords = newRecords;
        notifyDataSetChanged();
    }

    static class CertificateViewHolder extends RecyclerView.ViewHolder {
        private TextView tvVaccineName, tvDate, tvBatchNumber, tvDoseInfo, tvDoctor, tvSideEffects;

        public CertificateViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVaccineName = itemView.findViewById(R.id.tvVaccineName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvBatchNumber = itemView.findViewById(R.id.tvBatchNumber);
            tvDoseInfo = itemView.findViewById(R.id.tvDoseInfo);
            tvDoctor = itemView.findViewById(R.id.tvDoctor);
            tvSideEffects = itemView.findViewById(R.id.tvSideEffects);
        }

        public void bind(VaccinationRecord record) {
            tvVaccineName.setText(record.getVaccineName());
            tvDate.setText("Ngày tiêm: " + record.getVaccinationDate());
            tvBatchNumber.setText("Lô: " + record.getBatchNumber());
            tvDoseInfo.setText("Liều " + record.getDoseNumber() + "/" + record.getTotalDoses());
            tvDoctor.setText("Bác sĩ: " + record.getDoctorName());
            tvSideEffects.setText("Tác dụng phụ: " + record.getSideEffects());
        }
    }
}