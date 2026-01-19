package com.bank.report;
import java.io.FileOutputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelReportGenerator {

    public void generate(Connection con) throws Exception {

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Customer Accounts");

        // ===== Styles =====
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        CellStyle redFont = workbook.createCellStyle();
        Font rf = workbook.createFont();
        rf.setColor(IndexedColors.RED.getIndex());
        redFont.setFont(rf);

        CellStyle greenFont = workbook.createCellStyle();
        Font gf = workbook.createFont();
        gf.setColor(IndexedColors.GREEN.getIndex());
        greenFont.setFont(gf);

        CellStyle yellowRow = workbook.createCellStyle();
        yellowRow.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        yellowRow.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // ===== Header =====
        Row header = sheet.createRow(0);
        String[] cols = {
                "S.No", "Customer Name", "Account No",
                "Balance", "Last Updated", "Last Transaction"
        };

        for (int i = 0; i < cols.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(cols[i]);
            cell.setCellStyle(headerStyle);
        }

        // ===== SQL (FIXED with alias) =====
        String sql = """
            SELECT 
                c.NAME AS customer_name,
                a.account_no,
                a.balance,
                a.last_updated,
                a.last_transaction
            FROM customer c
            JOIN account a ON c.ID = a.customer_id
        """;

        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        int rowNum = 1;
        int sno = 1;

        while (rs.next()) {
            Row row = sheet.createRow(rowNum++);

            double balance = rs.getDouble("balance");
            String txn = rs.getString("last_transaction");

            // 🔹 Create all cells FIRST
            for (int i = 0; i < cols.length; i++) {
                row.createCell(i);
            }

            if (balance < 10000) {
                for (int i = 0; i < cols.length; i++) {
                    row.getCell(i).setCellStyle(yellowRow);
                }
            }

            row.getCell(0).setCellValue(sno++);
            row.getCell(1).setCellValue(rs.getString("customer_name"));
            row.getCell(2).setCellValue(rs.getLong("account_no"));
            row.getCell(3).setCellValue(balance);

            Timestamp ts = rs.getTimestamp("last_updated");
            row.getCell(4).setCellValue(ts == null ? "N/A" : ts.toString());

            Cell txnCell = row.getCell(5);
            txnCell.setCellValue(txn);

            if ("WITHDRAWN".equalsIgnoreCase(txn)) {
                txnCell.setCellStyle(redFont);
            } else {
                txnCell.setCellStyle(greenFont);
            }
        }

        for (int i = 0; i < cols.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // ===== Save =====
        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MMM-dd-HH-mm-ss"));

        String path = "Customer Account Details_" + time + ".xlsx";

        try (FileOutputStream fos = new FileOutputStream(path)) {
            workbook.write(fos);
        }
        workbook.close();

        System.out.println("Excel Report saved at: " + path);
    }
}
