package com.auralis.music.listener;


import com.auralis.music.MusicManager;
import com.auralis.music.lavalink.GuildPlayer;
import com.auralis.music.playback.PlaybackEngine;

import dev.arbjerg.lavalink.client.event.TrackEndEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Handles Lavalink track end events.
 *
 * Responsible for:
 * - Auto next track
 * - Loop handling
 * - Queue continuation
 */
public final class TrackEndListener {


    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    TrackEndListener.class
            );



    private final MusicManager musicManager;





    public TrackEndListener(
            MusicManager musicManager
    ) {

        this.musicManager = musicManager;

    }








    /**
     * Called when Lavalink finishes a track.
     */
    public void onTrackEnd(
            TrackEndEvent event
    ) {



        long guildId =
                event.getGuildId();




        try {



            GuildPlayer guildPlayer =
                    musicManager
                            .getPlayerProvider()
                            .getPlayerById(
                                    guildId
                            );






            if (guildPlayer == null) {



                LOGGER.debug(
                        "No GuildPlayer found for guild {}",
                        guildId
                );


                return;

            }








            LOGGER.info(
                    "Track ended in guild {}",
                    guildId
            );








            /*
             * Loop current track
             */
            if (guildPlayer.isLoopTrack()
                    &&
                    guildPlayer.getCurrentTrack() != null) {



                musicManager
                        .getPlaybackEngine()
                        .play(
                                guildPlayer,
                                guildPlayer.getCurrentTrack()
                        );


                return;

            }








            /*
             * Continue queue
             */
            PlaybackEngine engine =
                    musicManager
                            .getPlaybackEngine();




            engine.playNext(
                    guildPlayer
            );






        } catch (Exception exception) {



            LOGGER.error(
                    "Track end handling failed for guild {}",
                    guildId,
                    exception
            );


        }


    }


}