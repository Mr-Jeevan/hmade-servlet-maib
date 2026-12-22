package com.servlet.maib.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AesUtil {

	private static final String TRANSFORMATION = "AES/GCM/NoPadding";
	private static final int KEY_BYTES = 32;
	private static final int IV_BYTES = 12;
	private static final int TAG_BITS = 128;
	private static final SecureRandom RANDOM = new SecureRandom();

	private AesUtil() {
	}


	// creating a aes secret key, which will have 32 chars or bytes exactly.
	public static SecretKey loadKey(String propName) {

		String base64Key = ConfigLoader.get(propName);

		if (base64Key == null || base64Key.isBlank()) {
			throw new IllegalStateException("Missing AES key: " + propName);
		}
		byte[] keyBytes = Base64.getDecoder().decode(base64Key.trim());
		if (keyBytes.length != KEY_BYTES) {
			throw new IllegalStateException("AES key must be 32 bytes " + propName);
		}
		return new SecretKeySpec(keyBytes, "AES");
	}

	// we use the cipher class which uses teh aes key, iv, and auth tag
	public static String encrypt(String plainText, SecretKey key) {
		try {
			byte[] iv = new byte[IV_BYTES];
			RANDOM.nextBytes(iv);

			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
			byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

			return Base64.getEncoder()
					.encodeToString(ByteBuffer.allocate(IV_BYTES + cipherText.length).put(iv).put(cipherText).array());
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("AES-GCM encryption failed", e);
		}
	}

	public static String decrypt(String encryptedBase64, SecretKey key) {
		try {
			byte[] decoded = Base64.getDecoder().decode(encryptedBase64);
			if (decoded.length <= IV_BYTES) {
				throw new IllegalArgumentException("Invalid encrypted payload");
			}
			ByteBuffer buf = ByteBuffer.wrap(decoded);
			byte[] iv = new byte[IV_BYTES];
			buf.get(iv);
			byte[] cipherText = new byte[buf.remaining()];
			buf.get(cipherText);

			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
			return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("AES-GCM decryption failed", e);
		}
	}

//	public static boolean constantTimeEquals(String a, String b) {
//		if (a == null || b == null) {
//			return false;
//		}
//		return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
//	}
}