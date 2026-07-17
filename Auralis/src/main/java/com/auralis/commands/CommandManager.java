package com.auralis.commands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class CommandManager {

    private final Map<String, Command> commands = new HashMap<>();

    public void register(Command command) {
        commands.put(command.getName(), command);
    }

    public Command getCommand(String name) {
        return commands.get(name);
    }

    public Collection<Command> getCommands() {
        return commands.values();
    }

    public void handle(SlashCommandInteractionEvent event) {

        Command command = commands.get(event.getName());

        if (command == null) {
            event.reply("❌ Bu komut bulunamadı.")
                    .setEphemeral(true)
                    .queue();
            return;
        }

        command.execute(event);
    }
}