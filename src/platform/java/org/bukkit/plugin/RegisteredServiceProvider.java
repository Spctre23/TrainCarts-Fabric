package org.bukkit.plugin;

/** A service that is registered with the {@link ServicesManager} */
public class RegisteredServiceProvider<T> {
    private final Class<T> service;
    private final T provider;
    private final Plugin plugin;

    public RegisteredServiceProvider(Class<T> service, T provider, Plugin plugin) {
        this.service = service;
        this.provider = provider;
        this.plugin = plugin;
    }

    public Class<T> getService() {
        return service;
    }

    public T getProvider() {
        return provider;
    }

    public Plugin getPlugin() {
        return plugin;
    }
}
