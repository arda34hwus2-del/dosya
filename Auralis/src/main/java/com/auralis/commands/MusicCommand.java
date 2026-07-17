package com.auralis.commands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

/**
 * Base contract for all slash commands.
 */
public interface MusicCommand {

    /**
     * Slash command name.
     *
     * @return command name
     */
    String getName();

    /**
     * Slash command description.
     *
     * @return description
     */
    String getDescription();

    /**
     * Executes the command.
     *
     * @param event Slash command event
     */
    void execute(SlashCommandInteractionEvent event);

}