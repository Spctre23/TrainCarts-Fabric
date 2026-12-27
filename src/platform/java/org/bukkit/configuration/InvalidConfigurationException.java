package org.bukkit.configuration;

public class InvalidConfigurationException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidConfigurationException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
