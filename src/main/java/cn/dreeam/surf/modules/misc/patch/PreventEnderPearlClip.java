package cn.dreeam.surf.modules.misc.patch;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.SurfModule;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerTeleportEvent;

public class PreventEnderPearlClip extends SurfModule {

    @Override
    public boolean shouldEnable() {
        return Config.Patch.preventTeleportToBlock;
    }

    @EventHandler(ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        // Only check for ender pearl teleportation
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.ENDER_PEARL) return;

        Location toBlock = event.getTo().getBlock().getLocation();
        Location fromBlock = event.getFrom().getBlock().getLocation();

        // Prevent teleport to same block location to try stuck in the block
        if (toBlock.getX() == fromBlock.getX() && toBlock.getY() == fromBlock.getY() && toBlock.getZ() == fromBlock.getZ()) {
            event.setCancelled(true);
        }
    }
}
