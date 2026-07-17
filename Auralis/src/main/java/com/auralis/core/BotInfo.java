package com.auralis.core;

/**
 * Global metadata for the Auralis application.
 *
 * <p>This class contains immutable information used across the
 * application such as the bot name, version and project links.</p>
 */
public final class BotInfo {

    /**
     * Application name.
     */
    public static final String NAME = "Auralis";

    /**
     * Current application version.
     */
    public static final String VERSION = "0.1.0";

    /**
     * Application description.
     */
    public static final String DESCRIPTION =
            "High-performance Discord Music Bot";

    /**
     * Project author.
     */
    public static final String AUTHOR = "Arda";

    /**
     * GitHub repository.
     */
    public static final String GITHUB =
            "https://github.com/ardabjkqw123-sudo/auralis";

    /**
     * Official website.
     */
    public static final String WEBSITE =
            "https://ardabjkqw123-sudo.github.io/auralis/";

    /**
     * Support server.
     * Leave empty until available.
     */
    public static final String SUPPORT_SERVER = "";

    /**
     * Copyright text.
     */
    public static final String COPYRIGHT =
            "© 2026 Auralis Project";

    private BotInfo() {
        throw new AssertionError("Utility class");
    }

}