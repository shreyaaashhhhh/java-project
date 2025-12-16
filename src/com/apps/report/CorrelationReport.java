package com.apps.report;

import com.app.analyzer.CorrelationAnalyzer;

public class CorrelationReport extends AbstractReport {

    private CorrelationAnalyzer analyzer;

    public CorrelationReport(CorrelationAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    @Override
    public void build() {
        System.out.println("===== STUDENT CORRELATION REPORT =====");
        System.out.println("This will compute correlation for each student (across subjects).");
        System.out.println("Then it will export the output to: student_correlation.txt");
        System.out.println();
    }

    @Override
    public void export() {
        // This method should generate the txt file
        analyzer.process();  // loads attendance+marks and writes student_correlation.txt
    }
}
