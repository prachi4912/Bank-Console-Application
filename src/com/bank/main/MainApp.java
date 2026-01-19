package com.bank.main;
import java.sql.Connection;
import java.util.Scanner;

import com.bank.transfer.BankTransfer;
import com.bank.customer.CustomerBulkRegistration;
import com.bank.util.DBConnection;
import com.bank.report.ReportService;

public class MainApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        //  Create DB connection only once
        Connection con = DBConnection.getConnection();

        while (true) {

            System.out.println("\n===== ENHANCED BANK APPLICATION =====");
            System.out.println("1. Create Customer (Bulk)");
            System.out.println("2. Bank Transfer");
            System.out.println("3. Report");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            String input = sc.nextLine();

            if (input.isEmpty()) {
                System.out.println("Choice cannot be empty. Please enter 1 to 4.");
                continue;
            }

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Numbers only allowed.");
                continue;
            }

            switch (choice) {

                case 1:
                    new CustomerBulkRegistration().registerCustomers(sc);
                    break;

                case 2:
                    new BankTransfer().transferAmount(con, sc);
                    break;

                case 3:
                    ReportService rs = new ReportService();
                    rs.generateReport(con, sc);
                    break;
                case 4:
                    System.out.println("Thank You!");
                    sc.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid choice. Select between 1 and 4.");
            }
        }
    }
}

