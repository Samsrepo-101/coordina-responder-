package com.example.respondercoordina;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ReportActivity extends AppCompatActivity {

    private Spinner spinnerType;
    private EditText etAddress, etDetails;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        spinnerType = findViewById(R.id.spinnerType);
        etAddress = findViewById(R.id.etReportAddress);
        etDetails = findViewById(R.id.etReportDetails);

        String[] types = {"Fire Emergency", "Medical Emergency", "Road Accident", "Natural Disaster", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        findViewById(R.id.btnSubmitReport).setOnClickListener(v -> submitReport());

        setupBottomNav();
    }

    private void submitReport() {
        String type = spinnerType.getSelectedItem().toString();
        String address = etAddress.getText().toString().trim();
        String details = etDetails.getText().toString().trim();

        if (address.isEmpty() || details.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> report = new HashMap<>();
        report.put("emergency_type", type);
        report.put("location", address);
        report.put("details", details);
        report.put("status", "Reported");
        report.put("report_time", Timestamp.now());
        report.put("user_id", mAuth.getUid());
        report.put("reporter_name", "Responder (Internal)");

        db.collection("reports")
                .add(report)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(ReportActivity.this, "Internal report submitted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(ReportActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void setupBottomNav() {
        findViewById(R.id.navHomeR).setOnClickListener(v -> {
            startActivity(new Intent(ReportActivity.this, MainActivity.class));
            finish();
        });

        findViewById(R.id.navAccountR).setOnClickListener(v -> {
            startActivity(new Intent(ReportActivity.this, AccountActivity.class));
            finish();
        });
    }
}