package com.bank.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static Connection con = null;

    public static Connection getConnection() {

        try {
            if (con == null || con.isClosed()) {

                // Load MySQL JDBC Driver
                Class.forName("com.mysql.cj.jdbc.Driver");

                // Create MySQL Connection
                con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/bank_app?useSSL=false&serverTimezone=UTC",
                        "root",
                        "root"
                );
            }
        } catch (ClassNotFoundException e) {
            System.out.println(" MySQL Driver not found");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println(" Database connection failed");
            e.printStackTrace();
        }

        return con;
    }
}