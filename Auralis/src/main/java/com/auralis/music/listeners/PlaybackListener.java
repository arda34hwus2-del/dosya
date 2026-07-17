package com.auralis.music.listeners;

import com.auralis.music.lavalink.GuildPlayer;
import com.auralis.music.playback.PlaybackEngine;

import java.util.concurrent.TimeUnit;
import dev.arbjerg.lavalink.client.LavalinkNode;
import dev.arbjerg.lavalink.client.event.TrackEndEvent;
import dev.arbjerg.lavalink.client.event.TrackExceptionEvent;
import dev.arbjerg.lavalink.client.event.TrackStartEvent;
import dev.arbjerg.lavalink.client.event.TrackStuckEvent;
import reactor.core.Disposable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class PlaybackListener implements AutoCloseable {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    PlaybackListener.class
            );

    private final GuildPlayer guildPlayer;

    private final PlaybackEngine playbackEngine;

    private final LavalinkNode node;

    private final ExecutorService executor;

    /**
     * Every Reactor subscription is stored here so
     * shutdown() can dispose them cleanly.
     */
    private final List<Disposable> subscriptions =
            new ArrayList<>();

    private volatile boolean closed;

    public PlaybackListener(
            GuildPlayer guildPlayer,
            PlaybackEngine playbackEngine,
            LavalinkNode node
    ) {

        this.guildPlayer =
                Objects.requireNonNull(
                        guildPlayer,
                        "guildPlayer"
                );

        this.playbackEngine =
                Objects.requireNonNull(
                        playbackEngine,
                        "playbackEngine"
                );

        this.node =
                Objects.requireNonNull(
                        node,
                        "node"
                );

        this.executor =
                Executors.newSingleThreadExecutor(
                        runnable -> {

                            Thread thread =
                                    new Thread(
                                            runnable,
                                            "Playback-" +
                                                    guildPlayer.getGuildId()
                                    );

                            thread.setDaemon(true);

                            return thread;

                        }
                );

        subscribeEvents();

        LOGGER.debug(
                "PlaybackListener initialized for guild {}",
                guildPlayer.getGuildId()
        );

    }

    /**
     * Registers every Lavalink event subscription.
     */
    private void subscribeEvents() {

        subscriptions.add(

                node.on(TrackStartEvent.class)
                        .filter(event ->
                                event.getGuildId()
                                        == guildPlayer.getGuildId()
                        )
                        .subscribe(this::onTrackStart)

        );

        subscriptions.add(

                node.on(TrackEndEvent.class)
                        .filter(event ->
                                event.getGuildId()
                                        == guildPlayer.getGuildId()
                        )
                        .subscribe(this::onTrackEnd)

        );

        subscriptions.add(

                node.on(TrackExceptionEvent.class)
                        .filter(event ->
                                event.getGuildId()
                                        == guildPlayer.getGuildId()
                        )
                        .subscribe(this::onTrackException)

        );

        subscriptions.add(

                node.on(TrackStuckEvent.class)
                        .filter(event ->
                                event.getGuildId()
                                        == guildPlayer.getGuildId()
                        )
                        .subscribe(this::onTrackStuck)

        );

    }

    /**
     * Executes playback events sequentially.
     */
    private void execute(
            Runnable runnable
    ) {

        if (closed) {
            return;
        }

        executor.execute(() -> {

            try {

                runnable.run();

            } catch (Throwable throwable) {

                LOGGER.error(
                        "Playback event crashed. guild={}",
                        guildPlayer.getGuildId(),
                        throwable
                );

            }

        });

    }

    /**
     * Reactor TrackStart event.
     */
    private void onTrackStart(
            TrackStartEvent event
    ) {

        execute(() ->
                handleTrackStart(
                        event
                )
        );

    }

    /**
     * Handles TrackStart.
     */
    private void handleTrackStart(
            TrackStartEvent event
    ) {

        if (event == null) {
            return;
        }

        try {

            var track = event.getTrack();

            if (track == null) {

                LOGGER.warn(
                        "TrackStart received with null track. guild={}",
                        guildPlayer.getGuildId()
                );

                return;

            }

            var current =
                    guildPlayer.getCurrentTrack();

            if (current == null) {

                LOGGER.warn(
                        "Current track is null although playback started. guild={}",
                        guildPlayer.getGuildId()
                );

                return;

            }

            LOGGER.info(
                    "Now playing '{}' by '{}' | guild={}",
                    current.getTitle(),
                    current.getAuthor(),
                    guildPlayer.getGuildId()
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "TrackStart handler failed. guild={}",
                    guildPlayer.getGuildId(),
                    exception
            );

        }

    }

    /**
     * Reactor TrackEnd event.
     */
    private void onTrackEnd(
            TrackEndEvent event
    ) {

        execute(() ->
                handleTrackEnd(
                        event
                )
        );

    }

    /**
     * Handles TrackEnd.
     */
    private void handleTrackEnd(
            TrackEndEvent event
    ) {

        if (event == null) {
            return;
        }

        try {

            var track =
                    event.getTrack();

            if (track == null) {

                LOGGER.debug(
                        "TrackEnd received with null track. guild={}",
                        guildPlayer.getGuildId()
                );

                return;

            }

            var reason =
                    event.getEndReason();

            if (reason == null) {

                LOGGER.warn(
                        "TrackEnd without reason. guild={}",
                        guildPlayer.getGuildId()
                );

                playbackEngine.playNext(
                        guildPlayer
                );

                return;

            }

            LOGGER.info(
                    "Track ended. guild={} reason={}",
                    guildPlayer.getGuildId(),
                    reason
            );

            /*
             * Another track has already replaced this one.
             */
            if (
                    reason.name().equals("REPLACED")
            ) {

                return;

            }

            /*
             * Track manually stopped.
             */
            if (
                    reason.name().equals("STOPPED")
            ) {

                return;

            }

            /*
             * FINISHED / LOAD_FAILED / CLEANUP...
             */
            if (
        reason.getMayStartNext()
) {

    guildPlayer.setCurrentTrack(
            null
    );

    playbackEngine.playNext(
            guildPlayer
    );

}

        } catch (Exception exception) {

            LOGGER.error(
                    "TrackEnd handler failed. guild={}",
                    guildPlayer.getGuildId(),
                    exception
            );

        }

    }

    /**
     * Reactor TrackException event.
     */
    private void onTrackException(
            TrackExceptionEvent event
    ) {

        execute(() ->
                handleTrackException(
                        event
                )
        );

    }

    /**
     * Handles playback exceptions.
     */
    private void handleTrackException(
            TrackExceptionEvent event
    ) {

        if (event == null) {
            return;
        }

        try {

            var track =
                    event.getTrack();

            String title = "Unknown";

            if (
                    track != null &&
                    track.getInfo() != null
            ) {

                title =
                        track.getInfo()
                                .getTitle();

            }

            LOGGER.error(
                    "Playback exception. guild={} track='{}' exception={}",
                    guildPlayer.getGuildId(),
                    title,
                    event.getException()
            );

            guildPlayer.setCurrentTrack(
                    null
            );

            guildPlayer
                    .getPlayer()
                    .stopTrack()
                    .subscribe();

            playbackEngine.playNext(
                    guildPlayer
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "TrackException handler failed. guild={}",
                    guildPlayer.getGuildId(),
                    exception
            );

        }

    }

    /**
     * Reactor TrackStuck event.
     */
    private void onTrackStuck(
            TrackStuckEvent event
    ) {

        execute(() ->
                handleTrackStuck(
                        event
                )
        );

    }

    /**
     * Handles stuck playback.
     */
    private void handleTrackStuck(
            TrackStuckEvent event
    ) {

        if (event == null) {
            return;
        }

        try {

            var track =
                    event.getTrack();

            String title = "Unknown";

            if (
                    track != null &&
                    track.getInfo() != null
            ) {

                title =
                        track.getInfo()
                                .getTitle();

            }

            LOGGER.warn(
                    "Track stuck. guild={} track='{}' threshold={}ms",
                    guildPlayer.getGuildId(),
                    title,
                    event.getThresholdMs()
            );

            /*
             * Reset current track state.
             */
            guildPlayer.setCurrentTrack(
                    null
            );

            /*
             * Stop broken playback.
             */
            guildPlayer
                    .getPlayer()
                    .stopTrack()
                    .subscribe(
                            ignored ->

                                    playbackEngine.playNext(
                                            guildPlayer
                                    ),

                            error -> {

                                LOGGER.error(
                                        "Failed stopping stuck track. guild={}",
                                        guildPlayer.getGuildId(),
                                        error
                                );

                                playbackEngine.playNext(
                                        guildPlayer
                                );

                            }

                    );

        } catch (Exception exception) {

            LOGGER.error(
                    "TrackStuck handler failed. guild={}",
                    guildPlayer.getGuildId(),
                    exception
            );

        }

    }

    /**
     * Releases every resource.
     *
     * Safe to call multiple times.
     */
    public synchronized void shutdown() {

        if (closed) {
            return;
        }

        closed = true;

        LOGGER.debug(
                "Shutting down PlaybackListener. guild={}",
                guildPlayer.getGuildId()
        );

        /*
         * Dispose every Reactor subscription.
         */
        subscriptions.forEach(subscription -> {

            try {

                subscription.dispose();

            } catch (Exception exception) {

                LOGGER.debug(
                        "Failed disposing subscription. guild={}",
                        guildPlayer.getGuildId(),
                        exception
                );

            }

        });

        subscriptions.clear();

        /*
         * Shutdown event executor.
         */
        executor.shutdown();

        try {

            if (
                    !executor.awaitTermination(
                            5,
                            TimeUnit.SECONDS
                    )
            ) {

                LOGGER.warn(
                        "Executor did not terminate gracefully. guild={}",
                        guildPlayer.getGuildId()
                );

                executor.shutdownNow();

            }

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            executor.shutdownNow();

            LOGGER.warn(
                    "Executor interrupted during shutdown. guild={}",
                    guildPlayer.getGuildId(),
                    exception
            );

        }

    }

    /**
     * AutoCloseable implementation.
     */
    @Override
    public void close() {

        shutdown();

    }

}