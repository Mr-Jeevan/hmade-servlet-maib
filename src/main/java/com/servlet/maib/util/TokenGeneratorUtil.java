package com.servlet.maib.util;

import java.security.SecureRandom;
import java.util.Base64;

public final class TokenGeneratorUtil {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final int TOKEN_BYTE_LENGTH = 32;

	private TokenGeneratorUtil() {
	}

	public static String generateRawToken() {
		byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];
		SECURE_RANDOM.nextBytes(randomBytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
	}
}