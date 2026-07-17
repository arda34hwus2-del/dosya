package com.auralis.music.lavalink;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Lavalink configuration provider.
 *
 * Reads values from .env with safe defaults.
 */
public final class LavalinkConfig {

    private static final Dotenv DOTENV =
            Dotenv.configure()
                    .ignoreIfMissing()
                    .load();

    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final int DEFAULT_PORT = 2333;
    private static final String DEFAULT_PASSWORD = "youshallnotpass";
    private static final String DEFAULT_NODE_NAME = "Auralis-Primary";
    private static final int DEFAULT_TIMEOUT = 10000;

    private LavalinkConfig() {
    }

    public static boolean isEnabled() {

        return Boolean.parseBoolean(
                get(
                        "LAVALINK_ENABLED",
                        "false"
                )
        );

    }

    public static String getHost() {

        return get(
                "LAVALINK_HOST",
                DEFAULT_HOST
        );

    }

    public static int getPort() {

        return parseInt(
                "LAVALINK_PORT",
                DEFAULT_PORT
        );

    }

    public static String getPassword() {

        return get(
                "LAVALINK_PASSWORD",
                DEFAULT_PASSWORD
        );

    }

    public static boolean isSecure() {

        return Boolean.parseBoolean(
                get(
                        "LAVALINK_SECURE",
                        "false"
                )
        );

    }

    public static String getNodeName() {

        return get(
                "LAVALINK_NODE_NAME",
                DEFAULT_NODE_NAME
        );

    }

    public static boolean isReconnectEnabled() {

        return Boolean.parseBoolean(
                get(
                        "LAVALINK_RECONNECT",
                        "true"
                )
        );

    }

    public static int getTimeout() {

        return parseInt(
                "LAVALINK_TIMEOUT",
                DEFAULT_TIMEOUT
        );

    }

    /**
     * Returns Lavalink server URI.
     */
    public static String getServerUri() {

        String protocol =
                isSecure()
                        ? "https://"
                        : "http://";

        return protocol
                + getHost()
                + ":"
                + getPort();

    }

    /**
     * Validates Lavalink configuration.
     */
    public static boolean isValid() {

        String host = getHost();

        return host != null
                && !host.isBlank()
                && getPort() > 0
                && getPort() <= 65535;

    }

    private static String get(
            String key,
            String defaultValue
    ) {

        String value =
                DOTENV.get(key);

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return value.trim();

    }

    private static int parseInt(
            String key,
            int defaultValue
    ) {

        try {

            return Integer.parseInt(
                    get(
                            key,
                            String.valueOf(defaultValue)
                    )
            );

        } catch (NumberFormatException exception) {

            return defaultValue;

        }

    }

}