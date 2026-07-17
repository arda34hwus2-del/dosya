package com.auralis.music.lavalink;


import dev.arbjerg.lavalink.client.LavalinkClient;
import dev.arbjerg.lavalink.client.LavalinkNode;
import dev.arbjerg.lavalink.client.NodeOptions;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;



/**
 * Manages Lavalink nodes.
 *
 * Responsible for:
 * - Node registration
 * - Connection lifecycle
 * - Node monitoring
 * - Load balancing
 * - Failover preparation
 */
public final class NodeManager {



    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    NodeManager.class
            );




    private final LavalinkManager lavalinkManager;



    private final AtomicBoolean initialized =
            new AtomicBoolean(false);



    /**
     * Round robin counter.
     */
    private final AtomicInteger nodeIndex =
            new AtomicInteger(0);







    public NodeManager(
            LavalinkManager lavalinkManager
    ) {


        if(lavalinkManager == null){

            throw new IllegalArgumentException(
                    "LavalinkManager cannot be null"
            );

        }



        this.lavalinkManager =
                lavalinkManager;


    }









    public LavalinkClient getClient(){


        return lavalinkManager
                .getClient();


    }









    /**
     * Initialize Lavalink node.
     */
    public synchronized void initialize(){



        if(
                !lavalinkManager.isEnabled()
        ){


            LOGGER.warn(
                    "Lavalink disabled. Skipping node initialization."
            );


            return;

        }






        if(
                initialized.get()
                &&
                hasNodes()
        ){


            LOGGER.debug(
                    "Lavalink already initialized."
            );


            return;

        }







        try {



            NodeOptions options =
                    new NodeOptions.Builder()


                            .setName(
                                    LavalinkConfig.getNodeName()
                            )


                            .setServerUri(
                                    buildUri()
                            )


                            .setPassword(
                                    LavalinkConfig.getPassword()
                            )


                            .build();







            LavalinkNode node =
                    getClient()
                            .addNode(
                                    options
                            );








            initialized.set(true);





            LOGGER.info(
                    "Lavalink node registered successfully: {}",
                    node
            );




        } catch(Exception exception){



            LOGGER.error(
                    "Failed to initialize Lavalink node.",
                    exception
            );



            throw new IllegalStateException(
                    "Lavalink initialization failed.",
                    exception
            );


        }



    }









    /**
     * Returns immutable node list.
     */
    public List<LavalinkNode> getNodes(){



        return List.copyOf(
                getClient()
                        .getNodes()
        );


    }









    /**
     * Checks available nodes.
     */
    public boolean hasNodes(){



        return !getNodes()
                .isEmpty();


    }









    public int nodeCount(){


        return getNodes()
                .size();


    }









    /**
     * Round robin node selection.
     */
    public LavalinkNode getNode(){



        List<LavalinkNode> nodes =
                getNodes();






        if(nodes.isEmpty()){


            throw new IllegalStateException(
                    "No Lavalink nodes available."
            );


        }








        int index =
                Math.floorMod(
                        nodeIndex
                                .getAndIncrement(),
                        nodes.size()
                );







        return nodes.get(index);


    }









    /**
     * Lavalink health check.
     */
    public boolean isHealthy(){



        return initialized.get()
                &&
                hasNodes();


    }









    /**
     * Builds Lavalink connection URI.
     */
    private String buildUri(){



        String protocol =
                LavalinkConfig.isSecure()
                        ?
                        "https://"
                        :
                        "http://";






        return protocol
                +
                LavalinkConfig.getHost()
                +
                ":"
                +
                LavalinkConfig.getPort();


    }









    /**
     * Shutdown safely.
     */
    public void shutdown(){



        if(
                !initialized.compareAndSet(
                        true,
                        false
                )
        ){


            LOGGER.debug(
                    "NodeManager already stopped."
            );


            return;

        }






        nodeIndex.set(0);





        LOGGER.info(
                "NodeManager shutdown complete."
        );


    }



}