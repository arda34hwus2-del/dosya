package com.auralis.music.lavalink;


import dev.arbjerg.lavalink.client.LavalinkClient;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.concurrent.atomic.AtomicBoolean;



/**
 * Main Lavalink lifecycle manager.
 *
 * Responsible for:
 * - Creating LavalinkClient
 * - Managing Lavalink lifecycle
 * - Safe shutdown
 * - Global Lavalink instance
 */
public final class LavalinkManager {



    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    LavalinkManager.class
            );



    private static volatile LavalinkManager instance;





    private final LavalinkClient client;


    private final long botId;



    private final AtomicBoolean closed =
            new AtomicBoolean(false);









    private LavalinkManager(
            long botId
    ) {


        this.botId = botId;



        LOGGER.info(
                "Initializing Lavalink client. botId={}",
                botId
        );





        this.client =
                new LavalinkClient(
                        botId
                );





        LOGGER.info(
                "Lavalink client created successfully."
        );


    }









    /**
     * Global Lavalink instance.
     */
    public static LavalinkManager getInstance(
            long botId
    ) {



        LavalinkManager result =
                instance;





        if(result == null) {



            synchronized(
                    LavalinkManager.class
            ) {



                result =
                        instance;





                if(result == null) {



                    result =
                            new LavalinkManager(
                                    botId
                            );



                    instance =
                            result;


                }


            }


        }







        if(result.botId != botId) {


            throw new IllegalStateException(
                    "LavalinkManager already belongs to another bot."
            );


        }






        return result;


    }









    /**
     * Returns Lavalink client.
     */
    public LavalinkClient getClient(){


        ensureOpen();


        return client;


    }









    public long getBotId(){


        return botId;


    }









    public boolean isEnabled(){


        return LavalinkConfig.isEnabled();


    }









    public boolean isClosed(){


        return closed.get();


    }









    /**
     * Checks lifecycle state.
     */
    private void ensureOpen(){



        if(closed.get()) {



            throw new IllegalStateException(
                    "Lavalink client is already closed."
            );


        }


    }









    /**
     * Safe Lavalink shutdown.
     */
    public void shutdown(){



        if(
                !closed.compareAndSet(
                        false,
                        true
                )
        ) {



            LOGGER.debug(
                    "Lavalink already closed."
            );


            return;


        }






        try {



            LOGGER.info(
                    "Closing Lavalink client..."
            );





            client.close();






            LOGGER.info(
                    "Lavalink shutdown completed."
            );




        } catch(Exception exception) {



            LOGGER.error(
                    "Failed closing Lavalink client.",
                    exception
            );


        }



    }









    /**
     * Reset global instance.
     */
    public static void reset(){



        synchronized(
                LavalinkManager.class
        ) {



            LavalinkManager current =
                    instance;





            if(current != null) {


                current.shutdown();


            }






            instance = null;


        }





        LOGGER.warn(
                "LavalinkManager instance reset."
        );


    }



}