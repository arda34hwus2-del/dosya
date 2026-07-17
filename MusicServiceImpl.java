package com.auralis.music.service;

import com.auralis.music.lavalink.GuildPlayer;
import com.auralis.music.lavalink.LavalinkConfig;
import com.auralis.music.lavalink.PlayerProvider;
import com.auralis.music.lavalink.TrackLoader;
import com.auralis.music.model.QueuedTrack;
import com.auralis.music.playback.PlaybackEngine;
import com.auralis.music.voice.VoiceManager;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * ==========================================================
 * MusicService
 * ==========================================================
 *
 * Central music coordinator.
 *
 * Responsibilities
 * ----------------
 * • Voice lifecycle
 * • Track loading
 * • Queue management
 * • Playback management
 * • Guild player lifecycle
 * • Lavalink abstraction
 *
 * Thread-safe.
 */
public final class MusicService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    MusicService.class
            );

    private final PlayerProvider playerProvider;

    private final TrackLoader trackLoader;

    private final PlaybackEngine playbackEngine;

    private final VoiceManager voiceManager;

    public MusicService(
            PlayerProvider playerProvider,
            TrackLoader trackLoader,
            PlaybackEngine playbackEngine,
            VoiceManager voiceManager
    ) {

        this.playerProvider =
                Objects.requireNonNull(
                        playerProvider,
                        "playerProvider"
                );

        this.trackLoader =
                Objects.requireNonNull(
                        trackLoader,
                        "trackLoader"
                );

        this.playbackEngine =
                Objects.requireNonNull(
                        playbackEngine,
                        "playbackEngine"
                );

        this.voiceManager =
                Objects.requireNonNull(
                        voiceManager,
                        "voiceManager"
                );

        LOGGER.info(
                "MusicService initialized."
        );

    }

    /**
     * Loads a track,
     * connects to voice if required,
     * queues it
     * and starts playback if idle.
     */
    public QueuedTrack play(
            Guild guild,
            VoiceChannel channel,
            String query,
            long requesterId
    ) throws Exception {

        validatePlayRequest(
                guild,
                channel,
                query
        );

        connectVoiceIfNeeded(
                guild,
                channel
        );

        GuildPlayer player =
                playerProvider.getPlayer(
                        guild
                );

        QueuedTrack track =
                trackLoader.load(
                        query,
                        requesterId
                );

        playbackEngine.enqueue(
                player,
                track
        );

        LOGGER.info(
                "Queued '{}' in guild {} by {}",
                track.getTitle(),
                guild.getId(),
                requesterId
        );

        /*
         * Start playback only if
         * nothing is currently playing.
         */
        if (
                !player.hasCurrentTrack()
                        &&
                player.getPlayer().getTrack() == null
        ) {

            LOGGER.debug(
                    "Player idle. Starting playback. guild={}",
                    guild.getId()
            );

            playbackEngine.playNext(
                    player
            );

        }

        return track;

    }

    // =========================================================
    // Validation
    // =========================================================

    private void validatePlayRequest(
            Guild guild,
            VoiceChannel channel,
            String query
    ) {

        Objects.requireNonNull(
                guild,
                "guild"
        );

        Objects.requireNonNull(
                channel,
                "channel"
        );

        if (
                query == null
                        ||
                query.isBlank()
        ) {

            throw new IllegalArgumentException(
                    "Query cannot be empty."
            );

        }

    }

    // =========================================================
    // Voice Connection
    // =========================================================

    private void connectVoiceIfNeeded(
            Guild guild,
            VoiceChannel channel
    ) throws Exception {

        try {

            voiceManager.join(
                    guild,
                    channel
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed connecting to voice. guild={}",
                    guild.getId(),
                    exception
            );

            throw exception;

        }

    }

    // =========================================================
    // Player Access
    // =========================================================

    public GuildPlayer getPlayer(
            Guild guild
    ) {

        Objects.requireNonNull(
                guild,
                "guild"
        );

        return playerProvider.getPlayer(
                guild
        );

    }

    // =========================================================
    // Playback Controls
    // =========================================================

    /**
     * Skips the currently playing track.
     */
    public void skip(
            Guild guild
    ) {

        Objects.requireNonNull(
                guild,
                "guild"
        );

        GuildPlayer player =
                getPlayer(
                        guild
                );

        if (!player.hasCurrentTrack()) {

            LOGGER.debug(
                    "Skip ignored. No active track. guild={}",
                    guild.getId()
            );

            return;

        }

        playbackEngine.skip(
                player
        );

        LOGGER.info(
                "Track skipped. guild={}",
                guild.getId()
        );

    }

    /**
     * Stops playback and clears queue.
     */
    public void stop(
            Guild guild
    ) {

        Objects.requireNonNull(
                guild,
                "guild"
        );

        GuildPlayer player =
                getPlayer(
                        guild
                );

        playbackEngine.stop(
                player
        );

        LOGGER.info(
                "Playback stopped. guild={}",
                guild.getId()
        );

    }

    /**
     * Pauses playback.
     */
    public void pause(
            Guild guild
    ) {

        Objects.requireNonNull(
                guild,
                "guild"
        );

        GuildPlayer player =
                getPlayer(
                        guild
                );

        if (player.isPaused()) {

            LOGGER.debug(
                    "Pause ignored. Already paused. guild={}",
                    guild.getId()
            );

            return;

        }

        player.getPlayer()
        .setPaused(true)
        .subscribe(
                ignored -> LOGGER.debug(
                        "Playback paused in guild {}",
                        guild.getIdLong()
                ),
                error -> LOGGER.error(
                        "Failed to pause playback in guild {}",
                        guild.getIdLong(),
                        error
                )
        );

        LOGGER.info(
                "Playback paused. guild={}",
                guild.getId()
        );

    }

    /**
     * Resumes playback.
     */
    public void resume(
            Guild guild
    ) {

        Objects.requireNonNull(
                guild,
                "guild"
        );

        GuildPlayer player =
                getPlayer(
                        guild
                );

        if (!player.isPaused()) {

            LOGGER.debug(
                    "Resume ignored. Player already running. guild={}",
                    guild.getId()
            );

            return;

        }

        player.getPlayer()
        .setPaused(false)
        .subscribe(
                ignored -> LOGGER.debug(
                        "Playback resumed in guild {}",
                        guild.getIdLong()
                ),
                error -> LOGGER.error(
                        "Failed to resume playback in guild {}",
                        guild.getIdLong(),
                        error
                )
        );

        LOGGER.info(
                "Playback resumed. guild={}",
                guild.getId()
        );

    }

    // =========================================================
    // Session Lifecycle
    // =========================================================

    /**
     * Destroys the music session for a guild.
     */
    public void destroy(
            Guild guild
    ) {

        Objects.requireNonNull(
                guild,
                "guild"
        );

        try {

            voiceManager.leave(
                    guild
            );

        } catch (Exception exception) {

            LOGGER.warn(
                    "Failed leaving voice channel. guild={}",
                    guild.getId(),
                    exception
            );

        }

        try {

            playerProvider.remove(
        guild.getIdLong()
);

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed destroying player session. guild={}",
                    guild.getId(),
                    exception
            );

        }

        LOGGER.info(
                "Music session destroyed. guild={}",
                guild.getId()
        );

    }

    /**
     * Returns whether Lavalink is enabled.
     */
    public boolean isUsingLavalink() {

        return LavalinkConfig.isEnabled();

    }

    /**
     * Returns whether the bot is connected
     * to a voice channel.
     */
    public boolean isConnected(
            Guild guild
    ) {

        Objects.requireNonNull(
                guild,
                "guild"
        );

        return voiceManager.isConnected(
                guild
        );

    }

    /**
     * Clears every active music session.
     */
    public void shutdown() {

        LOGGER.info(
                "Shutting down MusicService..."
        );

        playerProvider.shutdown();

        LOGGER.info(
                "MusicService shutdown completed."
        );

    }

}