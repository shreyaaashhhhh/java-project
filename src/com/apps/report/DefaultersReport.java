package com.apps.report;

import com.app.analyzer.CorrelationAnalyzer;   // (only if your defaulters are still inside this analyzer)
import com.apps.io.CsvUtil;
import com.apps.service.Student;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DefaultersReport extends AbstractReport {

    private CorrelationAnalyzer analyzer;

    public DefaultersReport(CorrelationAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    @Override
    public void build() {
        System.out.println("===== DEFAULTERS LIST =====");
        for (Student s : analyzer.getDefaulters()) {
            System.out.println(
                    s.getStudentId() + " | Att: " +
                    s.getAttendancePercent() + " | Marks: " + s.getMarks()
            );
        }
    }

    @Override
    public void export() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"studentId", "attendance%", "marks"});

        for (Student s : analyzer.getDefaulters()) {
            rows.add(new String[]{
                    s.getStudentId(),
                    String.valueOf(s.getAttendancePercent()),
                    String.valueOf(s.getMarks())
            });
        }

        try {
            CsvUtil.writeCsv("defaulters.csv", rows);
            System.out.println("defaulters.csv exported.");
        } catch (IOException e) {
            System.out.println("Error writing defaulters.csv: " + e.getMessage());
        }
    }
}
