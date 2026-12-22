package com.servlet.maib.util;

import javax.crypto.SecretKey;

public final class PasswordEncryptionUtil {

	private static final SecretKey KEY = AesUtil.loadKey("security.password.aes.key");

	private PasswordEncryptionUtil() {
	}

	public static String encrypt(String plainPassword) {
		if (plainPassword == null || plainPassword.isEmpty()) {
			throw new IllegalArgumentException("Password must not be empty.");
		}
		return AesUtil.encrypt(plainPassword, KEY);
	}

	public static String decrypt(String encryptedPassword) {
		if (encryptedPassword == null || encryptedPassword.isBlank()) {
			throw new IllegalArgumentException("Encrypted password must not be blank.");
		}
		return AesUtil.decrypt(encryptedPassword, KEY);
	}

	public static boolean verifyPassword(String plainPassword, String encryptedPassword) {
	    if (plainPassword == null || encryptedPassword == null) {
	        return false;
	    }

	    return plainPassword.equals(decrypt(encryptedPassword));
	}
}