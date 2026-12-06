package cn.dreeam.surf.modules;

import org.bukkit.event.Listener;

/**
 * Base class of feature modules.
 * <p>
 * To add a new module, extend this class, add its options to {@link cn.dreeam.surf.config.Config},
 * then add it to {@link ModuleManager}.
 * Modules are only registered as listener when enabled, and re-registered on reload,
 * so event handlers don't need to check the enabled option again.
 */
public abstract class SurfModule implements Listener {

    // Read from Config, called after config loaded
    public abstract boolean shouldEnable();
}
