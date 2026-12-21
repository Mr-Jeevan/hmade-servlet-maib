package com.servlet.maib.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Year;

import com.servlet.maib.models.UserModel;
import com.servlet.maib.util.DBConnection;

public class UserDAO {

	private static final String USER_COLUMN_STRING = "SELECT id, account_number, full_name, username, email, role, ";
	

	public boolean register(UserModel user) throws SQLException {
		String insertSql = "INSERT INTO users (full_name, username, email, password, role, balance) "
				+ "VALUES (?, ?, ?, ?, ?, ?, 0.00)";
		String updateAccSql = "UPDATE users SET account_number = ? WHERE id = ?";
		
		
		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);
			
			int generatedId;
			try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)){
				
				ps.setString(1, user.getFullName());
				ps.setString(2, user.getUsername());
				ps.setString(3, user.getEmail());
				ps.setString(4, user.getPassword());
				ps.setObject(5, user.getRole());
				
				ps.executeUpdate();
				
				try (ResultSet key = ps.getGeneratedKeys()) {
					if (!key.next()) {
						conn.rollback();
						return false;
					}
					generatedId = key.getInt(1);
					
				}catch (Exception e) {
					conn.rollback();
					throw e;
				}


			} catch (Exception e) {
				conn.rollback();
				throw e;
			}
			String accountNumberString = generateAccountNumString(generatedId);
			
			try(PreparedStatement ps = conn.prepareStatement(updateAccSql)){
				ps.setString(1, accountNumberString);
				ps.setInt(2, generatedId);
				
				if (ps.executeUpdate() == 0) {
					conn.rollback();
					return false;
				}
			}
			conn.commit();
			user.setId(generatedId);
			user.setAccountNumber(accountNumberString);
			return true;
			

		} catch (Exception e) {
			conn.rollback();
			System.out.println(e.getMessage());
		}
		return false;

	}

	public static String generateAccountNumString(int userId) {
		int year = Year.now().getValue();
		return String.format("MAIB%d%05d", year, userId);
	}
	
}
