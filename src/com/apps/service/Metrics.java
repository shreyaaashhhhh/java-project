package com.apps.service;

public class Metrics {
    private double attendance;
    private int marks;
    private double riskScore;

    public Metrics(double attendance, int marks, double riskScore) {
        this.attendance = attendance;
        this.marks = marks;
        this.riskScore = riskScore;
    }

    public double getAttendance() {
        return attendance;
    }

    public int getMarks() {
        return marks;
    }

    public double getRiskScore() {
        return riskScore;
    }
}
