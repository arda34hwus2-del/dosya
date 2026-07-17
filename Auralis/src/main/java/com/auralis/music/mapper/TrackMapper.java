package com.auralis.music.mapper;

import com.auralis.music.model.QueuedTrack;

import dev.arbjerg.lavalink.client.player.Track;

import java.util.Objects;

/**
 * Maps Lavalink Track objects
 * into internal queue models.
 *
 * Stateless.
 * Thread-safe.
 */
public final class TrackMapper {

    /**
     * Creates a QueuedTrack
     * from a Lavalink Track.
     */

    public QueuedTrack map(
            Track track,
            long requesterId
    ) {

        Objects.requireNonNull(
                track,
                "track"
        );

        return new QueuedTrack(
                track,
                requesterId
        );

    }

}