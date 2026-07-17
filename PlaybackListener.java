package com.auralis.music.playback;

import com.auralis.music.lavalink.GuildPlayer;
import com.auralis.music.model.QueuedTrack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Core playback engine.
 *
 * Controls:
 * - Queue
 * - Lavalink playback
 * - Current track
 * - History
 * - Loop system
 * - Recovery
 */
public final class PlaybackEngine {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    PlaybackEngine.class
            );

    /**
     * Adds track into queue.
     */
    public void enqueue(
            GuildPlayer guildPlayer,
            QueuedTrack track
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        Objects.requireNonNull(
                track,
                "track"
        );

        if (
                !guildPlayer
                        .getQueue()
                        .add(track)
        ) {

            throw new IllegalStateException(
                    "Queue limit reached."
            );

        }

        LOGGER.debug(
                "Queued '{}' in guild {}",
                track.getTitle(),
                guildPlayer.getGuildId()
        );

    }

    /**
     * Starts playback.
     */
    public void start(
            GuildPlayer guildPlayer
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        if (
                guildPlayer.getCurrentTrack() != null
        ) {

            LOGGER.debug(
                    "Playback already active in guild {}",
                    guildPlayer.getGuildId()
            );

            return;

        }

        playNext(
                guildPlayer
        );

    }

    /**
     * Plays a track immediately.
     */
    public void play(
            GuildPlayer guildPlayer,
            QueuedTrack track
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        Objects.requireNonNull(
                track,
                "track"
        );

        guildPlayer
                .getPlayer()
                .setTrack(
                        track.getTrack()
                )
                .subscribe(

                        ignored -> {

                            guildPlayer.setCurrentTrack(
                                    track
                            );

                            LOGGER.info(
                                    "Now playing '{}' in guild {}",
                                    track.getTitle(),
                                    guildPlayer.getGuildId()
                            );

                        },

                        error -> {

                            LOGGER.error(
                                    "Failed to play '{}' in guild {}",
                                    track.getTitle(),
                                    guildPlayer.getGuildId(),
                                    error
                            );

                            guildPlayer.setCurrentTrack(
                                    null
                            );

                            playNext(
                                    guildPlayer
                            );

                        }

                );

    }

    /**
     * Skips current track.
     */
    public void skip(
            GuildPlayer guildPlayer
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        guildPlayer
                .getPlayer()
                .stopTrack()
                .subscribe(
                        ignored -> playNext(guildPlayer),
                        error -> LOGGER.error(
                                "Failed to skip track in guild {}",
                                guildPlayer.getGuildId(),
                                error
                        )
                );

    }

    /**
     * Moves playback to next track.
     *
     * Thread-safe.
     */
    public synchronized void playNext(
            GuildPlayer guildPlayer
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        QueuedTrack current =
                guildPlayer.getCurrentTrack();

        /*
         * Track loop
         */
        if (
                current != null &&
                guildPlayer.isLoopTrack()
        ) {

            play(
                    guildPlayer,
                    current
            );

            return;

        }

        /*
         * Save history
         */
        if (
                current != null
        ) {

            guildPlayer.addHistory(
                    current
            );

        }

                /*
         * Get next track
         */
        QueuedTrack next =
                guildPlayer
                        .getQueue()
                        .next();

        /*
         * Queue loop
         */
        if (
                next == null &&
                guildPlayer.isLoopQueue()
        ) {

            if (
                    !guildPlayer
                            .getHistory()
                            .isEmpty()
            ) {

                /*
                 * QueueManager'a tekrar ekle
                 */
                guildPlayer
                        .getHistory()
                        .forEach(
                                guildPlayer
                                        .getQueue()::add
                        );

                guildPlayer.clearHistory();

                next =
                        guildPlayer
                                .getQueue()
                                .next();

            }

        }

        /*
         * Queue finished
         */
        if (
                next == null
        ) {

            guildPlayer
                    .setCurrentTrack(
                            null
                    );

            LOGGER.debug(
                    "Playback finished in guild {}",
                    guildPlayer.getGuildId()
            );

            return;

        }

        play(
                guildPlayer,
                next
        );

    }

    /**
     * Stops playback and clears queue.
     */
    public void stop(
            GuildPlayer guildPlayer
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        guildPlayer
                .getPlayer()
                .stopTrack()
                .subscribe(
                        ignored -> LOGGER.debug(
                                "Track stopped in guild {}",
                                guildPlayer.getGuildId()
                        ),
                        error -> LOGGER.error(
                                "Failed to stop playback in guild {}",
                                guildPlayer.getGuildId(),
                                error
                        )
                );

        guildPlayer
                .getQueue()
                .clear();

        guildPlayer
                .clearHistory();

        guildPlayer
                .setCurrentTrack(
                        null
                );

        LOGGER.info(
                "Stopped playback in guild {}",
                guildPlayer.getGuildId()
        );

    }

    /**
     * Clears queue.
     */
    public void clear(
            GuildPlayer guildPlayer
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        guildPlayer
                .getQueue()
                .clear();

        LOGGER.debug(
                "Queue cleared in guild {}",
                guildPlayer.getGuildId()
        );

    }

    /**
     * Returns whether queue is empty.
     */
    public boolean isEmpty(
            GuildPlayer guildPlayer
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        return guildPlayer
                .getQueue()
                .isEmpty();

    }

    /**
     * Returns queue size.
     */
    public int size(
            GuildPlayer guildPlayer
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        return guildPlayer
                .getQueue()
                .size();

    }

    /**
     * Returns current playing track.
     */
    public QueuedTrack current(
            GuildPlayer guildPlayer
    ) {

        Objects.requireNonNull(
                guildPlayer,
                "guildPlayer"
        );

        return guildPlayer
                .getCurrentTrack();

    }

}