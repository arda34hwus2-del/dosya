package com.auralis.music.model;

import dev.arbjerg.lavalink.client.player.Track;
import dev.arbjerg.lavalink.protocol.v4.TrackInfo;

import java.util.Objects;

/**
 * Immutable queue model.
 *
 * Represents one playable track inside
 * the playback queue.
 *
 * Stores both:
 * - Lavalink Track
 * - Cached metadata
 *
 * Thread-safe.
 */
public final class QueuedTrack {

    /**
     * Lavalink track.
     */
    private final Track track;

    /**
     * Cached track information.
     */
    private final TrackInfo info;

    /**
     * Discord requester id.
     */
    private final long requesterId;

    /**
     * Creates a new queued track.
     */
    public QueuedTrack(
            Track track,
            long requesterId
    ) {

        this.track =
                Objects.requireNonNull(
                        track,
                        "track"
                );

        this.info =
                Objects.requireNonNull(
                        track.getInfo(),
                        "trackInfo"
                );

        this.requesterId =
                requesterId;

    }

    /**
     * Returns Lavalink track.
     */
    public Track getTrack() {

        return track;

    }

    /**
     * Returns cached TrackInfo.
     */
    public TrackInfo getInfo() {

        return info;

    }

    /**
     * Returns requester id.
     */
    public long getRequesterId() {

        return requesterId;

    }

    /**
     * Returns track title.
     */
    public String getTitle() {

        return info.getTitle();

    }

    /**
     * Returns track author.
     */
    public String getAuthor() {

        return info.getAuthor();

    }

    /**
     * Returns encoded Lavalink track.
     */
    public String getIdentifier() {

        return track.getEncoded();

    }

    /**
     * Returns track length.
     */
    public long getLength() {

        return info.getLength();

    }

    /**
     * Returns track uri.
     */
    public String getUri() {

        return info.getUri();

    }

    /**
     * Returns source name.
     */
    public String getSourceName() {

        return info.getSourceName();

    }

    /**
     * Returns whether the track is a stream.
     */
    public boolean isStream() {

        return info.isStream();

    }

    @Override
    public boolean equals(
            Object object
    ) {

        if (this == object) {

            return true;

        }

        if (
                object == null ||
                getClass() != object.getClass()
        ) {

            return false;

        }

        QueuedTrack other =
                (QueuedTrack) object;

        return Objects.equals(
                track.getEncoded(),
                other.track.getEncoded()
        );

    }

    @Override
    public int hashCode() {

        return Objects.hash(
                track.getEncoded()
        );

    }

    @Override
    public String toString() {

        return "QueuedTrack{" +
                "title='" + getTitle() + '\'' +
                ", author='" + getAuthor() + '\'' +
                ", requesterId=" + requesterId +
                ", source='" + getSourceName() + '\'' +
                '}';

    }

}