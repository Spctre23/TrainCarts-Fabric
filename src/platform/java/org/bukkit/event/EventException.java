package org.bukkit.event;

public class EventException extends Exception {
    private static final long serialVersionUID = 1L;

    public EventException(Throwable cause) {
        super(cause);
    }

    public EventException(Throwable cause, String message) {
        super(message, cause);
    }
}
