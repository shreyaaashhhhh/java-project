package com.app.analyzer;

import com.apps.io.CsvUtil;
import com.apps.service.Student;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class MarksAnalyzer {

    private Map<String, Student> studentMap;

    public MarksAnalyzer(Map<String, Student> studentMap) {
        this.studentMap = studentMap;
    }

    public void loadMarks() {
        try {
            List<String[]> rows = CsvUtil.readCsv("marks.csv");
            System.out.println("===== MARKS DATA (FWD, JAVA, DM, LSE, DTI) =====");
            for (String[] cols : rows) {
                // row[0]=ID.NO, row[1]=FWD, row[2]=JAVA, row[3]=DM, row[4]=LSE, row[5]=DTI
                String id   = cols[0].trim();
                int fwd     = Integer.parseInt(cols[1].trim());
                int javaM   = Integer.parseInt(cols[2].trim());
                int dm      = Integer.parseInt(cols[3].trim());
                int lse     = Integer.parseInt(cols[4].trim());
                int dti     = Integer.parseInt(cols[5].trim());

                // You can choose one final marks value; here average of all 5:
                int total = fwd + javaM + dm + lse + dti;
                int avgMarks = total / 5;

                Student s = studentMap.get(id);
                if (s == null) {
                    s = new Student(id, "");
                }
                s.setMarks(avgMarks);   // store average to use in correlation
                studentMap.put(id, s);

                // Print all subject marks for this student
                System.out.println(id + " -> FWD:" + fwd
                        + ", JAVA:" + javaM
                        + ", DM:" + dm
                        + ", LSE:" + lse
                        + ", DTI:" + dti
                        + " | Avg: " + avgMarks);
            }
            System.out.println("Marks loaded. Students in map: " + studentMap.size());
        } catch (IOException e) {
            System.out.println("Error reading marks.csv: " + e.getMessage());
        }
    }
}
