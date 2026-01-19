package com.bank.report;
import java.io.FileOutputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class PdfReportGenerator {

    public void generate(Connection con) throws Exception {

        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MMM-dd-HH-mm-ss"));

        String path = "Customer Account Details_" + time + ".pdf";

        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, new FileOutputStream(path));
        doc.open();

        // ===== TITLE =====
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
        Paragraph title = new Paragraph("Customer Account PDF Report\n\n", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);

        // ===== TABLE =====
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1f, 3f, 3f, 2f, 3f, 3f});

        Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        String[] headers = {
                "S.No", "Customer Name", "Account No",
                "Balance", "Last Updated", "Last Transaction"
        };

        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        // ===== SQL (FIXED) =====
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

        int sno = 1, rowCount = 0;
        int totalAccounts = 0, lowBalanceCount = 0;
        double totalBalance = 0;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rowCount++;
                totalAccounts++;

                double bal = rs.getDouble("balance");
                totalBalance += bal;
                if (bal < 10000) lowBalanceCount++;

                String txn = rs.getString("last_transaction");
                if (txn == null) txn = "N/A";

                Timestamp ts = rs.getTimestamp("last_updated");
                String lastUpdated = (ts == null) ? "N/A" : ts.toString();

                BaseColor rowColor = bal < 10000
                        ? new BaseColor(255, 245, 200)
                        : BaseColor.WHITE;

                BaseColor txnColor =
                        "WITHDRAWN".equalsIgnoreCase(txn)
                                ? BaseColor.RED
                                : BaseColor.GREEN;

                table.addCell(cell(String.valueOf(sno++), rowColor));
                table.addCell(cell(rs.getString("customer_name"), rowColor));
                table.addCell(cell(String.valueOf(rs.getLong("account_no")), rowColor));
                table.addCell(cell(String.format("%.2f", bal), rowColor));
                table.addCell(cell(lastUpdated, rowColor));

                PdfPCell tcell = new PdfPCell(
                        new Phrase(txn,
                                new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, txnColor))
                );
                tcell.setBackgroundColor(rowColor);
                tcell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(tcell);
            }
        }

        System.out.println("Rows fetched for PDF: " + rowCount);

        if (rowCount == 0) {
            doc.add(new Paragraph("No records found in database."));
        } else {
            doc.add(table);

            doc.add(new Paragraph("\nREPORT SUMMARY",
                    new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD)));
            doc.add(new Paragraph("Total Accounts : " + totalAccounts));
            doc.add(new Paragraph("Total Balance  : ₹ " + String.format("%.2f", totalBalance)));
            doc.add(new Paragraph("Low Balance Accounts (<10000) : " + lowBalanceCount));
            doc.add(new Paragraph("Generated On : " + LocalDateTime.now()));
        }

        doc.close();
        System.out.println("PDF Report saved at: " + path);
    }

    private PdfPCell cell(String text, BaseColor bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }
}