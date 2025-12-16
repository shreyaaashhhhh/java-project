package com.app.analyzer;

import com.apps.io.CsvUtil;
import com.apps.service.Student;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class CorrelationAnalyzer {

    private static final int TOTAL_CLASSES = 32;

    // Thresholds (ONLY attendance + marks, NOT correlation)
    private static final double GOOD_MIN_ATT = 75.0;
    private static final double GOOD_MIN_MARKS = 60.0;

    private static final double AVG_MIN_ATT = 60.0;
    private static final double AVG_MIN_MARKS = 40.0;

    // studentId -> per-subject attendance percentages [FWD, JAVA, DM, LSE, DTI]
    private final Map<String, double[]> attendanceMap = new HashMap<>();
    // studentId -> per-subject marks [FWD, JAVA, DM, LSE, DTI]
    private final Map<String, double[]> marksMap = new HashMap<>();

    // For DefaultersReport (filled from averages)
    private final List<Student> defaulters = new ArrayList<>();

    // Sorted groups
    private final List<StudentStat> goodStudents = new ArrayList<>();
    private final List<StudentStat> averageStudents = new ArrayList<>();
    private final List<StudentStat> badStudents = new ArrayList<>();

    public void process() {
        try {
            loadAttendance();
            loadMarks();

            computeDefaulters();              // defaulters still works
            computeAndSortGroups();           // GOOD/AVG/BAD + sorting (no Comparator)
            exportStudentCorrelations();      // still exports correlation file (optional)
            exportGroupedStudentsReport();    // exports 3 sections sorted by att+marks

        } catch (IOException e) {
            System.out.println("Error while processing: " + e.getMessage());
        }
    }

    private void loadAttendance() throws IOException {
        // attendance.csv: ID NO.,FWD,JAVA,DM,LSE,DTI (classes attended out of 32)
        List<String[]> rows = CsvUtil.readCsv("attendance.csv");
        for (String[] row : rows) {
            String id = row[0].trim();

            int fwd  = Integer.parseInt(row[1].trim());
            int java = Integer.parseInt(row[2].trim());
            int dm   = Integer.parseInt(row[3].trim());
            int lse  = Integer.parseInt(row[4].trim());
            int dti  = Integer.parseInt(row[5].trim());

            double fwdPer  = fwd  * 100.0 / TOTAL_CLASSES;
            double javaPer = java * 100.0 / TOTAL_CLASSES;
            double dmPer   = dm   * 100.0 / TOTAL_CLASSES;
            double lsePer  = lse  * 100.0 / TOTAL_CLASSES;
            double dtiPer  = dti  * 100.0 / TOTAL_CLASSES;

            attendanceMap.put(id, new double[]{fwdPer, javaPer, dmPer, lsePer, dtiPer});
        }
        System.out.println("Attendance rows: " + attendanceMap.size());
    }

    private void loadMarks() throws IOException {
        // marks.csv: ID.NO,FWD,JAVA,DM,LSE,DTI (marks)
        List<String[]> rows = CsvUtil.readCsv("marks.csv");
        for (String[] row : rows) {
            String id = row[0].trim();

            double fwd  = Double.parseDouble(row[1].trim());
            double java = Double.parseDouble(row[2].trim());
            double dm   = Double.parseDouble(row[3].trim());
            double lse  = Double.parseDouble(row[4].trim());
            double dti  = Double.parseDouble(row[5].trim());

            marksMap.put(id, new double[]{fwd, java, dm, lse, dti});
        }
        System.out.println("Marks rows: " + marksMap.size());
    }

    // Defaulters list (unchanged)
    private void computeDefaulters() {
        defaulters.clear();
        
        // simple rule: average attendance < 75 OR avg marks < 40
        for (String id : intersection(attendanceMap.keySet(), marksMap.keySet())) {
            double[] att = attendanceMap.get(id);
            double[] mk  = marksMap.get(id);

            double avgAtt = average(att);
            double avgMk  = average(mk);

            if (avgAtt < 75.0 || avgMk < 40.0) {
                Student s = new Student(id, "");
                s.setAttendancePercent(avgAtt);
                s.setMarks((int) Math.round(avgMk));
                defaulters.add(s);
            }
        }
    }
    // GOOD / AVERAGE / BAD based ONLY on AvgAtt + AvgMarks, then sort (no Comparator)
    private void computeAndSortGroups() {
        goodStudents.clear();
        averageStudents.clear();
        badStudents.clear();

        for (String id : intersection(attendanceMap.keySet(), marksMap.keySet())) {
            double[] att = attendanceMap.get(id);
            double[] mk  = marksMap.get(id);

            double avgAtt = average(att);
            double avgMk  = average(mk);

            StudentStat st = new StudentStat(id, avgAtt, avgMk);

            if (avgAtt >= GOOD_MIN_ATT && avgMk >= GOOD_MIN_MARKS) {
                goodStudents.add(st);
            } else if (avgAtt >= AVG_MIN_ATT && avgMk >= AVG_MIN_MARKS) {
                averageStudents.add(st);
            } else {
                badStudents.add(st);
            }
        }

        // Manual sort each list: AvgAttendance DESC, AvgMarks DESC, ID ASC
        bubbleSortByAttendanceAndMarks(goodStudents);
        bubbleSortByAttendanceAndMarks(averageStudents);
        bubbleSortByAttendanceAndMarks(badStudents);
    }

    // Bubble sort for ArrayList (no Comparator, no Collections.sort)
    private void bubbleSortByAttendanceAndMarks(List<StudentStat> list) {
        int n = list.size();
        boolean swapped;

        // classic bubble sort: keep passing until no swaps [web:513][web:514]
        do {
            swapped = false;
            for (int i = 0; i < n - 1; i++) {
                StudentStat a = list.get(i);
                StudentStat b = list.get(i + 1);

                // if a should come AFTER b in our desired order, swap them
                if (shouldSwap(a, b)) {
                    list.set(i, b);
                    list.set(i + 1, a);
                    swapped = true;
                }
            }
            n--; // small optimization: last element settles each pass
        } while (swapped);
    }
    // Return true if we need to swap (a,b) to achieve:
    // AvgAttendance DESC, AvgMarks DESC, ID ASC
    private boolean shouldSwap(StudentStat a, StudentStat b) {
        if (a.avgAttendance < b.avgAttendance) return true;
        if (a.avgAttendance > b.avgAttendance) return false;

        if (a.avgMarks < b.avgMarks) return true;
        if (a.avgMarks > b.avgMarks) return false;

        // For same attendance & marks, sort by ID ascending
        return a.id.compareTo(b.id) > 0;
    }

    // Correlation export can remain (even if groups don't use it)
    private void exportStudentCorrelations() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("student_correlation.txt"))) {
            bw.write("ID,Correlation(attendance_vs_marks_across_subjects)");
            bw.write(
                    "This project checks whether attendance and marks move together for each student (subject-wise).\n" + 
                    "We calculate correlation r, which is always between -1 and +1.\n" + 
                    "If r is close to +1: higher attendance usually means higher marks (strong positive link).\n" + 
                    "If r is close to -1: higher attendance usually means lower marks (strong negative link).\n" + 
                    "If r is near 0: attendance is not a reliable predictor of marks (weak/no linear link).\n" + 
                    "Bottom line: r tells the direction and strength of the linear relationship—no guessing, only numbers.\n" 
            );
            bw.newLine();

            for (String id : intersection(attendanceMap.keySet(), marksMap.keySet())) {
                double[] att = attendanceMap.get(id);
                double[] mk  = marksMap.get(id);
                double corr = computeCorrelation(att, mk);

                bw.write(id + "," + String.format(Locale.US, "%.4f", corr));
                bw.newLine();
            }
        }
        System.out.println("student_correlation.txt exported.");
    }

    // Export the 3 sections
    private void exportGroupedStudentsReport() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("student_groups.txt"))) {
            writeGroup(bw, "GOOD STUDENTS (Sorted by AvgAtt, AvgMarks)", goodStudents);
            writeGroup(bw, "AVERAGE STUDENTS (Sorted by AvgAtt, AvgMarks)", averageStudents);
            writeGroup(bw, "BAD STUDENTS (Sorted by AvgAtt, AvgMarks)", badStudents);
        }
        System.out.println("student_groups.txt exported.");
    }

    private void writeGroup(BufferedWriter bw, String title, List<StudentStat> list) throws IOException {
        bw.write("===== " + title + " =====");
        bw.newLine();

        if (list.isEmpty()) {
            bw.write("(none)");
            bw.newLine();
        } else {
        	for (StudentStat s : list) {
        	    bw.write("ID: " + s.id + " | AvgAtt: " + s.avgAttendance + "% | AvgMarks: " + s.avgMarks);
        	    bw.newLine();
        	}

        }
        bw.newLine();
    }

    // correlation 
    private double computeCorrelation(double[] x, double[] y) {
        int n = x.length;
        if (n != y.length || n < 2) return 0.0;
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0, sumY2 = 0;
        for (int i = 0; i < n; i++) {
            double xi = x[i], yi = y[i];
            sumX  += xi;
            sumY  += yi;
            sumXY += xi * yi;
            sumX2 += xi * xi;
            sumY2 += yi * yi;
        }
        double numerator = n * sumXY - sumX * sumY;
        double denominator = Math.sqrt((n * sumX2 - sumX * sumX) *
                                       (n * sumY2 - sumY * sumY));
        return (denominator == 0) ? 0.0 : (numerator / denominator);
    }

    private static double average(double[] a) {
        double s = 0;
        for (double v : a) s += v;
        return a.length == 0 ? 0.0 : s / a.length;
    }

    private static <T> Set<T> intersection(Set<T> a, Set<T> b) {
        Set<T> out = new HashSet<>(a);
        out.retainAll(b);
        return out;
    }

    // For DefaultersReport
    public List<Student> getDefaulters() {
        return defaulters;
    }

    // Optional getters (if you want these lists in other reports/classes)
    public List<String> getGoodStudentIds() {
        List<String> ids = new ArrayList<>();
        for (StudentStat s : goodStudents) ids.add(s.id);
        return ids;
    }

    public List<String> getAverageStudentIds() {
        List<String> ids = new ArrayList<>();
        for (StudentStat s : averageStudents) ids.add(s.id);
        return ids;
    }

    public List<String> getBadStudentIds() {
        List<String> ids = new ArrayList<>();
        for (StudentStat s : badStudents) ids.add(s.id);
        return ids;
    }

    // Small internal struct (NO correlation stored here)
    private static class StudentStat {
        String id;
        double avgAttendance;
        double avgMarks;

        StudentStat(String id, double avgAttendance, double avgMarks) {
            this.id = id;
            this.avgAttendance = avgAttendance;
            this.avgMarks = avgMarks;
        }
    }
}
