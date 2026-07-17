package com.auralis.bootstrap;

import net.dv8tion.jda.api.JDA;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Bootstraps the Auralis application.
 *
 * Responsible for:
 * - Starting the application
 * - Creating the JDA instance
 * - Exposing the running bot instance
 */
public final class BotBootstrap {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    BotBootstrap.class
            );

    private JDA jda;

    public BotBootstrap() {
    }

    /**
     * Starts the bot.
     */
    public void start() throws Exception {

        LOGGER.info(
                "Bootstrapping Auralis..."
        );

        StartupManager startupManager =
                new StartupManager();

        this.jda =
                Objects.requireNonNull(
                        startupManager.start(),
                        "StartupManager returned null JDA instance."
                );

        LOGGER.info(
                "Bootstrap completed successfully."
        );
    }

    /**
     * Returns the active JDA instance.
     */
    public JDA getJda() {

        return jda;

    }

}