package com.auralis.discord.embeds;

import net.dv8tion.jda.api.EmbedBuilder;

import java.awt.Color;
import java.time.Instant;

/**
 * Creates standardized embeds used throughout the application.
 */
public final class EmbedManager {

    private static final Color PRIMARY = new Color(88, 101, 242);
    private static final Color SUCCESS = new Color(87, 242, 135);
    private static final Color WARNING = new Color(254, 231, 92);
    private static final Color ERROR = new Color(237, 66, 69);

    private static final String FOOTER = "Auralis • High Quality Music";

    private EmbedManager() {
    }

    public static EmbedBuilder success(final String title, final String description) {
        return base()
                .setColor(SUCCESS)
                .setTitle(title)
                .setDescription(description);
    }

    public static EmbedBuilder error(final String title, final String description) {
        return base()
                .setColor(ERROR)
                .setTitle(title)
                .setDescription(description);
    }

    public static EmbedBuilder warning(final String title, final String description) {
        return base()
                .setColor(WARNING)
                .setTitle(title)
                .setDescription(description);
    }

    public static EmbedBuilder info(final String title, final String description) {
        return base()
                .setColor(PRIMARY)
                .setTitle(title)
                .setDescription(description);
    }

    private static EmbedBuilder base() {
        return new EmbedBuilder()
                .setTimestamp(Instant.now())
                .setFooter(FOOTER);
    }
}