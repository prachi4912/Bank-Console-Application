package com.bank.report;
import java.sql.Connection;
import java.util.Scanner;

public class ReportService {

    public void generateReport(Connection con, Scanner sc) {

        if (con == null) {
            System.out.println(" Database connection not available.");
            return;
        }

        System.out.print("Enter report format (XLSX / PDF): ");
        String format = sc.nextLine().trim().toUpperCase();

        try {
            if (format.equals("XLSX")) {
                ExcelReportGenerator excelReportGenerator = new ExcelReportGenerator();
                excelReportGenerator.generate(con);
                System.out.println("Excel Report Generated Successfully");
            }
            else if (format.equals("PDF")) {
                PdfReportGenerator pdf = new PdfReportGenerator();
                pdf.generate(con);
                System.out.println("PDF Report Generated Successfully");
            }
            else {
                System.out.println(" Invalid format selected");
            }
        }
        catch (Exception e) {
            System.out.println(" Report generation failed");
            System.out.println("Reason: " + e.getMessage());
        }

        System.out.println("Back to Main Menu");
    }
}