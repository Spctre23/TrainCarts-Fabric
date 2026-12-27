package org.bukkit.configuration.serialization;

import java.util.Map;

/**
 * Can be stored in a configuration. Implementations must have a constructor with a Map parameter, or a
 * static deserialize / valueOf method.
 */
public interface ConfigurationSerializable {
    Map<String, Object> serialize();
}
