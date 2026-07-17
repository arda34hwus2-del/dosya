package com.auralis.music.player;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.event.AudioEventAdapter;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackEndReason;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public final class TrackScheduler extends AudioEventAdapter {

    private final AudioPlayer player;

    private final BlockingQueue<AudioTrack> queue =
            new LinkedBlockingQueue<>();

    public TrackScheduler(AudioPlayer player) {
        this.player = player;
    }

    public void queue(AudioTrack track) {

        if (!player.startTrack(track, true)) {
            queue.offer(track);
        }

    }

    @Override
    public void onTrackEnd(AudioPlayer player,
                           AudioTrack track,
                           AudioTrackEndReason endReason) {

        if (endReason.mayStartNext) {
            nextTrack();
        }

    }

    public void nextTrack() {

        player.startTrack(queue.poll(), false);

    }

    @Override
    public void onTrackException(AudioPlayer player,
                                 AudioTrack track,
                                 FriendlyException exception) {

        nextTrack();

    }

}