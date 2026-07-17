package com.auralis.discord;

import com.auralis.commands.Command;
import com.auralis.commands.CommandManager;
import net.dv8tion.jda.api.JDA;

public final class CommandRegistrar {

    private CommandRegistrar() {
    }

    public static void register(JDA jda, CommandManager commandManager) {

        for (Command command : commandManager.getCommands()) {
            jda.upsertCommand(command.getCommandData()).queue();
        }

    }
}