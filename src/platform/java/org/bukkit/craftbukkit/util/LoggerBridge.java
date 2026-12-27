package org.bukkit.craftbukkit.util;

import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.text.MessageFormat;

import org.slf4j.LoggerFactory;

/** Creates java.util.logging loggers that write to the logger of the Minecraft server */
public final class LoggerBridge {

    private LoggerBridge() {
    }

    public static Logger create(String name) {
        Logger logger = Logger.getLogger(name);
        logger.setUseParentHandlers(false);
        for (Handler handler : logger.getHandlers()) {
            logger.removeHandler(handler);
        }
        logger.addHandler(new Slf4jHandler(LoggerFactory.getLogger(name)));
        return logger;
    }

    private static final class Slf4jHandler extends Handler {
        private final org.slf4j.Logger target;

        Slf4jHandler(org.slf4j.Logger target) {
            this.target = target;
        }

        @Override
        public void publish(LogRecord record) {
            String message = record.getMessage();
            Object[] params = record.getParameters();
            if (message != null && params != null && params.length > 0) {
                try {
                    message = MessageFormat.format(message, params);
                } catch (IllegalArgumentException ex) {
                    // Not a pattern, log as-is
                }
            }
            int level = record.getLevel().intValue();
            if (level >= Level.SEVERE.intValue()) {
                target.error(message, record.getThrown());
            } else if (level >= Level.WARNING.intValue()) {
                target.warn(message, record.getThrown());
            } else if (level >= Level.INFO.intValue()) {
                target.info(message, record.getThrown());
            } else {
                target.debug(message, record.getThrown());
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }
}
