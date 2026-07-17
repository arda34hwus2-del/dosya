package com.auralis.music.lavalink;

import com.auralis.music.model.QueuedTrack;

import dev.arbjerg.lavalink.client.player.LavalinkPlayer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Represents a guild music session.
 *
 * Responsibilities:
 * - Current track
 * - Queue management
 * - Playback history
 * - Loop modes
 * - Shuffle
 * - Volume
 * - Filters
 *
 * Thread-safe where required.
 */
public final class GuildPlayer {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    GuildPlayer.class
            );

    private static final int DEFAULT_VOLUME = 100;

    private static final int MAX_VOLUME = 150;

    private static final int MIN_VOLUME = 0;

    private static final int MAX_HISTORY = 100;

    private final long guildId;

    private final LavalinkPlayer player;

    private final QueueManager queue;

    private final FilterManager filters;

    /**
     * Currently playing track.
     *
     * Volatile because Lavalink callbacks are async.
     */
    private volatile QueuedTrack currentTrack;

    /**
     * Playback history.
     */
    private final ConcurrentLinkedDeque<QueuedTrack> history =
            new ConcurrentLinkedDeque<>();

    /**
     * Playback flags.
     */
    private volatile boolean loopTrack;

    private volatile boolean loopQueue;

    private volatile boolean shuffle;

    /**
     * Cached volume.
     */
    private volatile int volume =
            DEFAULT_VOLUME;

    public GuildPlayer(
            long guildId,
            LavalinkPlayer player
    ) {

        this.guildId =
                guildId;

        this.player =
                Objects.requireNonNull(
                        player,
                        "LavalinkPlayer cannot be null."
                );

        this.queue =
                new QueueManager();

        this.filters =
                new FilterManager();

        LOGGER.debug(
                "GuildPlayer created for guild {}",
                guildId
        );

    }

    // =========================================================
    // Basic Getters
    // =========================================================

    public long getGuildId() {

        return guildId;

    }

    public LavalinkPlayer getPlayer() {

        return player;

    }

    public QueueManager getQueue() {

        return queue;

    }

    public FilterManager getFilters() {

        return filters;

    }
    // =========================================================
    // Current Track
    // =========================================================

    public QueuedTrack getCurrentTrack() {

        return currentTrack;

    }

    public void setCurrentTrack(
            QueuedTrack track
    ) {

        this.currentTrack =
                track;

    }

    public boolean hasCurrentTrack() {

        return currentTrack != null;

    }

    // =========================================================
    // History
    // =========================================================

    public void addHistory(
            QueuedTrack track
    ) {

        if (track == null) {

            return;

        }

        history.addLast(
                track
        );

        while (
                history.size() > MAX_HISTORY
        ) {

            history.pollFirst();

        }

    }

    public List<QueuedTrack> getHistory() {

        return List.copyOf(
                history
        );

    }

    public void clearHistory() {

        history.clear();

    }

    public boolean hasHistory() {

        return !history.isEmpty();

    }

    // =========================================================
    // Queue Helpers
    // =========================================================

    public boolean hasQueue() {

        return !queue.isEmpty();

    }

    public boolean hasNextTrack() {

        return !queue.isEmpty();

    }

    public int getQueueSize() {

        return queue.size();

    }

    public void clearQueue() {

        queue.clear();

    }

    public boolean isQueueEmpty() {

        return queue.isEmpty();

    }

    // =========================================================
    // Pause
    // =========================================================

    public boolean isPaused() {

        return player.getPaused();

    }

    public void setPaused(
            boolean paused
    ) {

        player
                .setPaused(paused)
                .subscribe(

                        ignored -> LOGGER.debug(
                                "Playback {} for guild {}",
                                paused
                                        ? "paused"
                                        : "resumed",
                                guildId
                        ),

                        error -> LOGGER.error(
                                "Failed to {} playback for guild {}",
                                paused
                                        ? "pause"
                                        : "resume",
                                guildId,
                                error
                        )

                );

    }

    // =========================================================
    // Loop
    // =========================================================

    public boolean isLoopTrack() {

        return loopTrack;

    }

    public void setLoopTrack(
            boolean value
    ) {

        this.loopTrack =
                value;

    }

    public boolean isLoopQueue() {

        return loopQueue;

    }

    public void setLoopQueue(
            boolean value
    ) {

        this.loopQueue =
                value;

    }

    // =========================================================
    // Shuffle
    // =========================================================

    public boolean isShuffle() {

        return shuffle;

    }

    public void setShuffle(
            boolean value
    ) {

        this.shuffle =
                value;

    }

    // =========================================================
    // Volume
    // =========================================================

    public int getVolume() {

        return volume;

    }

    public void setVolume(
            int volume
    ) {

        this.volume =
                Math.max(
                        MIN_VOLUME,
                        Math.min(
                                MAX_VOLUME,
                                volume
                        )
                );

        player
                .setVolume(
                        this.volume
                )
                .subscribe(

                        ignored -> LOGGER.debug(
                                "Volume set to {} for guild {}",
                                this.volume,
                                guildId
                        ),

                        error -> LOGGER.error(
                                "Failed setting volume for guild {}",
                                guildId,
                                error
                        )

                );

    }

    public boolean isPlaying() {

        return currentTrack != null
                &&
                player.getTrack() != null
                &&
                !player.getPaused();

    }

    // =========================================================
    // Playback State
    // =========================================================

    /**
     * Clears current playback state while
     * keeping player configuration.
     */
    public void clearPlaybackState() {

        currentTrack = null;

        queue.clear();

        clearHistory();

        try {

            player.stopTrack()
                    .subscribe(

                            ignored -> LOGGER.debug(
                                    "Playback state cleared for guild {}",
                                    guildId
                            ),

                            error -> LOGGER.warn(
                                    "Failed stopping track while clearing state. guild={}",
                                    guildId,
                                    error
                            )

                    );

        } catch (Exception exception) {

            LOGGER.warn(
                    "Unexpected error while clearing playback state. guild={}",
                    guildId,
                    exception
            );

        }

    }

    // =========================================================
    // Reset
    // =========================================================

    /**
     * Fully resets the guild player.
     */
    public void reset() {

        clearPlaybackState();

        loopTrack = false;

        loopQueue = false;

        shuffle = false;

        volume = DEFAULT_VOLUME;

        try {

            player.setPaused(false)
                    .subscribe();

        } catch (Exception exception) {

            LOGGER.warn(
                    "Failed resetting pause state. guild={}",
                    guildId,
                    exception
            );

        }

        try {

            player.setVolume(DEFAULT_VOLUME)
                    .subscribe();

        } catch (Exception exception) {

            LOGGER.warn(
                    "Failed resetting volume. guild={}",
                    guildId,
                    exception
            );

        }

        try {

            filters.reset();

        } catch (Exception exception) {

            LOGGER.warn(
                    "Failed resetting filters. guild={}",
                    guildId,
                    exception
            );

        }

        LOGGER.info(
                "GuildPlayer reset completed. guild={}",
                guildId
        );

    }

    /**
     * Safe shutdown.
     */
    public void shutdown() {

        reset();

        LOGGER.info(
                "GuildPlayer shutdown completed. guild={}",
                guildId
        );

    }

}