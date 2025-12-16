package com.wipro.candidate.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {

    public static Connection getDBConn() throws SQLException, ClassNotFoundException {

        // Load MySQL JDBC Driver
        Class.forName("com.mysql.cj.jdbc.Driver");

        // Database connection details
        String url = "jdbc:mysql://localhost:3306/candidate-management-system-db";
        String user = "root";
        String password = "";

        // Establish and return connection
        Connection con = DriverManager.getConnection(url, user, password);
        return con;
    }
}
