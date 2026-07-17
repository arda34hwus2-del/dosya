package com.auralis.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Objects;

/**
 * Central configuration manager.
 *
 * <p>Loads the .env file once during startup and provides
 * strongly-typed access to configuration values.</p>
 */
public final class ConfigManager {

    private final Dotenv dotenv;

    public ConfigManager() {
        this.dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
    }

    /**
     * Returns a required configuration value.
     *
     * @param key configuration key
     * @return configuration value
     * @throws IllegalStateException if the key does not exist
     */
    public String require(final String key) {
        return Objects.requireNonNull(
                dotenv.get(key),
                "Missing required configuration: " + key
        );
    }

    /**
     * Returns an optional configuration value.
     *
     * @param key configuration key
     * @return value or null
     */
    public String get(final String key) {
        return dotenv.get(key);
    }

    /**
     * Returns a string value with a default.
     */
    public String getOrDefault(final String key, final String defaultValue) {
        final String value = dotenv.get(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    /**
     * Returns an integer value.
     */
    public int getInt(final String key, final int defaultValue) {

        final String value = dotenv.get(key);

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return Integer.parseInt(value);
    }

    /**
     * Returns a long value.
     */
    public long getLong(final String key, final long defaultValue) {

        final String value = dotenv.get(key);

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return Long.parseLong(value);
    }

    /**
     * Returns a boolean value.
     */
    public boolean getBoolean(final String key, final boolean defaultValue) {

        final String value = dotenv.get(key);

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return Boolean.parseBoolean(value);
    }

}