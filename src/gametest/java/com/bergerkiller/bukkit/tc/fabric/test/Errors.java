package com.bergerkiller.bukkit.tc.fabric.test;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.gametest.framework.GameTestHelper;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;

/** Keeps track of errors that are logged. TrainCarts catches most exceptions, so a test doesn't fail because of them. */
final class Errors {
    private static List<String> errors;

    private Errors() {
    }

    static synchronized void track() {
        if (errors != null) {
            return;
        }
        errors = new ArrayList<>();
        AbstractAppender appender = new AbstractAppender("TrainCartsTestErrors", null, null, true, Property.EMPTY_ARRAY) {
            @Override
            public void append(LogEvent event) {
                boolean gameTest = event.getMessage().getFormattedMessage().startsWith("traincarts-gametest:");
                if (event.getLevel().isMoreSpecificThan(Level.ERROR) && !gameTest) {
                    synchronized (Errors.class) {
                        errors.add(event.getMessage().getFormattedMessage() + (event.getThrown() == null ? "" : ": " + event.getThrown()));
                    }
                }
            }
        };
        appender.start();
        ((Logger) LogManager.getRootLogger()).addAppender(appender);
    }

    static synchronized void assertNone(GameTestHelper helper) {
        helper.assertTrue(errors.isEmpty(), "There must be no errors in the log: " + errors);
    }
}
