package com.apps.io;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CsvUtil {

    // Reads a CSV file and skips the first header line
    public static List<String[]> readCsv(String filePath) throws IOException {
        List<String[]> cols = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            // skip header
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                cols.add(parts);
            }
        }
        return cols;
    }

    // Writes rows to CSV (no automatic header)
    public static void writeCsv(String filePath, List<String[]> rows) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String[] row : rows) {
                bw.write(String.join(",", row));
                bw.newLine();
            }
        }
    }
}
