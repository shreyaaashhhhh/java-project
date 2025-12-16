package com.apps.app;
import com.app.analyzer.AttendanceAnalyzer;
import com.app.analyzer.MarksAnalyzer;
import com.app.analyzer.CorrelationAnalyzer;
import com.apps.report.CorrelationReport;
import com.apps.report.DefaultersReport;
import com.apps.service.Student;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Map<String, Student> studentMap = new HashMap<>();
        AttendanceAnalyzer attendanceAnalyzer = new AttendanceAnalyzer(studentMap);
        MarksAnalyzer marksAnalyzer = new MarksAnalyzer(studentMap);
        CorrelationAnalyzer correlationAnalyzer = new CorrelationAnalyzer();
        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            System.out.println("===== PERFORMANCE DASHBOARD =====");
            System.out.println("1. Load Attendance Data");
            System.out.println("2. Load Marks Data");
            System.out.println("3. Generate Correlation Report");
            System.out.println("4. Export Defaulters");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            switch (choice) {
                case 1:
                	System.out.println();
                    attendanceAnalyzer.loadAttendance();
                    System.out.println();
                    break;
                case 2:
                	System.out.println();
                    marksAnalyzer.loadMarks();
                    System.out.println();
                    break;
                case 3:
                	System.out.println();
                    correlationAnalyzer.process();
                    new CorrelationReport(correlationAnalyzer).build();
                    System.out.println();
                    break;
                case 4:
                	System.out.println();
                    correlationAnalyzer.process();
                    DefaultersReport dr = new DefaultersReport(correlationAnalyzer);
                    dr.build();
                    dr.export();
                    System.out.println();
                    break;
                case 5:
                    System.out.println("Thanks for Using Us\nExited");
                    System.exit(0);
                default:
                	System.out.println();
                    System.out.println("Invalid choice.");
                    System.out.println();
                    
            }
        } while (choice != 5);

        sc.close();
    }
}
