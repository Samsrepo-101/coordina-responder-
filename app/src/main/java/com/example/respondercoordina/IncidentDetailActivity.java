package com.example.respondercoordina;

import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.respondercoordina.models.Report;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IncidentDetailActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String reportId;
    private TextView tvTitle, tvId, tvStatusBadge, tvTypeLarge, tvAddressDetail, tvTimeDetail, tvReporterName, tvDescription;
    private TextView timeReported, timeEnRoute, timeOnSite, timeResolved;
    private View line1, line2, line3;
    private View dot1, dot2, dot3, dot4;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incident_detail);

        db = FirebaseFirestore.getInstance();
        reportId = getIntent().getStringExtra("reportId");

        if (reportId == null) {
            finish();
            return;
        }

        initViews();
        loadReportDetails();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        tvId = findViewById(R.id.tvIncidentId);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvTypeLarge = findViewById(R.id.tvTypeLarge);
        tvAddressDetail = findViewById(R.id.tvAddressDetail);
        tvTimeDetail = findViewById(R.id.tvTimeDetail);
        tvReporterName = findViewById(R.id.tvReporterName);
        tvDescription = findViewById(R.id.tvDescription);

        timeReported = findViewById(R.id.time_reported);
        timeEnRoute = findViewById(R.id.time_en_route);
        timeOnSite = findViewById(R.id.time_on_site);
        timeResolved = findViewById(R.id.time_resolved);

        line1 = findViewById(R.id.line1);
        line2 = findViewById(R.id.line2);
        line3 = findViewById(R.id.line3);

        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        dot4 = findViewById(R.id.dot4);
    }

    private void loadReportDetails() {
        db.collection("reports").document(reportId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null || !snapshot.exists()) return;

                    Report report = snapshot.toObject(Report.class);
                    if (report != null) {
                        updateUI(report);
                    }
                });
    }

    private void updateUI(Report report) {
        if (tvTitle != null) tvTitle.setText(report.getEmergency_type() + " Emergency");
        tvId.setText("ID: " + (reportId.length() > 8 ? reportId.substring(0, 8) : reportId));
        tvStatusBadge.setText(report.getStatus());
        tvTypeLarge.setText(report.getEmergency_type());
        tvAddressDetail.setText(report.getLocation());
        tvDescription.setText(report.getDetails());

        if (report.getReport_time() != null) {
            tvTimeDetail.setText(dateFormat.format(report.getReport_time().toDate()));
            timeReported.setText(formatTimeOnly(report.getReport_time().toDate()));
        }

        if (report.getEn_route_time() != null) {
            timeEnRoute.setText(formatTimeOnly(report.getEn_route_time().toDate()));
        }
        if (report.getOn_site_time() != null) {
            timeOnSite.setText(formatTimeOnly(report.getOn_site_time().toDate()));
        }
        if (report.getResolved_time() != null) {
            timeResolved.setText(formatTimeOnly(report.getResolved_time().toDate()));
        }

        loadReporterName(report.getUser_id());
        updateTimeline(report.getStatus());
        updateActionButton(report.getStatus());
    }

    private String formatTimeOnly(Date date) {
        return DateUtils.formatDateTime(this, date.getTime(), DateUtils.FORMAT_SHOW_TIME);
    }

    private void loadReporterName(String userId) {
        if (userId == null) {
            tvReporterName.setText("Anonymous");
            return;
        }
        db.collection("users").document(userId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("fullName");
                        tvReporterName.setText(name != null ? name : "User");
                    } else {
                        tvReporterName.setText("User");
                    }
                })
                .addOnFailureListener(e -> tvReporterName.setText("User"));
    }

    private void updateTimeline(String status) {
        if (status == null) return;
        
        int red = getResources().getColor(R.color.primary_red);
        int grey = getResources().getColor(R.color.divider_color);

        // Reset
        dot1.setBackgroundResource(R.drawable.bg_button_primary);
        dot2.setBackgroundResource(R.drawable.bg_rounded_card);
        dot3.setBackgroundResource(R.drawable.bg_rounded_card);
        dot4.setBackgroundResource(R.drawable.bg_rounded_card);
        line1.setBackgroundColor(grey);
        line2.setBackgroundColor(grey);
        line3.setBackgroundColor(grey);

        // Cumulative logic matching your other app's behavior
        if (status.equalsIgnoreCase("En Route") || status.equalsIgnoreCase("On Site") || status.equalsIgnoreCase("Resolved")) {
            line1.setBackgroundColor(red);
            dot2.setBackgroundResource(R.drawable.bg_button_primary);
        }
        if (status.equalsIgnoreCase("On Site") || status.equalsIgnoreCase("Resolved")) {
            line2.setBackgroundColor(red);
            dot3.setBackgroundResource(R.drawable.bg_button_primary);
        }
        if (status.equalsIgnoreCase("Resolved")) {
            line3.setBackgroundColor(red);
            dot4.setBackgroundResource(R.drawable.bg_button_primary);
        }
    }

    private void updateActionButton(String status) {
        View bottomAction = findViewById(R.id.bottomAction);
        if (bottomAction == null) return;
        
        TextView btnText = (TextView) ((android.view.ViewGroup)bottomAction).getChildAt(0);
        
        if (status == null) {
            bottomAction.setVisibility(View.GONE);
            return;
        }

        bottomAction.setVisibility(View.VISIBLE);

        if (status.equalsIgnoreCase("Reported")) {
            btnText.setText("Accept & Deploy");
            btnText.setOnClickListener(v -> updateStatus("En Route", "en_route_time"));
        } else if (status.equalsIgnoreCase("En Route")) {
            btnText.setText("Arrived On Site");
            btnText.setOnClickListener(v -> updateStatus("On Site", "on_site_time"));
        } else if (status.equalsIgnoreCase("On Site")) {
            btnText.setText("Mark as Resolved");
            btnText.setOnClickListener(v -> updateStatus("Resolved", "resolved_time"));
        } else {
            bottomAction.setVisibility(View.GONE);
        }
    }

    private void updateStatus(String newStatus, String timeField) {
        db.collection("reports").document(reportId)
                .update("status", newStatus, timeField, Timestamp.now())
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show());
    }
}