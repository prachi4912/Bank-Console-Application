package com.bank.customer;

import java.io.File;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Random;
import java.util.Scanner;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.bank.util.DBConnection;

public class CustomerBulkRegistration {

    public void registerCustomers(Scanner sc) {

        System.out.println("Enter Customer Bulk Registration Input File Location:");
        String filePath = sc.nextLine();

        System.out.println("Path entered = " + filePath);

        try {
            FileInputStream fis = new FileInputStream(new File(filePath));
            Workbook workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheetAt(0);

            Iterator<Row> rowIterator = sheet.iterator();
            rowIterator.next(); // skip header

            Connection con = DBConnection.getConnection();

            System.out.println("Reading Excel Data...");

            while (rowIterator.hasNext()) {

                Row row = rowIterator.next();

                String name = getStringCell(row.getCell(0));
                String dob = getDateCell(row.getCell(1)); // yyyy-MM-dd
                String email = getStringCell(row.getCell(2));
                String phone = getStringCell(row.getCell(3)).replaceAll("\\s+", "");
                double balance = getNumericCell(row.getCell(4));

                //  Insert into CUSTOMER table
                String custSql =
                        "INSERT INTO customer(name, dob, email, phone) VALUES (?,?,?,?)";

                PreparedStatement psCust =
                        con.prepareStatement(custSql, Statement.RETURN_GENERATED_KEYS);

                psCust.setString(1, name);
                psCust.setString(2, dob);
                psCust.setString(3, email);
                psCust.setString(4, phone);
                psCust.executeUpdate();

                // get generated customer_id
                ResultSet rs = psCust.getGeneratedKeys();
                int customerId = 0;
                if (rs.next()) {
                    customerId = rs.getInt(1);
                }

                //  Generate Account Number
                long accountNo = generateAccountNumber();

                //  Insert into ACCOUNT table
                String accSql =
                        "INSERT INTO account(account_no, customer_id, balance) VALUES (?,?,?)";

                PreparedStatement psAcc = con.prepareStatement(accSql);
                psAcc.setLong(1, accountNo);
                psAcc.setInt(2, customerId);
                psAcc.setDouble(3, balance);
                psAcc.executeUpdate();

                System.out.println(
                        "Inserted -> " + name +
                        " | AccNo: " + accountNo +
                        " | Balance: " + balance
                );
            }

            workbook.close();
            fis.close();

            System.out.println(" Excel file processed & data inserted successfully.");

        } catch (Exception e) {
            System.out.println(" Error while processing Excel / DB");
            e.printStackTrace();
        }
    }

    // ================= HELPER METHODS =================

    private long generateAccountNumber() {
        Random r = new Random();
        return 100000000000L + Math.abs(r.nextLong() % 900000000000L);
    }

    private String getStringCell(Cell cell) {
        if (cell == null) return "";

        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        }

        if (cell.getCellType() == CellType.NUMERIC) {
            return new DecimalFormat("0").format(cell.getNumericCellValue());
        }

        return "";
    }

    private double getNumericCell(Cell cell) {
        if (cell == null) return 0.0;

        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }

        if (cell.getCellType() == CellType.STRING) {
            return Double.parseDouble(cell.getStringCellValue().trim());
        }

        return 0.0;
    }

    // FIXED DOB METHOD (handles Excel + String dates)
    private String getDateCell(Cell cell) {

        if (cell == null) return "";

        try {
            // Excel numeric date
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                Date date = cell.getDateCellValue();
                return new SimpleDateFormat("yyyy-MM-dd").format(date);
            }

            // String date like 01-30-2018
            if (cell.getCellType() == CellType.STRING) {
                Date date = new SimpleDateFormat("MM-dd-yyyy")
                        .parse(cell.getStringCellValue().trim());
                return new SimpleDateFormat("yyyy-MM-dd").format(date);
            }

        } catch (Exception e) {
            System.out.println("Invalid DOB format");
        }

        return "";
    }
}