package com.servlet.maib.util;

import javax.crypto.SecretKey;

public final class TokenEncryptionUtil {

	private static final SecretKey KEY = AesUtil.loadKey("security.token.aes.key");

	private TokenEncryptionUtil() {
	}

	public static String encrypt(String rawToken) {
		if (rawToken == null || rawToken.isBlank()) {
			throw new IllegalArgumentException("Raw token must not be blank.");
		}
		return AesUtil.encrypt(rawToken, KEY);
	}

	public static String decrypt(String encryptedToken) {
		if (encryptedToken == null || encryptedToken.isBlank()) {
			throw new IllegalArgumentException("Encrypted token must not be blank.");
		}
		return AesUtil.decrypt(encryptedToken, KEY);
	}
}