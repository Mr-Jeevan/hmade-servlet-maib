package com.servlet.maib.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Year;

import com.servlet.maib.models.Role;
import com.servlet.maib.models.UserModel;
import com.servlet.maib.util.DBConnection;

public class UserDAO {

	private static final String USER_COLUMN_STRING = "SELECT id, account_number, full_name, username, email, role, ";

	// register
	public boolean register(UserModel user) throws SQLException {
		String insertSql = "INSERT INTO users (full_name, username, email, password, role, balance) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		String updateAccSql = "UPDATE users SET account_number = ? WHERE id = ?";

		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			int generatedId;
			try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

				ps.setString(1, user.getFullName());
				ps.setString(2, user.getUsername());
				ps.setString(3, user.getEmail());
				ps.setString(4, user.getPassword());
				ps.setString(5, user.getRole() != null? user.getRole().name(): null );
				ps.setBigDecimal(6, user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO);

				ps.executeUpdate();

				try (ResultSet key = ps.getGeneratedKeys()) {
					if (!key.next()) {
						conn.rollback();
						return false;
					}
					generatedId = key.getInt(1);
				}

			}
			String accountNumberString = generateAccountNumString(generatedId);

			try (PreparedStatement ps = conn.prepareStatement(updateAccSql)) {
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

			
		} catch (SQLException e) {
			conn.rollback();
			System.out.println(e.getMessage());
		}finally {
			conn.setAutoCommit(true);
		}
		return false;

	}

//findbyusername
	public UserModel findByUsername(String usernameString) throws SQLException {

		String sqlString = "select * from users where username = ?";
		
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlString)) {
			ps.setString(1, usernameString);

			try (ResultSet resultSet = ps.executeQuery()) {
				if (!resultSet.next()) {
					return null;
				}
				UserModel user = mapUser(resultSet);
				user.setPassword(resultSet.getString("password"));
				return user;
			}
		}
	}

	// findbyId
	public UserModel findByUserId(int id) throws SQLException {

		String sqlString = "select * from users where id = ?";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlString);) {

			ps.setInt(id, id);

			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					return null;

				}

				return mapUser(rs);
			}
		}
	}

	// profile update fullname and email
	public boolean profileUpdate(int userId, String fullnameString, String emailString) throws SQLException {
		String sqlString = "update users set full_name = ?, email = ? where id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlString);) {

			ps.setInt(1, userId);
			ps.setString(2, fullnameString);
			ps.setString(3, emailString);
			
			return ps.executeUpdate() > 0;
		}

	}

	// delete user
	public boolean deleteById(int id) throws SQLException {

		String sqlString = "delete from users where id = ?";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlString);) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;

		}
	}



	public UserModel mapUser(ResultSet rs) throws SQLException {

		UserModel user = new UserModel();
		
		user.setId(rs.getInt("id"));
		user.setAccountNumber(rs.getString("account_number"));
		user.setFullName(rs.getString("full_name"));
		user.setUsername(rs.getString("username"));
		user.setEmail(rs.getString("email"));
		user.setRole(Role.valueOf(rs.getString("role").trim().toUpperCase()));
		user.setBalance(rs.getBigDecimal("balance"));
		user.setCreatedAt(rs.getTimestamp("created_at"));
		return user;
		
		
	}

	public static String generateAccountNumString(int userId) {
		int year = Year.now().getValue();
		return String.format("MAIB%d%05d", year, userId);
	}


}
