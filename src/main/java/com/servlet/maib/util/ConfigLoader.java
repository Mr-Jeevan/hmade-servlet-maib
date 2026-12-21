package com.servlet.maib.util;

import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {

	private static final Properties PROPERTIES = new Properties();

	static {
		try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("application.properties")) {
			if (input == null) {
				throw new RuntimeException("Application properties is not found");
			}
			PROPERTIES.load(input);
		}catch (Exception e) {
			throw new ExceptionInInitializerError("failed to load application.properties");
		}
	}

	private ConfigLoader() {

	}

	public static String get(String key) {
		String property = PROPERTIES.getProperty(key);
		return property.trim();
	}

	public static int getInt(String key) {
		String string = get(key);

		return Integer.parseInt(string);
	}

}
