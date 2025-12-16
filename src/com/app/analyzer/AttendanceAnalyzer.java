package com.app.analyzer;

import com.apps.io.CsvUtil;
import com.apps.service.Student;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class AttendanceAnalyzer {

    private static final int TOTAL_CLASSES = 32;

    private Map<String, Student> studentMap;

    public AttendanceAnalyzer(Map<String, Student> studentMap) {
        this.studentMap = studentMap;
    }

    public void loadAttendance() {
        try {
            List<String[]> rows = CsvUtil.readCsv("attendance.csv");
            System.out.println("===== ATTENDANCE DATA (FWD, JAVA, DM, LSE, DTI) =====");

            for (String[] cols : rows) {
                // row[0]=ID NO., row[1]=FWD, row[2]=JAVA, row[3]=DM, row[4]=LSE, row[5]=DTI
                String id   = cols[0].trim();
                int fwdAtt  = Integer.parseInt(cols[1].trim());
                int javaAtt = Integer.parseInt(cols[2].trim());
                int dmAtt   = Integer.parseInt(cols[3].trim());
                int lseAtt  = Integer.parseInt(cols[4].trim());
                int dtiAtt  = Integer.parseInt(cols[5].trim());

                // percentage for each subject = (attended / 32) * 100
                double fwdPer  = (fwdAtt  * 100.0) / TOTAL_CLASSES;
                double javaPer = (javaAtt * 100.0) / TOTAL_CLASSES;
                double dmPer   = (dmAtt   * 100.0) / TOTAL_CLASSES;
                double lsePer  = (lseAtt  * 100.0) / TOTAL_CLASSES;
                double dtiPer  = (dtiAtt  * 100.0) / TOTAL_CLASSES;

                // overall attendance percentage (average of 5 subjects)
                double avgAttendance =
                        (fwdPer + javaPer + dmPer + lsePer + dtiPer) / 5.0;

                Student s = studentMap.get(id);
                if (s == null) {
                    s = new Student(id, " ");
                }
                s.setAttendancePercent(avgAttendance);  // used later for correlation
                studentMap.put(id, s);

                // print all subject percentages for this student
                System.out.printf(
                        "%s -> FWD: %.2f%%, JAVA: %.2f%%, DM: %.2f%%, LSE: %.2f%%, DTI: %.2f%% | Avg: %.2f%%%n",
                        id, fwdPer, javaPer, dmPer, lsePer, dtiPer, avgAttendance);
            }
            System.out.println("Attendance loaded. Students in map: " + studentMap.size());
        } catch (IOException e) {
            System.out.println("Error reading attendance.csv: " + e.getMessage());
        }
    }
}
