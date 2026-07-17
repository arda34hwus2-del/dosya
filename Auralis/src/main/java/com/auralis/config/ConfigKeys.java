package com.auralis.config;

/**
 * Configuration keys used throughout the application.
 *
 * <p>All environment variable names should be declared here
 * to avoid duplicated string literals.</p>
 */
public final class ConfigKeys {

    private ConfigKeys() {
    }

    // =========================
    // Discord
    // =========================

    public static final String DISCORD_TOKEN = "DISCORD_TOKEN";

    public static final String STATUS = "STATUS";

    // =========================
    // Spotify
    // =========================

    public static final String SPOTIFY_CLIENT_ID = "SPOTIFY_CLIENT_ID";

    public static final String SPOTIFY_CLIENT_SECRET = "SPOTIFY_CLIENT_SECRET";

    // =========================
    // Database
    // =========================

    public static final String DATABASE_URL = "DATABASE_URL";

    // =========================
    // Audio
    // =========================

    public static final String DEFAULT_VOLUME = "DEFAULT_VOLUME";

    public static final String AUTO_DISCONNECT_MINUTES = "AUTO_DISCONNECT_MINUTES";

}