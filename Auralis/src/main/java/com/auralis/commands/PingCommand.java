package com.auralis.commands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;

import java.awt.*;
import java.time.Instant;

public final class PingCommand implements Command {

    @Override
    public String getName() {
        return "ping";
    }

    @Override
    public CommandData getCommandData() {
        return Commands.slash(
                "ping",
                "Botun gecikme bilgilerini gösterir."
        );
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {

        long gatewayPing = event.getJDA().getGatewayPing();

        EmbedBuilder embed = new EmbedBuilder();

        embed.setColor(new Color(88, 101, 242)); // Discord mavisi
        embed.setTitle("🏓 Pong!");
        embed.setDescription("Bot başarıyla çalışıyor.");
        embed.addField("📡 Gecikme", gatewayPing + " ms", true);
        embed.addField("🤖 Bot", event.getJDA().getSelfUser().getName(), true);
        embed.addField("🌐 Durum", "Çevrim İçi", true);
        embed.setFooter("Auralis • Profesyonel Müzik Botu");
        embed.setTimestamp(Instant.now());

        event.replyEmbeds(embed.build()).queue();
    }
}