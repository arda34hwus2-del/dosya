package com.auralis.music.lavalink;

import com.auralis.music.model.QueuedTrack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe guild music queue.
 *
 * Optimized for large scale usage.
 *
 * Features:
 * - Fast insert/remove
 * - Queue limit protection
 * - Shuffle
 * - Thread safety
 */
public final class QueueManager {

    private static final int MAX_QUEUE_SIZE = 500;

    private final ConcurrentLinkedDeque<QueuedTrack> queue =
            new ConcurrentLinkedDeque<>();

    /**
     * Cached size counter.
     */
    private final AtomicInteger size =
            new AtomicInteger(0);

    /**
     * Adds track to queue end.
     */
    public synchronized boolean add(
            QueuedTrack track
    ) {

        if (track == null) {
            return false;
        }

        if (size.get() >= MAX_QUEUE_SIZE) {
            return false;
        }

        boolean added =
                queue.offerLast(track);

        if (added) {
            size.incrementAndGet();
        }

        return added;
    }

    /**
     * Adds track to queue beginning.
     */
    public synchronized boolean addFirst(
            QueuedTrack track
    ) {

        if (track == null) {
            return false;
        }

        if (size.get() >= MAX_QUEUE_SIZE) {
            return false;
        }

        boolean added =
                queue.offerFirst(track);

        if (added) {
            size.incrementAndGet();
        }

        return added;
    }

    /**
     * Returns next track.
     */
    public synchronized QueuedTrack next() {

        QueuedTrack track =
                queue.pollFirst();

        if (track != null) {
            size.decrementAndGet();
        }

        return track;
    }

    /**
     * Peeks current queue head.
     */
    public QueuedTrack peek() {

        return queue.peekFirst();

    }

    /**
     * Removes specific track.
     */
    public synchronized boolean remove(
            QueuedTrack track
    ) {

        if (track == null) {
            return false;
        }

        boolean removed =
                queue.remove(track);

        if (removed) {
            size.decrementAndGet();
        }

        return removed;
    }

    /**
     * Removes by queue position.
     */
    public synchronized QueuedTrack remove(
            int index
    ) {

        if (index < 0 || index >= size.get()) {
            return null;
        }

        List<QueuedTrack> tracks =
                new ArrayList<>(queue);

        if (index >= tracks.size()) {
            return null;
        }

        QueuedTrack removed =
                tracks.remove(index);

        queue.clear();

        queue.addAll(tracks);

        size.set(tracks.size());

        return removed;

    }

        /**
     * Clears queue.
     */
    public synchronized void clear() {

        queue.clear();

        size.set(0);

    }

    /**
     * Returns whether queue is empty.
     */
    public boolean isEmpty() {

        return size.get() == 0;

    }

    /**
     * Returns queue size.
     */
    public int size() {

        return size.get();

    }

    /**
     * Returns immutable snapshot of queue.
     */
    public List<QueuedTrack> asList() {

        return Collections.unmodifiableList(
                new ArrayList<>(
                        queue
                )
        );

    }

    /**
     * Shuffles queue.
     */
    public synchronized void shuffle() {

        if (size.get() <= 1) {
            return;
        }

        List<QueuedTrack> tracks =
                new ArrayList<>(
                        queue
                );

        Collections.shuffle(
                tracks
        );

        queue.clear();

        queue.addAll(
                tracks
        );

    }

    /**
     * Returns track by index.
     */
    public QueuedTrack get(
            int index
    ) {

        if (
                index < 0 ||
                index >= size.get()
        ) {

            return null;

        }

        int current = 0;

        for (QueuedTrack track : queue) {

            if (current++ == index) {

                return track;

            }

        }

        return null;

    }

    /**
     * Returns whether queue contains track.
     */
    public boolean contains(
            QueuedTrack track
    ) {

        return track != null
                &&
                queue.contains(track);

    }

    /**
     * Maximum queue size.
     */
    public int getMaxSize() {

        return MAX_QUEUE_SIZE;

    }

}