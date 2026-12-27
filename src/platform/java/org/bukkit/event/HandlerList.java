package org.bukkit.event;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

/** The handlers registered for a type of event, sorted by priority */
public class HandlerList {
    private static final List<HandlerList> ALL_LISTS = new ArrayList<>();

    private final List<RegisteredListener> listeners = new ArrayList<>();
    private volatile RegisteredListener[] handlers;

    public HandlerList() {
        synchronized (ALL_LISTS) {
            ALL_LISTS.add(this);
        }
    }

    public synchronized void register(RegisteredListener listener) {
        if (listeners.contains(listener)) {
            throw new IllegalStateException("This listener is already registered to priority " + listener.getPriority());
        }
        listeners.add(listener);
        handlers = null;
    }

    public synchronized void unregister(RegisteredListener listener) {
        removeIf(l -> l == listener);
    }

    public synchronized void unregister(Plugin plugin) {
        removeIf(l -> l.getPlugin() == plugin);
    }

    public synchronized void unregister(Listener listener) {
        removeIf(l -> l.getListener() == listener);
    }

    private synchronized void removeIf(Predicate<RegisteredListener> filter) {
        if (listeners.removeIf(filter)) {
            handlers = null;
        }
    }

    /** Replaces each of the listeners. Not part of the Bukkit API. */
    public synchronized void replaceAll(UnaryOperator<RegisteredListener> replacer) {
        listeners.replaceAll(replacer);
        handlers = null;
    }

    public synchronized void bake() {
        if (handlers == null) {
            RegisteredListener[] baked = listeners.toArray(new RegisteredListener[0]);
            java.util.Arrays.sort(baked, Comparator.comparing(RegisteredListener::getPriority));
            handlers = baked;
        }
    }

    public RegisteredListener[] getRegisteredListeners() {
        RegisteredListener[] handlers;
        while ((handlers = this.handlers) == null) {
            bake();
        }
        return handlers;
    }

    public static void bakeAll() {
        getHandlerLists().forEach(HandlerList::bake);
    }

    public static void unregisterAll() {
        getHandlerLists().forEach(list -> list.removeIf(l -> true));
    }

    public static void unregisterAll(Plugin plugin) {
        getHandlerLists().forEach(list -> list.unregister(plugin));
    }

    public static void unregisterAll(Listener listener) {
        getHandlerLists().forEach(list -> list.unregister(listener));
    }

    public static ArrayList<HandlerList> getHandlerLists() {
        synchronized (ALL_LISTS) {
            return new ArrayList<>(ALL_LISTS);
        }
    }
}
