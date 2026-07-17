package com.auralis.music.lavalink;

import dev.arbjerg.lavalink.libraries.jda.JDAVoiceUpdateListener;
import net.dv8tion.jda.api.JDA;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LavalinkVoiceListener {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(LavalinkVoiceListener.class);

    private LavalinkVoiceListener() {
    }

    public static void register(
            JDA jda,
            LavalinkManager manager
    ) {

        if (jda == null)
            throw new IllegalArgumentException("JDA is null");

        if (manager == null)
            throw new IllegalArgumentException("Manager is null");

        jda.setVoiceDispatchInterceptor(
                new JDAVoiceUpdateListener(
                        manager.getClient()
                )
        );

        LOGGER.info("Voice Dispatch Interceptor registered.");

    }

}