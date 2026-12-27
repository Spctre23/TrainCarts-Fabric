package org.bukkit.plugin;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.bukkit.Bukkit;
import org.bukkit.event.server.ServiceRegisterEvent;
import org.bukkit.event.server.ServiceUnregisterEvent;

public class SimpleServicesManager implements ServicesManager {
    private final List<RegisteredServiceProvider<?>> registrations = new CopyOnWriteArrayList<>();

    @Override
    public <T> void register(Class<T> service, T provider, Plugin plugin) {
        RegisteredServiceProvider<T> registration = new RegisteredServiceProvider<>(service, provider, plugin);
        registrations.add(registration);
        Bukkit.getPluginManager().callEvent(new ServiceRegisterEvent(registration));
    }

    @Override
    public void unregisterAll(Plugin plugin) {
        for (RegisteredServiceProvider<?> registration : registrations) {
            if (registration.getPlugin() == plugin && registrations.remove(registration)) {
                Bukkit.getPluginManager().callEvent(new ServiceUnregisterEvent(registration));
            }
        }
    }

    @Override
    public <T> T load(Class<T> service) {
        RegisteredServiceProvider<T> registration = getRegistration(service);
        return registration == null ? null : registration.getProvider();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> RegisteredServiceProvider<T> getRegistration(Class<T> service) {
        for (RegisteredServiceProvider<?> registration : registrations) {
            if (registration.getService() == service) {
                return (RegisteredServiceProvider<T>) registration;
            }
        }
        return null;
    }
}
