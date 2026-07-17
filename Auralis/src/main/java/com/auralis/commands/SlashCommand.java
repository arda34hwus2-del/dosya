package com.auralis.commands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;

/**
 * Base contract for all slash commands.
 */
public interface SlashCommand {

    /**
     * Returns the command definition used when registering
     * slash commands with Discord.
     *
     * @return command data
     */
    CommandData getCommandData();

    /**
     * Executes the command.
     *
     * @param event Slash command interaction
     */
    void execute(SlashCommandInteractionEvent event);

}