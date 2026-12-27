package org.bukkit.command;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;

public class SimpleCommandMap implements CommandMap {
    protected final Map<String, Command> knownCommands = new LinkedHashMap<>();
    private final BiConsumer<String, Command> registrar;

    /** @param registrar Called with the label and command to make it available on the server */
    public SimpleCommandMap(BiConsumer<String, Command> registrar) {
        this.registrar = registrar;
    }

    @Override
    public boolean register(String fallbackPrefix, Command command) {
        boolean registered = registerLabel(command.getName(), command);
        registerLabel(fallbackPrefix + ":" + command.getName(), command);
        for (String alias : command.getAliases()) {
            registerLabel(alias, command);
        }
        return registered;
    }

    private boolean registerLabel(String label, Command command) {
        String key = label.toLowerCase(Locale.ENGLISH).trim();
        if (knownCommands.putIfAbsent(key, command) != null) {
            return false;
        }
        registrar.accept(key, command);
        return true;
    }

    @Override
    public Command getCommand(String name) {
        return knownCommands.get(name.toLowerCase(Locale.ENGLISH));
    }

    public Collection<Command> getCommands() {
        return knownCommands.values();
    }
}
