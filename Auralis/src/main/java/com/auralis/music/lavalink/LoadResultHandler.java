package com.auralis.music.lavalink;

import com.auralis.music.mapper.TrackMapper;
import com.auralis.music.model.QueuedTrack;

import dev.arbjerg.lavalink.client.player.LavalinkLoadResult;
import dev.arbjerg.lavalink.client.player.LoadFailed;
import dev.arbjerg.lavalink.client.player.NoMatches;
import dev.arbjerg.lavalink.client.player.PlaylistLoaded;
import dev.arbjerg.lavalink.client.player.SearchResult;
import dev.arbjerg.lavalink.client.player.Track;
import dev.arbjerg.lavalink.client.player.TrackLoaded;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Converts Lavalink responses into QueuedTrack.
 *
 * Supports:
 * - TrackLoaded
 * - SearchResult
 * - PlaylistLoaded
 * - NoMatches
 * - LoadFailed
 *
 * Lavalink Client 3.4.0 compatible.
 */
public final class LoadResultHandler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    LoadResultHandler.class
            );

    private static final TrackMapper TRACK_MAPPER =
            new TrackMapper();

    /**
     * Converts a LavalinkLoadResult into a QueuedTrack.
     */
    public QueuedTrack handle(
            LavalinkLoadResult result,
            long requesterId
    ) {

        Objects.requireNonNull(
                result,
                "result"
        );

        if (result instanceof TrackLoaded loaded) {

            return mapTrack(
                    loaded.getTrack(),
                    requesterId
            );

        }

        if (result instanceof SearchResult search) {

            if (search.getTracks().isEmpty()) {

                throw new IllegalStateException(
                        "Search returned no results."
                );

            }

            return mapTrack(
                    search.getTracks().get(0),
                    requesterId
            );

        }

        if (result instanceof PlaylistLoaded playlist) {

            return handlePlaylist(
                    playlist,
                    requesterId
            );

        }

        if (result instanceof NoMatches) {

            LOGGER.warn(
                    "No matches found."
            );

            throw new IllegalStateException(
                    "No matches found."
            );

        }

        if (result instanceof LoadFailed failed) {

            return handleLoadFailed(
                    failed
            );

        }

        throw new IllegalStateException(
                "Unsupported Lavalink response: "
                        + result.getClass().getSimpleName()
        );

    }

    /**
     * Handles playlist loading.
     */
    private QueuedTrack handlePlaylist(
            PlaylistLoaded playlist,
            long requesterId
    ) {

        if (playlist.getTracks().isEmpty()) {

            throw new IllegalStateException(
                    "Playlist is empty."
            );

        }

        LOGGER.info(
                "Playlist loaded ({} tracks).",
                playlist.getTracks().size()
        );

        /*
         * Lavalink 3.4.0'da getSelectedTrack() yok.
         * İlk parçayı kullanıyoruz.
         */
        return mapTrack(
                playlist.getTracks().get(0),
                requesterId
        );

    }

    /**
     * Handles failed loads.
     */
    private QueuedTrack handleLoadFailed(
            LoadFailed failed
    ) {

        LOGGER.error(
                "Lavalink failed loading track: {}",
                failed.getException()
        );

        throw new IllegalStateException(
                "Track loading failed: "
                        + failed.getException().getMessage()
        );

    }

    /**
     * Maps a Lavalink track to QueuedTrack.
     */
    private QueuedTrack mapTrack(
        Track track,
        long requesterId
) {

    Objects.requireNonNull(
            track,
            "track"
    );

    logTrack(track);

    return TRACK_MAPPER.map(
            track,
            requesterId
    );

}

    /**
     * Logs basic information about a loaded track.
     */
    private void logTrack(
            Track track
    ) {

        if (
                track == null ||
                track.getInfo() == null
        ) {

            LOGGER.warn(
                    "Loaded track without metadata."
            );

            return;

        }

        LOGGER.info(
                "Loaded track | Title='{}' | Author='{}' | Source='{}'",
                track.getInfo().getTitle(),
                track.getInfo().getAuthor(),
                track.getInfo().getSourceName()
        );

    }

}