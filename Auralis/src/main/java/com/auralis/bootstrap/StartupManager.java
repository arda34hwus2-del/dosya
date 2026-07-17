package com.auralis.bootstrap;


import com.auralis.commands.CommandManager;
import com.auralis.commands.PingCommand;
import com.auralis.commands.music.PlayCommand;

import com.auralis.config.ConfigManager;
import com.auralis.core.BotInfo;

import com.auralis.discord.CommandRegistrar;
import com.auralis.discord.JDAProvider;

import com.auralis.listeners.SlashCommandListener;

import com.auralis.music.MusicManager;

import com.auralis.music.lavalink.LavalinkConfig;
import com.auralis.music.lavalink.LavalinkManager;
import com.auralis.music.lavalink.LavalinkVoiceListener;
import com.auralis.music.lavalink.NodeManager;

import com.auralis.music.service.MusicService;

import net.dv8tion.jda.api.JDA;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



public final class StartupManager {


    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    StartupManager.class
            );







    public JDA start() throws Exception {



        LOGGER.info(
                "========================================"
        );


        LOGGER.info(
                "Starting {} v{}",
                BotInfo.NAME,
                BotInfo.VERSION
        );


        LOGGER.info(
                "========================================"
        );







        /*
         * Configuration
         */

        ConfigManager configManager =
                new ConfigManager();







        /*
         * Discord
         */

        JDA jda =
                new JDAProvider(
                        configManager
                )
                .build();





        LOGGER.info(
                "Waiting Discord gateway..."
        );



        jda.awaitReady();





        LOGGER.info(
                "Discord connected successfully."
        );







        MusicManager musicManager = null;

        LavalinkManager lavalinkManager = null;

        MusicService musicService = null;










        /*
         * Lavalink
         */

        if(LavalinkConfig.isEnabled()) {



            LOGGER.info(
                    "Initializing Lavalink..."
            );




            lavalinkManager =
                    LavalinkManager.getInstance(
                            jda.getSelfUser()
                                    .getIdLong()
                    );






            NodeManager nodeManager =
                    new NodeManager(
                            lavalinkManager
                    );



            nodeManager.initialize();





            if(!nodeManager.hasNodes()) {


                throw new IllegalStateException(
                        "No Lavalink nodes available."
                );

            }







            LavalinkVoiceListener.register(
                    jda,
                    lavalinkManager
            );







            musicManager =
                    new MusicManager(
                            lavalinkManager,
                            nodeManager
                    );





            musicService =
                    musicManager.getMusicService();





            LOGGER.info(
                    "Music system initialized."
            );



        }
        else {


            LOGGER.warn(
                    "Lavalink disabled."
            );


        }









        /*
         * Commands
         */


        CommandManager commandManager =
                new CommandManager();





        commandManager.register(
                new PingCommand()
        );






        if(musicService != null) {


            commandManager.register(
                    new PlayCommand(
                            musicService
                    )
            );


            LOGGER.info(
                    "Music commands loaded."
            );


        }









        /*
         * Events
         */


        jda.addEventListener(
                new SlashCommandListener(
                        commandManager
                )
        );





        CommandRegistrar.register(
                jda,
                commandManager
        );






        LOGGER.info(
                "{} command(s) registered.",
                commandManager
                        .getCommands()
                        .size()
        );









        /*
         * Shutdown
         */


        MusicManager finalMusicManager =
                musicManager;


        LavalinkManager finalLavalinkManager =
                lavalinkManager;






        Runtime.getRuntime()
                .addShutdownHook(
                        new Thread(
                                () -> {


                            LOGGER.info(
                                    "Shutdown started..."
                            );



                            if(finalMusicManager != null) {

                                finalMusicManager.shutdown();

                            }



                            if(finalLavalinkManager != null) {

                                finalLavalinkManager.shutdown();

                            }



                            if(jda != null) {

                                jda.shutdown();

                            }



                            LOGGER.info(
                                    "Auralis shutdown complete."
                            );



                        },
                        "auralis-shutdown"
                )
        );







        LOGGER.info(
                "{} startup completed.",
                BotInfo.NAME
        );




        return jda;


    }


}