package com.auralis.music.lavalink;

import dev.arbjerg.lavalink.client.LavalinkClient;
import dev.arbjerg.lavalink.client.Link;
import dev.arbjerg.lavalink.client.player.LavalinkPlayer;

import net.dv8tion.jda.api.entities.Guild;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Provides one GuildPlayer per guild.
 *
 * Responsibilities:
 * - GuildPlayer creation
 * - GuildPlayer cache
 * - Thread-safe access
 * - Lifecycle management
 *
 * This class does NOT:
 * - Load tracks
 * - Manage playback
 * - Manage queue
 * - Handle voice connections
 */
public final class PlayerProvider {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(PlayerProvider.class);

    /**
     * Maximum time to wait for Lavalink
     * when creating a player.
     */
    private static final Duration PLAYER_TIMEOUT =
            Duration.ofSeconds(5);

    /**
     * Lavalink node manager.
     */
    private final NodeManager nodeManager;

    /**
     * Lavalink client.
     */
    private final LavalinkClient client;

    /**
     * Guild player cache.
     */
    private final Map<Long, GuildPlayer> players =
            new ConcurrentHashMap<>();

    public PlayerProvider(
            NodeManager nodeManager
    ) {

        this.nodeManager =
                Objects.requireNonNull(
                        nodeManager,
                        "NodeManager cannot be null."
                );

        this.client =
                nodeManager.getClient();

        LOGGER.info(
                "PlayerProvider initialized."
        );
    }


/**
 * Returns the GuildPlayer for the given guild.
 */
public GuildPlayer getPlayer(
        Guild guild
) {

    Objects.requireNonNull(
            guild,
            "Guild cannot be null."
    );

    return getPlayer(
            guild.getIdLong()
    );

}

/**
 * Returns the GuildPlayer for the given guild id.
 *
 * Creates a new instance if one does not already exist.
 */
public GuildPlayer getPlayer(
        long guildId
) {

    GuildPlayer existing =
            players.get(
                    guildId
            );

    if (existing != null) {

        return existing;

    }

    synchronized (players) {

        existing =
                players.get(
                        guildId
                );

        if (existing != null) {

            return existing;

        }

        GuildPlayer created =
                createPlayer(
                        guildId
                );

        players.put(
                guildId,
                created
        );

        return created;

    }

}

/**
 * Creates a new GuildPlayer.
 */
private GuildPlayer createPlayer(
        long guildId
) {

    if (!nodeManager.isHealthy()) {

        throw new IllegalStateException(
                "No Lavalink node is available."
        );

    }

    try {

        Link link =
                client.getOrCreateLink(
                        guildId
                );

        LavalinkPlayer player =
                link.getPlayer()
                        .block(
                                PLAYER_TIMEOUT
                        );

        if (player == null) {

            throw new IllegalStateException(
                    "Lavalink returned a null player."
            );

        }

        GuildPlayer guildPlayer =
                new GuildPlayer(
                        guildId,
                        player
                );

        LOGGER.info(
                "Created GuildPlayer for guild {}",
                guildId
        );

        return guildPlayer;

    } catch (Exception exception) {

        LOGGER.error(
                "Failed to create GuildPlayer for guild {}",
                guildId,
                exception
        );

        throw new IllegalStateException(
                "Unable to create GuildPlayer.",
                exception
        );

    }

}

/**
 * Removes a GuildPlayer from the cache.
 *
 * This method does NOT destroy the Lavalink player.
 * Resource cleanup is handled by MusicService.
 */
public GuildPlayer remove(
        long guildId
) {

    GuildPlayer removed =
            players.remove(
                    guildId
            );

    if (removed != null) {

        LOGGER.debug(
                "Removed GuildPlayer from cache. guild={}",
                guildId
        );

    }

    return removed;

}

/**
 * Returns whether a GuildPlayer exists.
 */
public boolean contains(
        long guildId
) {

    return players.containsKey(
            guildId
    );

}

/**
 * Returns all cached GuildPlayers.
 */
public Collection<GuildPlayer> getPlayers() {

    return players.values();

}

/**
 * Returns the number of cached GuildPlayers.
 */
public int size() {

    return players.size();

}

/**
 * Returns whether the cache is empty.
 */
public boolean isEmpty() {

    return players.isEmpty();

}

/**
 * Clears the GuildPlayer cache.
 *
 * Does NOT destroy Lavalink sessions.
 */
public void clear() {

    players.clear();

    LOGGER.info(
            "GuildPlayer cache cleared."
    );

}

/**
 * Returns a cached GuildPlayer without creating one.
 */
public GuildPlayer getPlayerById(long guildId) {
    return players.get(guildId);
}

/**
 * Shuts down the PlayerProvider.
 */
public void shutdown() {

    LOGGER.info(
            "Shutting down PlayerProvider..."
    );

    clear();

    LOGGER.info(
            "PlayerProvider shutdown complete."
    );

}
}