package cn.dreeam.surf.modules.misc;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.SurfModule;
import cn.dreeam.surf.util.MessageUtil;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;

public class NetherCheck extends SurfModule {

    @Override
    public boolean shouldEnable() {
        return Config.Misc.netherEnabled;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        World world = event.getTo().getWorld();

        // check whether nether world and player has bypass perm
        if (world.getEnvironment() != Environment.NETHER || player.hasPermission("surf.bypass.netherroof")) {
            return;
        }

        // is in nether roof
        if (event.getTo().getBlockY() > Config.Misc.netherTopLayer) {
            event.setCancelled(true);
            if (Config.Misc.netherTopBottomDoDamage) {
                player.damage(20);
            }
            MessageUtil.sendMessage(player, Config.Misc.netherTopMessage);
        // is in nether bottom
        } else if (event.getTo().getBlockY() < Config.Misc.netherBottomLayer) {
            event.setCancelled(true);
            if (Config.Misc.netherTopBottomDoDamage) {
                player.damage(20);
            }
            MessageUtil.sendMessage(player, Config.Misc.netherBottomMessage);
        }
    }
}
