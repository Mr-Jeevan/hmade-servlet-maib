//package com.servlet.maib.service;
//
//import java.nio.charset.StandardCharsets;
//import java.security.MessageDigest;
//import java.sql.SQLException;
//import java.sql.Timestamp;
//import java.time.Instant;
//import java.time.temporal.ChronoUnit;
//import java.util.List;
//
//import com.mai.bank.dao.TokenDAO;
//import com.mai.bank.model.AuthToken;
//import com.mai.bank.util.ConfigLoader;
//import com.mai.bank.util.TokenEncryptionUtil;
//import com.mai.bank.util.TokenGeneratorUtil;
//
//public class TokenService {
//
//	private final TokenDAO tokenDAO;
//
//	public TokenService() {
//		this.tokenDAO = new TokenDAO();
//	}
//
//	public String issueTokenForUser(int userId) throws SQLException {
//		long ttlSeconds = ConfigLoader.getInt("security.token.ttl.seconds");
//		boolean singleSessionOnly = Boolean.parseBoolean(ConfigLoader.get("security.token.single.session"));
//
//		Instant nowInstant = Instant.now();
//		Timestamp now = Timestamp.from(nowInstant);
//		Timestamp expiresAt = Timestamp.from(nowInstant.plus(ttlSeconds, ChronoUnit.SECONDS));
//
//		if (singleSessionOnly) {
//			tokenDAO.deactivateAllActiveTokensForUser(userId, now);
//		}
//
//		String rawToken = TokenGeneratorUtil.generateRawToken();
//		String encryptedToken = TokenEncryptionUtil.encrypt(rawToken);
//
//		AuthToken entity = new AuthToken();
//		entity.setUserId(userId);
//		entity.setTokenValue(encryptedToken);
//		entity.setCreatedAt(now);
//		entity.setExpiresAt(expiresAt);
//		entity.setStatus(AuthToken.STATUS_ACTIVE);
//		entity.setLastAccessedAt(now);
//
//		tokenDAO.createToken(entity);
//		return rawToken;
//	}
//
//	public boolean validateAndTouchToken(String rawToken, int expectedUserId) throws SQLException {
//		if (rawToken == null || rawToken.isBlank()) {
//			return false;
//		}
//
//		Timestamp now = Timestamp.from(Instant.now());
//		List<AuthToken> activeTokens = tokenDAO.findActiveTokensByUserId(expectedUserId, now);
//
//		for (AuthToken dbToken : activeTokens) {
//			if (!AuthToken.STATUS_ACTIVE.equalsIgnoreCase(dbToken.getStatus())) {
//				continue;
//			}
//			if (tokensMatch(rawToken, dbToken.getTokenValue())) {
//				tokenDAO.updateLastAccessed(dbToken.getTokenId(), now);
//				return true;
//			}
//		}
//
//		return false;
//	}
//
//	public void revokeToken(String rawToken, int userId) throws SQLException {
//		if (rawToken == null || rawToken.isBlank()) {
//			return;
//		}
//
//		Timestamp now = Timestamp.from(Instant.now());
//		List<AuthToken> activeTokens = tokenDAO.findActiveTokensByUserId(userId, now);
//
//		for (AuthToken dbToken : activeTokens) {
//			if (tokensMatch(rawToken, dbToken.getTokenValue())) {
//				tokenDAO.deactivateByTokenId(dbToken.getTokenId(), now);
//				return;
//			}
//		}
//	}
//
//	public int revokeAllTokensForUser(int userId) throws SQLException {
//		return tokenDAO.deactivateAllActiveTokensForUser(userId, Timestamp.from(Instant.now()));
//	}
//
//	private boolean tokensMatch(String rawSessionToken, String encryptedDbToken) {
//		try {
//			String decryptedToken = TokenEncryptionUtil.decrypt(encryptedDbToken);
//			return MessageDigest.isEqual(rawSessionToken.getBytes(StandardCharsets.UTF_8),
//					decryptedToken.getBytes(StandardCharsets.UTF_8));
//		} catch (RuntimeException e) {
//			return false;
//		}
//	}
//}