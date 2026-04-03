package com.example.respondercoordina.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.respondercoordina.R;
import com.example.respondercoordina.models.Report;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class IncidentAdapter extends RecyclerView.Adapter<IncidentAdapter.ViewHolder> {

    private List<Report> reports;
    private OnIncidentClickListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());

    public interface OnIncidentClickListener {
        void onViewClick(Report report);
        void onAcceptClick(Report report);
    }

    public IncidentAdapter(List<Report> reports, OnIncidentClickListener listener) {
        this.reports = reports;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_incident, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Report report = reports.get(position);
        holder.tvType.setText(report.getEmergency_type());
        holder.tvAddress.setText(report.getLocation());
        holder.tvStatus.setText(report.getStatus());
        
        String timeStr = report.getReport_time() != null ? dateFormat.format(report.getReport_time().toDate()) : "Just now";
        String reporter = report.getReporter_name() != null ? report.getReporter_name() : "User";
        holder.tvTimeReporter.setText(timeStr + " · " + reporter);

        holder.btnView.setOnClickListener(v -> listener.onViewClick(report));
        holder.btnAccept.setOnClickListener(v -> listener.onAcceptClick(report));
        
        if ("Reported".equalsIgnoreCase(report.getStatus())) {
            holder.btnAccept.setVisibility(View.VISIBLE);
        } else {
            holder.btnAccept.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return reports.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvAddress, tvTimeReporter, tvStatus;
        View btnAccept, btnView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvIncidentType);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvTimeReporter = itemView.findViewById(R.id.tvTimeReporter);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnView = itemView.findViewById(R.id.btnView);
        }
    }
}