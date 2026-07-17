package com.auralis.commands.music;

import com.auralis.commands.Command;
import com.auralis.music.model.QueuedTrack;
import com.auralis.music.service.MusicService;
import com.auralis.util.embed.EmbedFactory;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * ============================================================
 * Play Command
 * ============================================================
 *
 * Loads music from supported providers and starts playback.
 *
 * Supported Sources
 * -----------------
 * • YouTube
 * • YouTube Search
 * • Spotify
 * • SoundCloud
 * • Deezer
 * • Apple Music
 * • Bandcamp
 * • HTTP Stream
 *
 * Responsibilities
 * ----------------
 * • User validation
 * • Voice validation
 * • Permission validation
 * • Query sanitization
 * • Track loading
 * • Queue handling
 * • Playback bootstrap
 *
 * Thread-safe.
 */
public final class PlayCommand
        implements Command {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    PlayCommand.class
            );

    /**
     * Maximum accepted query length.
     *
     * Prevents abuse.
     */
    private static final int MAX_QUERY_LENGTH = 500;

    private final MusicService musicService;

    public PlayCommand(
            MusicService musicService
    ) {

        this.musicService =
                Objects.requireNonNull(
                        musicService,
                        "musicService"
                );

    }

    @Override
    public String getName() {

        return "play";

    }

    @Override
    public CommandData getCommandData() {

        return Commands.slash(
                "play",
                "Şarkı oynatır."
        ).addOption(
                OptionType.STRING,
                "query",
                "Şarkı adı veya URL",
                true
        );

    }

    @Override
    public void execute(
            SlashCommandInteractionEvent event
    ) {

               Objects.requireNonNull(
                event,
                "event"
        );

        /*
         * Slash command acknowledgement.
         */
        event.deferReply().queue();

        Guild guild =
                event.getGuild();

        if (guild == null) {

            replyError(
                    event,
                    "❌ Desteklenmiyor",
                    "Bu komut sadece sunucularda kullanılabilir."
            );

            return;

        }

        Member member =
                event.getMember();

        if (member == null) {

            replyError(
                    event,
                    "❌ Kullanıcı Bulunamadı",
                    "Üye bilgileri alınamadı."
            );

            return;

        }

        if (
                member.getVoiceState() == null
                        ||
                !member.getVoiceState().inAudioChannel()
        ) {

            replyError(
                    event,
                    "🎤 Ses Kanalına Katıl",
                    "Bu komutu kullanmadan önce bir ses kanalına katılmalısın."
            );

            return;

        }

        VoiceChannel channel =
                member.getVoiceState()
                        .getChannel()
                        .asVoiceChannel();

        Member self =
                guild.getSelfMember();

        /*
         * Permission check.
         */
        if (!self.hasPermission(
                channel,
                Permission.VOICE_CONNECT,
                Permission.VOICE_SPEAK
        )) {

            replyError(
                    event,
                    "❌ Yetki Eksik",
                    "Ses kanalına bağlanma veya konuşma iznim yok."
            );

            return;

        }

        /*
         * Bot başka odadaysa taşıtmıyoruz.
         */
        if (
                musicService.isConnected(guild)
                        &&
                guild.getAudioManager().getConnectedChannel() != null
                        &&
                guild.getAudioManager()
                        .getConnectedChannel()
                        .getIdLong()
                        != channel.getIdLong()
        ) {

            replyError(
                    event,
                    "❌ Başka Ses Kanalındayım",
                    "Önce bulunduğum ses kanalına gelmelisin."
            );

            return;

        }

        String query =
                Objects.requireNonNull(
                        event.getOption("query"),
                        "query option"
                ).getAsString();

        query =
                query.trim();

        if (query.isBlank()) {

            replyError(
                    event,
                    "❌ Geçersiz Arama",
                    "Bir şarkı adı veya bağlantı girmelisin."
            );

            return;

        }

        if (query.length() > MAX_QUERY_LENGTH) {

            replyError(
                    event,
                    "❌ Arama Çok Uzun",
                    "Arama metni çok uzun."
            );

            return;

        }

        /*
         * Normalize search query.
         */
        query = cleanQuery(query);

        LOGGER.info(
                "Play request | guild={} user={} query={}",
                guild.getId(),
                event.getUser().getId(),
                query
        );

        QueuedTrack track;

        try {

            track = musicService.play(
                    guild,
                    channel,
                    query,
                    event.getUser().getIdLong()
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed to play query '{}' in guild {}",
                    query,
                    guild.getId(),
                    exception
            );

            replyError(
                    event,
                    "❌ Şarkı Yüklenemedi",
                    """
                    Şarkı yüklenirken beklenmeyen bir hata oluştu.

                    Lütfen tekrar deneyin.
                    """
            );

            return;

        }

        if (track == null) {

            replyError(
                    event,
                    "❌ Sonuç Bulunamadı",
                    "Bu arama için oynatılabilir içerik bulunamadı."
            );

            return;

        }

        LOGGER.info(
                "Queued '{}' requested by {} in guild {}",
                track.getTitle(),
                event.getUser().getId(),
                guild.getId()
        );

        event.getHook()
                .sendMessageEmbeds(

                        EmbedFactory.success(
                                "🎵 Kuyruğa Eklendi",

                                """
                                **%s**

                                🎤 **Sanatçı**
                                %s

                                ⏱️ **Süre**
                                %s

                                👤 **İsteyen**
                                <@%s>
                                """
                                        .formatted(
                                                track.getTitle(),
                                                track.getAuthor(),
                                                formatDuration(
                                                        track.getLength()
                                                ),
                                                event.getUser().getId()
                                        )

                        ).build()

                )
                .queue();

    }

    // =========================================================
    // Helpers
    // =========================================================

    /**
     * Cleans user query before sending it to Lavalink.
     */
    private String cleanQuery(
            String query
    ) {

        String result =
                query.trim();

        /*
         * Remove common YouTube tracking parameters.
         */
        String[] parameters = {
                "&list=",
                "?list=",
                "&si=",
                "?si=",
                "&t=",
                "?t=",
                "&start_radio=",
                "&index=",
                "&pp=",
                "&feature=",
                "&ab_channel="
        };

        for (String parameter : parameters) {

            int index =
                    result.indexOf(parameter);

            if (index != -1) {

                result =
                        result.substring(
                                0,
                                index
                        );

            }

        }

        /*
         * Normal search.
         */
        if (
                !result.startsWith("http://")
                        &&
                !result.startsWith("https://")
        ) {

            result =
                    "ytsearch:" + result;

        }

        return result;

    }

    /**
     * Formats milliseconds to HH:MM:SS or MM:SS.
     */
    private String formatDuration(
            long duration
    ) {

        if (duration <= 0) {

            return "Canlı Yayın";

        }

        long seconds =
                duration / 1000;

        long hours =
                seconds / 3600;

        long minutes =
                (seconds % 3600) / 60;

        long remainingSeconds =
                seconds % 60;

        if (hours > 0) {

            return String.format(
                    "%d:%02d:%02d",
                    hours,
                    minutes,
                    remainingSeconds
            );

        }

        return String.format(
                "%02d:%02d",
                minutes,
                remainingSeconds
        );

    }

    /**
     * Sends an error embed.
     */
    private void replyError(
            SlashCommandInteractionEvent event,
            String title,
            String description
    ) {

        event.getHook()
                .sendMessageEmbeds(

                        EmbedFactory.error(
                                title,
                                description
                        ).build()

                )
                .setEphemeral(true)
                .queue();

    }

    /**
     * Sends a success embed.
     */
    private void replySuccess(
            SlashCommandInteractionEvent event,
            String title,
            String description
    ) {

        event.getHook()
                .sendMessageEmbeds(

                        EmbedFactory.success(
                                title,
                                description
                        ).build()

                )
                .queue();

    }

}