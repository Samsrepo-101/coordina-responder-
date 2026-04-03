package com.example.respondercoordina;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.respondercoordina.adapters.IncidentAdapter;
import com.example.respondercoordina.models.Report;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity implements IncidentAdapter.OnIncidentClickListener {

    private static final String TAG = "MainActivity";
    private RecyclerView rvIncidents;
    private View layoutEmpty;
    private IncidentAdapter adapter;
    private List<Report> reportList = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TextView tvIncomingCount;
    private ListenerRegistration reportListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        rvIncidents = findViewById(R.id.rvIncidents);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        tvIncomingCount = findViewById(R.id.tvIncomingCount);
        
        rvIncidents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new IncidentAdapter(reportList, this);
        rvIncidents.setAdapter(adapter);

        checkResponderPermissions();
        setupTabs();
        setupBottomNav();
        
        // Initial load
        loadReports("Reported");
    }

    private void checkResponderPermissions() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        db.collection("responders").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Log.w(TAG, "User " + uid + " not found in 'responders' collection.");
                    }
                });
    }

    private void setupTabs() {
        View tabIncoming = findViewById(R.id.tabIncoming);
        View tabActive = findViewById(R.id.tabActive);
        View tabResolved = findViewById(R.id.tabResolved);

        tabIncoming.setOnClickListener(v -> {
            updateTabUI(tabIncoming, tabActive, tabResolved);
            loadReports("Reported");
        });

        tabActive.setOnClickListener(v -> {
            updateTabUI(tabActive, tabIncoming, tabResolved);
            loadReports("En Route", "On Site");
        });

        tabResolved.setOnClickListener(v -> {
            updateTabUI(tabResolved, tabIncoming, tabActive);
            loadReports("Resolved");
        });
    }

    private void updateTabUI(View selected, View... others) {
        selected.setBackgroundResource(R.drawable.bg_tab_selected);
        ((TextView)selected).setTextColor(getResources().getColor(R.color.primary_red));
        
        for (View other : others) {
            other.setBackgroundResource(R.drawable.bg_rounded_card);
            ((TextView)other).setTextColor(getResources().getColor(R.color.text_secondary));
        }
    }

    private void setupBottomNav() {
        findViewById(R.id.navReport).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ReportActivity.class));
        });
        
        findViewById(R.id.navAccount).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AccountActivity.class));
        });
    }

    private void loadReports(String... statuses) {
        if (reportListener != null) reportListener.remove();

        List<String> statusList = new ArrayList<>();
        for (String s : statuses) {
            statusList.add(s);
            statusList.add(s.toLowerCase());
        }

        Log.d(TAG, "Querying statuses: " + statusList);

        Query query = db.collection("reports")
                .whereIn("status", statusList);

        reportListener = query.addSnapshotListener((value, error) -> {
            if (error != null) {
                Log.e(TAG, "Listen failed: " + error.getMessage());
                return;
            }

            reportList.clear();
            if (value != null) {
                Log.d(TAG, "Documents found: " + value.size());
                for (DocumentSnapshot doc : value.getDocuments()) {
                    try {
                        Report report = doc.toObject(Report.class);
                        if (report != null) {
                            report.setReportId(doc.getId());
                            reportList.add(report);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing doc: " + doc.getId(), e);
                    }
                }

                // Sort client-side using getters
                Collections.sort(reportList, (r1, r2) -> {
                    if (r1.getReport_time() == null || r2.getReport_time() == null) return 0;
                    return r2.getReport_time().compareTo(r1.getReport_time());
                });

                if (statuses.length == 1 && statuses[0].equalsIgnoreCase("Reported")) {
                    tvIncomingCount.setText(String.valueOf(reportList.size()));
                }
            }

            adapter.notifyDataSetChanged();
            
            // Toggle empty state visibility
            if (reportList.isEmpty()) {
                layoutEmpty.setVisibility(View.VISIBLE);
                rvIncidents.setVisibility(View.GONE);
            } else {
                layoutEmpty.setVisibility(View.GONE);
                rvIncidents.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (reportListener != null) reportListener.remove();
    }

    @Override
    public void onViewClick(Report report) {
        Intent intent = new Intent(this, IncidentDetailActivity.class);
        intent.putExtra("reportId", report.getReportId());
        startActivity(intent);
    }

    @Override
    public void onAcceptClick(Report report) {
        db.collection("reports").document(report.getReportId())
                .update("status", "En Route", "en_route_time", com.google.firebase.Timestamp.now())
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Incident Accepted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}