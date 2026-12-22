package com.servlet.maib.models;

import java.sql.Timestamp;

public class AuthToken {

	public static final String STATUS_ACTIVE = "ACTIVE";
	public static final String STATUS_INACTIVE = "INACTIVE";

	private long tokenId;
	private int userId;
	private String tokenValue;
	private Timestamp createdAt;
	private Timestamp expiresAt;
	private String status;
	private Timestamp lastAccessedAt;

	public AuthToken() {
	}

	public long getTokenId() {
		return tokenId;
	}

	public void setTokenId(long tokenId) {
		this.tokenId = tokenId;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public String getTokenValue() {
		return tokenValue;
	}

	public void setTokenValue(String tokenValue) {
		this.tokenValue = tokenValue;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public Timestamp getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Timestamp expiresAt) {
		this.expiresAt = expiresAt;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Timestamp getLastAccessedAt() {
		return lastAccessedAt;
	}

	public void setLastAccessedAt(Timestamp lastAccessedAt) {
		this.lastAccessedAt = lastAccessedAt;
	}
}