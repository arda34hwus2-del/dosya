package com.auralis.music.lavalink;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages audio filters.
 *
 * Future filters:
 * - Bass Boost
 * - Nightcore
 * - Vaporwave
 * - Karaoke
 * - Timescale
 * - Tremolo
 * - Vibrato
 */
public final class FilterManager {

    private final AtomicBoolean enabled =
            new AtomicBoolean(false);

    public boolean isEnabled() {

        return enabled.get();

    }

    public void setEnabled(
            boolean value
    ) {

        enabled.set(
                value
        );

    }

    public void reset() {

        enabled.set(false);

    }

}