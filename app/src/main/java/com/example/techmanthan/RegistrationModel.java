package com.example.techmanthan;

public class RegistrationModel {
    private String studentName, eventTitle, paymentStatus, branch;

    public RegistrationModel() {} // Required for Firebase

    public RegistrationModel(String studentName, String eventTitle, String paymentStatus, String branch) {
        this.studentName = studentName;
        this.eventTitle = eventTitle;
        this.paymentStatus = paymentStatus;
        this.branch = branch;
    }

    public String getStudentName() { return studentName; }
    public String getEventTitle() { return eventTitle; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getBranch() { return branch; }
}