package com.auralis.discord;

import com.auralis.config.ConfigKeys;
import com.auralis.config.ConfigManager;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.ChunkingFilter;
import net.dv8tion.jda.api.utils.MemberCachePolicy;

import javax.security.auth.login.LoginException;
import java.util.EnumSet;

/**
 * Responsible for creating and configuring the JDA instance.
 */
public final class JDAProvider {

    private final ConfigManager configManager;

    public JDAProvider(final ConfigManager configManager) {
        this.configManager = configManager;
    }

    /**
     * Creates the JDA instance.
     *
     * @return configured JDA instance
     * @throws LoginException if the bot token is invalid
     */
    public JDA build() throws LoginException {

        final String token = configManager.require(ConfigKeys.DISCORD_TOKEN);

        return JDABuilder.createDefault(
                        token,
                        EnumSet.of(
                                GatewayIntent.GUILD_MESSAGES,
                                GatewayIntent.GUILD_VOICE_STATES
                        )
                )

                // Bellek optimizasyonu
                .setMemberCachePolicy(MemberCachePolicy.NONE)
                .setChunkingFilter(ChunkingFilter.NONE)

                // Otomatik yeniden bağlan
                .setAutoReconnect(true)

                // Başlangıç durumu
                .setStatus(OnlineStatus.ONLINE)

                .build();
    }

}