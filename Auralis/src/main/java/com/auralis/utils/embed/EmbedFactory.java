package com.auralis.util.embed;

import net.dv8tion.jda.api.EmbedBuilder;

import java.awt.Color;
import java.time.Instant;

public final class EmbedFactory {

    private static final Color PRIMARY = new Color(88, 101, 242);
    private static final Color SUCCESS = new Color(87, 242, 135);
    private static final Color ERROR = new Color(237, 66, 69);
    private static final Color WARNING = new Color(254, 231, 92);

    private EmbedFactory() {}

    public static EmbedBuilder info(String title, String description) {
        return create(PRIMARY, title, description);
    }

    public static EmbedBuilder success(String title, String description) {
        return create(SUCCESS, title, description);
    }

    public static EmbedBuilder warning(String title, String description) {
        return create(WARNING, title, description);
    }

    public static EmbedBuilder error(String title, String description) {
        return create(ERROR, title, description);
    }

    public static EmbedBuilder music(String title, String description) {
        return create(PRIMARY, "🎵 " + title, description);
    }

    private static EmbedBuilder create(Color color, String title, String description) {

        EmbedBuilder embed = new EmbedBuilder();

        embed.setColor(color);
        embed.setTitle(title);
        embed.setDescription(description);
        embed.setFooter("Auralis • Professional Music Bot");
        embed.setTimestamp(Instant.now());

        return embed;
    }

}