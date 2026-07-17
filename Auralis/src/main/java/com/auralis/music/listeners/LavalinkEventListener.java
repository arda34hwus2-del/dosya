package com.auralis.music.listener;


import com.auralis.music.MusicManager;
import com.auralis.music.lavalink.GuildPlayer;
import com.auralis.music.playback.PlaybackEngine;


import dev.arbjerg.lavalink.client.event.TrackEndEvent;
import dev.arbjerg.lavalink.protocol.v4.Message;


import reactor.core.Disposable;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;




/**
 * Handles Lavalink playback events.
 *
 * Responsible for:
 * - Track completion
 * - Queue continuation
 * - Loop handling
 * - Playback lifecycle
 */
public final class LavalinkEventListener {



    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    LavalinkEventListener.class
            );



    private final MusicManager musicManager;



    private Disposable subscription;







    public LavalinkEventListener(
            MusicManager musicManager
    ){


        if(musicManager == null){

            throw new IllegalArgumentException(
                    "MusicManager cannot be null"
            );

        }


        this.musicManager = musicManager;

    }









    /**
     * Register Lavalink listener.
     */
    public synchronized void register(){


        if(subscription != null){

            LOGGER.warn(
                    "Lavalink listener already active."
            );

            return;

        }





        try {


            subscription =
                    musicManager
                            .getLavalinkManager()
                            .getClient()
                            .on(
                                    TrackEndEvent.class
                            )
                            .subscribe(
                                    this::handleTrackEnd
                            );




            LOGGER.info(
                    "Lavalink listener registered."
            );



        }catch(Exception exception){


            LOGGER.error(
                    "Failed registering Lavalink listener.",
                    exception
            );


        }


    }









    /**
     * Handles finished tracks.
     */
    private synchronized void handleTrackEnd(
            TrackEndEvent event
    ){


        try {


            long guildId =
                    event.getGuildId();





            GuildPlayer guildPlayer =
                    musicManager
                            .getPlayerProvider()
                            .getPlayerById(
                                    guildId
                            );






            if(guildPlayer == null){


                LOGGER.debug(
                        "No player found for guild {}",
                        guildId
                );


                return;

            }









            Message.EmittedEvent.TrackEndEvent.AudioTrackEndReason reason =
                    event.getEndReason();







            if(reason == null){


                LOGGER.warn(
                        "Track end reason missing guild {}",
                        guildId
                );


            }









            /*
             * Manual stop.
             * User requested skip/stop.
             */
            if(
                    reason ==
                    Message.EmittedEvent.TrackEndEvent.AudioTrackEndReason.STOPPED
                    ||
                    reason ==
                    Message.EmittedEvent.TrackEndEvent.AudioTrackEndReason.REPLACED
            ){


                LOGGER.debug(
                        "Ignoring manual track stop guild {}",
                        guildId
                );


                return;

            }









            PlaybackEngine engine =
                    musicManager
                            .getPlaybackEngine();





            engine.playNext(
                    guildPlayer
            );







            LOGGER.info(
                    "Next track started guild {}",
                    guildId
            );






        }catch(Exception exception){


            LOGGER.error(
                    "Track end handling failed.",
                    exception
            );


        }


    }











    /**
     * Shutdown listener.
     */
    public synchronized void shutdown(){



        if(subscription == null){

            return;

        }




        subscription.dispose();


        subscription = null;




        LOGGER.info(
                "Lavalink listener stopped."
        );


    }



}