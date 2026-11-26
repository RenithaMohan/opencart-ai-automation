package com.opencart.utils;

import java.io.IOException;
import java.io.FileInputStream;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties properties =
            new Properties();

    private ConfigReader() {
        // Prevent object creation
    }

    static {

        try (FileInputStream input = new FileInputStream(
                "src/main/resources/config.properties")) {

            properties.load(input);

        } catch (IOException e) {

            throw new IllegalStateException(
                "Unable to load configuration file", e
            );
        }
    }

    public static String getProperty(String key) {

        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                "Missing configuration property: " + key
            );
        }

        return value.trim();
    }

    public static int getIntProperty(String key) {

        return Integer.parseInt(getProperty(key));
    }
}