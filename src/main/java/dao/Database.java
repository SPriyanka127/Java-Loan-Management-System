package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
	// URL pattern for database	
	private static String getDatabaseUrl() {
	    return System.getProperty(
	            "app.db.url",
	            "jdbc:sqlite:application.db");
	}
	
	public static Connection getConnection() throws SQLException {
		// DriverManager is the basic service for managing a set of JDBC drivers
		// Can also pass username and password
		return DriverManager.getConnection(getDatabaseUrl());
	}
}
