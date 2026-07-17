package com.auralis.music.voice;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.managers.AudioManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Handles Discord voice connections.
 *
 * Responsible for:
 * - Joining voice channels
 * - Leaving voice channels
 * - Voice lifecycle management
 */
public final class VoiceManager {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    VoiceManager.class
            );

    /**
     * Join voice channel safely.
     */
    public synchronized void join(
            Guild guild,
            VoiceChannel channel
    ) {

        Objects.requireNonNull(
                guild,
                "Guild cannot be null"
        );

        Objects.requireNonNull(
                channel,
                "VoiceChannel cannot be null"
        );

        AudioManager audioManager =
                guild.getAudioManager();

        /*
         * Already connected
         */
        if (audioManager.isConnected()) {

            VoiceChannel connectedChannel =
                    (VoiceChannel) audioManager.getConnectedChannel();

            if (
                    connectedChannel != null &&
                    connectedChannel.getIdLong()
                            == channel.getIdLong()
            ) {

                LOGGER.debug(
                        "Already connected to '{}' in guild {}",
                        channel.getName(),
                        guild.getId()
                );

                return;

            }

            LOGGER.info(
                    "Moving voice connection in guild {} -> {}",
                    guild.getId(),
                    channel.getName()
            );

            if (!channel.canTalk()) {
    throw new IllegalStateException(
        "Bot cannot speak in this voice channel."
    );
}

            return;

        }

        try {

            audioManager.openAudioConnection(
                    channel
            );

            LOGGER.info(
                    "Joined voice channel '{}' in guild {}",
                    channel.getName(),
                    guild.getId()
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed joining voice channel in guild {}",
                    guild.getId(),
                    exception
            );

            throw new IllegalStateException(
                    "Voice connection failed.",
                    exception
            );

        }

    } 

        /**
     * Leave voice channel safely.
     */
    public synchronized void leave(
            Guild guild
    ) {

        if (guild == null) {
            return;
        }

        AudioManager audioManager =
                guild.getAudioManager();

        if (!audioManager.isConnected()) {

            LOGGER.debug(
                    "Already disconnected from guild {}",
                    guild.getId()
            );

            return;

        }

        try {

            audioManager.closeAudioConnection();

            LOGGER.info(
                    "Left voice channel in guild {}",
                    guild.getId()
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed leaving voice channel in guild {}",
                    guild.getId(),
                    exception
            );

        }

    }

    /**
     * Move to another voice channel.
     */
    public synchronized void moveTo(
            Guild guild,
            VoiceChannel channel
    ) {

        join(
                guild,
                channel
        );

    }

    /**
     * Disconnect if still connected.
     */
    public synchronized void disconnectIfConnected(
            Guild guild
    ) {

        if (
                guild != null &&
                isConnected(guild)
        ) {

            leave(guild);

        }

    }

    /**
     * Checks voice connection.
     */
    public boolean isConnected(
            Guild guild
    ) {

        return guild != null
                &&
                guild
                        .getAudioManager()
                        .isConnected();

    }

    /**
     * Returns current voice channel.
     */
    public VoiceChannel getConnectedChannel(
            Guild guild
    ) {

        if (guild == null) {

            return null;

        }

        if (
                guild.getAudioManager()
                        .getConnectedChannel() == null
        ) {

            return null;

        }

        return (VoiceChannel)
                guild.getAudioManager()
                        .getConnectedChannel();

    }

}