package com.example.respondercoordina.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

@IgnoreExtraProperties
public class Report {
    @DocumentId
    private String reportId;
    
    private String user_id;
    private String emergency_type;
    private String location;
    private String reporter_name;
    private String status;
    private String details;
    private String photo_url;
    private Timestamp report_time;
    private Timestamp en_route_time;
    private Timestamp on_site_time;
    private Timestamp resolved_time;

    public Report() {} // Required for Firestore

    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }

    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    @PropertyName("emergency_type")
    public String getEmergency_type() { return emergency_type; }
    @PropertyName("emergency_type")
    public void setEmergency_type(String emergency_type) { this.emergency_type = emergency_type; }

    @PropertyName("location")
    public String getLocation() { return location; }
    @PropertyName("location")
    public void setLocation(String location) { this.location = location; }

    public String getReporter_name() { return reporter_name; }
    public void setReporter_name(String reporter_name) { this.reporter_name = reporter_name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getPhoto_url() { return photo_url; }
    public void setPhoto_url(String photo_url) { this.photo_url = photo_url; }

    @PropertyName("report_time")
    public Timestamp getReport_time() { return report_time; }
    @PropertyName("report_time")
    public void setReport_time(Timestamp report_time) { this.report_time = report_time; }

    public Timestamp getEn_route_time() { return en_route_time; }
    public void setEn_route_time(Timestamp en_route_time) { this.en_route_time = en_route_time; }

    public Timestamp getOn_site_time() { return on_site_time; }
    public void setOn_site_time(Timestamp on_site_time) { this.on_site_time = on_site_time; }

    public Timestamp getResolved_time() { return resolved_time; }
    public void setResolved_time(Timestamp resolved_time) { this.resolved_time = resolved_time; }
}