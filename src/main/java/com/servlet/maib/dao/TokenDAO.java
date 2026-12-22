package com.servlet.maib.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.servlet.maib.models.AuthToken;
import com.servlet.maib.util.DBConnection;


public class TokenDAO {

	private static final String INSERT_SQL = "INSERT INTO auth_tokens (user_id, token_value, created_at, expires_at, status, last_accessed_at) "
			+ "VALUES (?, ?, ?, ?, ?, ?)";

	private static final String FIND_BY_HASH_SQL = "SELECT token_id, user_id, token_value, created_at, expires_at, status, last_accessed_at "
			+ "FROM auth_tokens WHERE token_value = ?";

	private static final String UPDATE_LAST_ACCESSED_SQL = "UPDATE auth_tokens SET last_accessed_at = ? WHERE token_id = ? AND status = 'ACTIVE'";

	private static final String DEACTIVATE_BY_HASH_SQL = "UPDATE auth_tokens SET status = 'INACTIVE', last_accessed_at = ? "
			+ "WHERE token_value = ? AND status = 'ACTIVE'";

	private static final String DEACTIVATE_ALL_FOR_USER_SQL = "UPDATE auth_tokens SET status = 'INACTIVE', last_accessed_at = ? "
			+ "WHERE user_id = ? AND status = 'ACTIVE'";

	private static final String DEACTIVATE_BY_ID_SQL = "UPDATE auth_tokens SET status = 'INACTIVE', last_accessed_at = ? "
			+ "WHERE token_id = ? AND status = 'ACTIVE'";

	private static final String FIND_ACTIVE_BY_USER_SQL = "SELECT token_id, user_id, token_value, created_at, expires_at, status, last_accessed_at "
			+ "FROM auth_tokens WHERE user_id = ? AND status = 'ACTIVE' AND expires_at > ? "
			+ "ORDER BY created_at DESC";

	public AuthToken createToken(AuthToken token) throws SQLException {
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

			ps.setInt(1, token.getUserId());
			ps.setString(2, token.getTokenValue());
			ps.setTimestamp(3, token.getCreatedAt());
			ps.setTimestamp(4, token.getExpiresAt());
			ps.setString(5, token.getStatus());
			ps.setTimestamp(6, token.getLastAccessedAt());

			int affected = ps.executeUpdate();
			if (affected == 0) {
				throw new SQLException("Inserting auth token failed; no rows affected.");
			}

			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					token.setTokenId(keys.getLong(1));
				}
			}
			return token;
		}
	}

	public AuthToken findByTokenHash(String tokenHash) throws SQLException {
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(FIND_BY_HASH_SQL)) {

			ps.setString(1, tokenHash);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapRow(rs);
				}
				return null;
			}
		}
	}

	public void updateLastAccessed(long tokenId, Timestamp accessedAt) throws SQLException {
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(UPDATE_LAST_ACCESSED_SQL)) {

			ps.setTimestamp(1, accessedAt);
			ps.setLong(2, tokenId);
			ps.executeUpdate();
		}
	}

	public boolean deactivateByTokenHash(String tokenHash, Timestamp now) throws SQLException {
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(DEACTIVATE_BY_HASH_SQL)) {

			ps.setTimestamp(1, now);
			ps.setString(2, tokenHash);
			return ps.executeUpdate() > 0;
		}
	}

	public int deactivateAllActiveTokensForUser(int userId, Timestamp now) throws SQLException {
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(DEACTIVATE_ALL_FOR_USER_SQL)) {

			ps.setTimestamp(1, now);
			ps.setInt(2, userId);
			return ps.executeUpdate();
		}
	}

	public boolean deactivateByTokenId(long tokenId, Timestamp now) throws SQLException {
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(DEACTIVATE_BY_ID_SQL)) {

			ps.setTimestamp(1, now);
			ps.setLong(2, tokenId);
			return ps.executeUpdate() > 0;
		}
	}

	public List<AuthToken> findActiveTokensByUserId(int userId, Timestamp now) throws SQLException {
		List<AuthToken> tokens = new ArrayList<>();
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(FIND_ACTIVE_BY_USER_SQL)) {

			ps.setInt(1, userId);
			ps.setTimestamp(2, now);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					tokens.add(mapRow(rs));
				}
			}
		}
		return tokens;
	}

	private AuthToken mapRow(ResultSet rs) throws SQLException {
		AuthToken token = new AuthToken();
		token.setTokenId(rs.getLong("token_id"));
		token.setUserId(rs.getInt("user_id"));
		token.setTokenValue(rs.getString("token_value"));
		token.setCreatedAt(rs.getTimestamp("created_at"));
		token.setExpiresAt(rs.getTimestamp("expires_at"));
		token.setStatus(rs.getString("status"));
		token.setLastAccessedAt(rs.getTimestamp("last_accessed_at"));
		return token;
	}
}