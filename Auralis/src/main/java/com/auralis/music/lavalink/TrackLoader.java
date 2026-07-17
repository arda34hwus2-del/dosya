package com.auralis.music.lavalink;

import com.auralis.music.model.QueuedTrack;

import dev.arbjerg.lavalink.client.LavalinkNode;
import dev.arbjerg.lavalink.client.player.LavalinkLoadResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Objects;

/**
 * Loads tracks from Lavalink.
 *
 * Responsibilities:
 * - Search tracks
 * - Load URLs
 * - Wait for Lavalink response
 * - Delegate parsing to LoadResultHandler
 *
 * This class NEVER parses Lavalink responses.
 */
public final class TrackLoader {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    TrackLoader.class
            );

    /**
     * Maximum Lavalink response timeout.
     */
    private static final Duration LOAD_TIMEOUT =
            Duration.ofSeconds(15);

    /**
     * Provides Lavalink nodes.
     */
    private final NodeManager nodeManager;

    /**
     * Handles every Lavalink response.
     */
    private final LoadResultHandler loadResultHandler;

    /**
     * Creates a new TrackLoader.
     */
    public TrackLoader(
            NodeManager nodeManager
    ) {

        this.nodeManager =
                Objects.requireNonNull(
                        nodeManager,
                        "NodeManager cannot be null."
                );

        this.loadResultHandler =
                new LoadResultHandler();

        LOGGER.info(
                "TrackLoader initialized."
        );

    }

    /**
     * Loads a track from Lavalink.
     *
     * @param query       URL or search query
     * @param requesterId Discord user id
     * @return QueuedTrack
     * @throws Exception if loading fails
     */
    public QueuedTrack load(
            String query,
            long requesterId
    ) throws Exception {

        Objects.requireNonNull(
                query,
                "Query cannot be null."
        );

        if (query.isBlank()) {

            throw new IllegalArgumentException(
                    "Query cannot be empty."
            );

        }

        if (!nodeManager.isHealthy()) {

            throw new IllegalStateException(
                    "No Lavalink node is available."
            );

        }

        LavalinkNode node =
                nodeManager.getNode();

        LOGGER.debug(
                "Loading '{}' using node {}",
                query,
                node
        );

        LavalinkLoadResult result =
                node.loadItem(query)
                        .block(LOAD_TIMEOUT);

        if (result == null) {

            throw new IllegalStateException(
                    "Lavalink returned no response."
            );

        }

        return loadResultHandler.handle(
                result,
                requesterId
        );

    }

}