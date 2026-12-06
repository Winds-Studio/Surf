package cn.dreeam.surf.perm;

import cn.dreeam.surf.modules.checks.ItemCheck;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;
import org.jspecify.annotations.Nullable;

public class PermissionManager {

    // Resolve bypass permissions only once under each event trigger.
    // Intends to prevent checking player permissions when every item check module has been called.
    //
    // Since Spigot/Paper doesn't provide a permission update event, we can only use this way
    // to reduce the calling count of `Player#hasPermission`.
    //
    // The result is local to each scan, so concurrent scans (e.g. on Folia) won't affect each other.
    // Index of the result matches the index of the given checks.
    public static boolean[] bypassStates(@Nullable Player player, ItemCheck[] checks) {
        final boolean[] states = new boolean[checks.length];

        if (player == null) return states;

        for (int i = 0; i < checks.length; i++) {
            states[i] = player.hasPermission(checks[i].permission());
        }

        return states;
    }

    // Register bypass permission of the check as a child of its category parent node,
    // so that new checks don't need to be declared in plugin.yml
    public static void registerBypassPermission(ItemCheck check) {
        final PluginManager pluginManager = Bukkit.getPluginManager();

        if (pluginManager.getPermission(check.permission()) != null) return;

        final Permission permission = new Permission(check.permission(), PermissionDefault.OP);

        pluginManager.addPermission(permission);
        permission.addParent(check.category().permissionParent(), true);
    }
}
