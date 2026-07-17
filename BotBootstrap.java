package com.auralis;

import com.auralis.bootstrap.BotBootstrap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Auralis application entry point.
 */
public final class Auralis {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(Auralis.class);

    private Auralis() {
        throw new UnsupportedOperationException(
                "Utility class"
        );
    }

    public static void main(String[] args) {

        try {

            LOGGER.info("========================================");
            LOGGER.info("Starting Auralis...");
            LOGGER.info("========================================");

            BotBootstrap bootstrap =
                    new BotBootstrap();

            bootstrap.start();

            LOGGER.info("========================================");
            LOGGER.info("Auralis is ready.");
            LOGGER.info("========================================");

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed to start Auralis.",
                    exception
            );

            System.exit(1);
        }
    }
}