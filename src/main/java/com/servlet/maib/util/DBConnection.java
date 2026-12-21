package com.servlet.maib.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
	private static final String URL = ConfigLoader.get("db.url");
	private static final String USERNAME_STRING = ConfigLoader.get("db.username");
	private static final String PASSWORD_STRING = ConfigLoader.get("db.password");

	private DBConnection() {

	}

	public static Connection getConnection() throws SQLException {

		try {
			Class.forName(ConfigLoader.get("db.driver"));
		} catch (ClassNotFoundException e) {
			throw new SQLException("MySQL JDBC Driver class not found");
		}

		Connection conn = DriverManager.getConnection(URL, USERNAME_STRING, PASSWORD_STRING);

		if (conn == null) {
			throw new SQLException("Unable to establish database connection");
		}
		return conn;
	}
}
