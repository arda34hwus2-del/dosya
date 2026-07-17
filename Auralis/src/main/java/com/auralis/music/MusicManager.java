package com.auralis.music;

import com.auralis.music.lavalink.LavalinkManager;
import com.auralis.music.lavalink.NodeManager;
import com.auralis.music.lavalink.PlayerProvider;
import com.auralis.music.lavalink.TrackLoader;
import com.auralis.music.playback.PlaybackEngine;
import com.auralis.music.service.MusicService;
import com.auralis.music.voice.VoiceManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Central music system manager.
 *
 * Responsible for:
 * - Lavalink lifecycle access
 * - Player management
 * - Track loading
 * - Playback engine
 * - Voice management
 * - Music service lifecycle
 */
public final class MusicManager {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    MusicManager.class
            );

    private final LavalinkManager lavalinkManager;
    private final NodeManager nodeManager;
    private final PlayerProvider playerProvider;
    private final TrackLoader trackLoader;
    private final PlaybackEngine playbackEngine;
    private final VoiceManager voiceManager;
    private final MusicService musicService;

    private final AtomicBoolean shutdown =
            new AtomicBoolean(false);

    public MusicManager(
            LavalinkManager lavalinkManager,
            NodeManager nodeManager
    ) {

        this.lavalinkManager =
                Objects.requireNonNull(
                        lavalinkManager,
                        "lavalinkManager"
                );

        this.nodeManager =
                Objects.requireNonNull(
                        nodeManager,
                        "nodeManager"
                );

        this.playerProvider =
                new PlayerProvider(this.nodeManager);

        this.trackLoader =
                new TrackLoader(this.nodeManager);

        this.playbackEngine =
                new PlaybackEngine();

        this.voiceManager =
                new VoiceManager();

        this.musicService =
                new MusicService(
                        playerProvider,
                        trackLoader,
                        playbackEngine,
                        voiceManager
                );

        LOGGER.info(
                "MusicManager initialized successfully."
        );
    }

    public LavalinkManager getLavalinkManager() {
        return lavalinkManager;
    }

    public NodeManager getNodeManager() {
        return nodeManager;
    }

    public PlayerProvider getPlayerProvider() {
        return playerProvider;
    }

    public TrackLoader getTrackLoader() {
        return trackLoader;
    }

    public PlaybackEngine getPlaybackEngine() {
        return playbackEngine;
    }

    public VoiceManager getVoiceManager() {
        return voiceManager;
    }

    public MusicService getMusicService() {
        return musicService;
    }

    /**
     * Shutdown music system safely.
     */
    public void shutdown() {

        if (!shutdown.compareAndSet(false, true)) {
            return;
        }

        LOGGER.info(
                "Shutting down music system..."
        );

        try {

            playerProvider.clear();

            nodeManager.shutdown();

            LOGGER.info(
                    "Music system shutdown complete."
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed shutting down music system.",
                    exception
            );
        }
    }

}