package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);

    public static String read(String path, String key) {
        Properties properties = new Properties();
        // Try-with-resources: automatically closes the stream
        try (FileInputStream fileInputStream = new FileInputStream(path)) {
            properties.load(fileInputStream);
        } catch (IOException e) {
            logger.error("ERROR: Could not read the config file at: " + path);
            logger.error("Exception details: ", e);
            return null; // Or throw a custom runtime exception
        }
        String value = properties.getProperty(key);
        if (value == null) {
            logger.warn("Property key '{}' not found in file: {}", key, path);
        }
        return value;
    }
}
