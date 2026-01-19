package com.bank.transfer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class BankTransfer {

    public void transferAmount(Connection con, Scanner sc) {

        try {
            System.out.println("Enter Transfer Details (FromAcc,ToAcc,Amount):");
            String input = sc.nextLine();

            String[] data = input.replaceAll("\\s+", "").split(",");

            if (data.length != 3) {
                System.out.println(" Invalid Input Format");
                System.out.println("Format: FromAcc,ToAcc,Amount");
                return;
            }

            long fromAcc = Long.parseLong(data[0].trim());
            long toAcc = Long.parseLong(data[1].trim());
            double amount = Double.parseDouble(data[2].trim());

            // 🔹 Start Transaction
            con.setAutoCommit(false);

            // 🔹 1️⃣ Check Sender Account
            PreparedStatement psSender =
                    con.prepareStatement("SELECT balance FROM account WHERE account_no=?");
            psSender.setLong(1, fromAcc);
            ResultSet rsSender = psSender.executeQuery();

            if (!rsSender.next()) {
                System.out.println(" Invalid Sender Account Number");
                con.rollback();
                return;
            }

            double senderBalance = rsSender.getDouble("balance");

            // 🔹 2️⃣ Check Receiver Account
            PreparedStatement psReceiver =
                    con.prepareStatement("SELECT balance FROM account WHERE account_no=?");
            psReceiver.setLong(1, toAcc);
            ResultSet rsReceiver = psReceiver.executeQuery();

            if (!rsReceiver.next()) {
                System.out.println("❌ Invalid Receiver Account Number");
                con.rollback();
                return;
            }

            // 🔹 3️⃣ Balance Check
            if (senderBalance < amount) {
                System.out.println("❌ Insufficient Balance");
                con.rollback();
                return;
            }

            // 🔹 4️⃣ Deduct Sender Balance
            PreparedStatement psDeduct =
                    con.prepareStatement("UPDATE account SET balance = balance - ? WHERE account_no=?");
            psDeduct.setDouble(1, amount);
            psDeduct.setLong(2, fromAcc);
            psDeduct.executeUpdate();

            // 🔹 5️⃣ Add Receiver Balance
            PreparedStatement psAdd =
                    con.prepareStatement("UPDATE account SET balance = balance + ? WHERE account_no=?");
            psAdd.setDouble(1, amount);
            psAdd.setLong(2, toAcc);
            psAdd.executeUpdate();

            // 🔹 6️⃣ Insert Transaction Record
            PreparedStatement psTxn =
                    con.prepareStatement(
                            "INSERT INTO transaction_details(from_account, to_account, amount, status) VALUES (?,?,?,?)");
            psTxn.setLong(1, fromAcc);
            psTxn.setLong(2, toAcc);
            psTxn.setDouble(3, amount);
            psTxn.setString(4, "SUCCESS");
            psTxn.executeUpdate();

            // 🔹 Commit Transaction
            con.commit();

            System.out.println("✅ Transfer Successful");
            System.out.println("🔙 Back to Main Menu");

        } catch (Exception e) {
            try {
                con.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            System.out.println("❌ Transfer Failed");
            e.printStackTrace();
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}