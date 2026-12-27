package org.bukkit.plugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.java.JavaPlugin;

/** Tracks the plugins and permissions, and dispatches events to the event handlers */
public final class SimplePluginManager implements PluginManager {
    private final Server server;
    private final SimpleCommandMap commandMap; // Used by BKCommonLib
    private final List<Plugin> plugins = new ArrayList<>();
    private final Map<String, Permission> permissions = new ConcurrentHashMap<>();

    public SimplePluginManager(Server server, SimpleCommandMap commandMap) {
        this.server = server;
        this.commandMap = commandMap;
    }

    /** Adds a plugin and calls its onLoad() */
    public void loadPlugin(Plugin plugin) {
        plugins.add(plugin);
        try {
            plugin.onLoad();
        } catch (Throwable t) {
            plugins.remove(plugin);
            throw t;
        }
    }

    @Override
    public Plugin getPlugin(String name) {
        for (Plugin plugin : plugins) {
            if (plugin.getName().equalsIgnoreCase(name.replace(' ', '_'))) {
                return plugin;
            }
        }
        return null;
    }

    @Override
    public Plugin[] getPlugins() {
        return plugins.toArray(new Plugin[0]);
    }

    @Override
    public boolean isPluginEnabled(String name) {
        return isPluginEnabled(getPlugin(name));
    }

    @Override
    public boolean isPluginEnabled(Plugin plugin) {
        return plugin != null && plugin.isEnabled();
    }

    @Override
    public void enablePlugin(Plugin plugin) {
        if (plugin.isEnabled()) {
            return;
        }
        registerCommands(plugin);
        try {
            ((JavaPlugin) plugin).setEnabled(true);
        } catch (Throwable t) {
            server.getLogger().log(Level.SEVERE, "Error occurred while enabling " + plugin.getDescription().getFullName(), t);
        }
        HandlerList.bakeAll();
        if (plugin.isEnabled()) {
            callEvent(new PluginEnableEvent(plugin));
        }
    }

    /** Registers the commands declared in the plugin.yml. By default these are handled by the plugin itself. */
    private void registerCommands(Plugin plugin) {
        plugin.getDescription().getCommands().forEach((name, info) -> {
            PluginCommand command = new PluginCommand(name, plugin);
            if (info != null) {
                if (info.get("description") != null) {
                    command.setDescription(info.get("description").toString());
                }
                if (info.get("usage") != null) {
                    command.setUsage(info.get("usage").toString());
                }
                if (info.get("permission") != null) {
                    command.setPermission(info.get("permission").toString());
                }
                if (info.get("aliases") instanceof List<?> aliases) {
                    command.setAliases(aliases.stream().map(String::valueOf).toList());
                } else if (info.get("aliases") != null) {
                    command.setAliases(List.of(info.get("aliases").toString()));
                }
            }
            commandMap.register(plugin.getName().toLowerCase(Locale.ENGLISH), command);
        });
    }

    @Override
    public void disablePlugin(Plugin plugin) {
        if (!plugin.isEnabled()) {
            return;
        }
        callEvent(new PluginDisableEvent(plugin));
        try {
            ((JavaPlugin) plugin).setEnabled(false);
        } catch (Throwable t) {
            server.getLogger().log(Level.SEVERE, "Error occurred while disabling " + plugin.getDescription().getFullName(), t);
        }
        server.getScheduler().cancelTasks(plugin);
        server.getServicesManager().unregisterAll(plugin);
        HandlerList.unregisterAll(plugin);
        server.getMessenger().unregisterIncomingPluginChannel(plugin);
        server.getMessenger().unregisterOutgoingPluginChannel(plugin);
    }

    /** Disables all plugins, in reverse order of enabling */
    public void disablePlugins() {
        for (int i = plugins.size() - 1; i >= 0; i--) {
            disablePlugin(plugins.get(i));
        }
    }

    @Override
    public void callEvent(Event event) {
        for (RegisteredListener registration : event.getHandlers().getRegisteredListeners()) {
            if (!registration.getPlugin().isEnabled()) {
                continue;
            }
            try {
                registration.callEvent(event);
            } catch (Throwable t) {
                Throwable cause = t instanceof EventException && t.getCause() != null ? t.getCause() : t;
                server.getLogger().log(Level.SEVERE, "Could not pass event " + event.getEventName() + " to "
                        + registration.getPlugin().getDescription().getFullName(), cause);
            }
        }
    }

    @Override
    public void registerEvents(Listener listener, Plugin plugin) {
        if (!plugin.isEnabled()) {
            throw new IllegalStateException("Plugin attempted to register " + listener + " while not enabled");
        }

        // Public methods (also of superclasses), and the non-public methods of the class itself
        Set<Method> methods = new LinkedHashSet<>();
        methods.addAll(List.of(listener.getClass().getMethods()));
        methods.addAll(List.of(listener.getClass().getDeclaredMethods()));

        for (Method method : methods) {
            EventHandler annotation = method.getAnnotation(EventHandler.class);
            if (annotation == null || method.isBridge() || method.isSynthetic()) {
                continue;
            }
            if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                plugin.getLogger().severe("Attempted to register an invalid EventHandler method signature \""
                        + method.toGenericString() + "\" in " + listener.getClass());
                continue;
            }
            Class<? extends Event> eventClass = method.getParameterTypes()[0].asSubclass(Event.class);
            method.setAccessible(true);
            EventExecutor executor = (l, event) -> {
                if (!eventClass.isInstance(event)) {
                    return;
                }
                try {
                    method.invoke(l, event);
                } catch (InvocationTargetException ex) {
                    throw new EventException(ex.getCause());
                } catch (Throwable t) {
                    throw new EventException(t);
                }
            };
            registerEvent(eventClass, listener, annotation.priority(), executor, plugin, annotation.ignoreCancelled());
        }
    }

    @Override
    public void registerEvent(Class<? extends Event> event, Listener listener, EventPriority priority, EventExecutor executor, Plugin plugin) {
        registerEvent(event, listener, priority, executor, plugin, false);
    }

    @Override
    public void registerEvent(Class<? extends Event> event, Listener listener, EventPriority priority, EventExecutor executor, Plugin plugin, boolean ignoreCancelled) {
        if (!plugin.isEnabled()) {
            throw new IllegalStateException("Plugin attempted to register " + event + " while not enabled");
        }
        getHandlerList(event).register(new RegisteredListener(listener, executor, priority, plugin, ignoreCancelled));
    }

    /** Events that don't declare a getHandlerList() share the one of the closest superclass that does */
    private static HandlerList getHandlerList(Class<?> eventClass) {
        for (Class<?> type = eventClass; type != null && type != Event.class; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod("getHandlerList");
                if (Modifier.isStatic(method.getModifiers())) {
                    method.setAccessible(true);
                    return (HandlerList) method.invoke(null);
                }
            } catch (NoSuchMethodException ex) {
                // Try superclass
            } catch (ReflectiveOperationException ex) {
                throw new IllegalPluginAccessException("Failed to get handler list of event " + eventClass.getName(), ex);
            }
        }
        throw new IllegalPluginAccessException("Unable to find handler list for event " + eventClass.getName()
                + ". Static getHandlerList method required!", null);
    }

    @Override
    public Permission getPermission(String name) {
        return permissions.get(name.toLowerCase(Locale.ENGLISH));
    }

    @Override
    public void addPermission(Permission perm) {
        if (permissions.putIfAbsent(perm.getName().toLowerCase(Locale.ENGLISH), perm) != null) {
            throw new IllegalArgumentException("The permission " + perm.getName() + " is already defined!");
        }
    }

    @Override
    public void removePermission(Permission perm) {
        removePermission(perm.getName());
    }

    @Override
    public void removePermission(String name) {
        permissions.remove(name.toLowerCase(Locale.ENGLISH));
    }

    @Override
    public Set<Permission> getPermissions() {
        return new LinkedHashSet<>(permissions.values());
    }

    @Override
    public Set<Permission> getDefaultPermissions(boolean op) {
        return permissions.values().stream().filter(p -> p.getDefault().getValue(op)).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    @Override
    public void recalculatePermissionDefaults(Permission perm) {
        // Defaults are looked up when a permission is checked, nothing is cached
    }

    private static final class IllegalPluginAccessException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        IllegalPluginAccessException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
