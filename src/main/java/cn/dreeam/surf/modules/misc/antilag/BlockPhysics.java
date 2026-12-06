package cn.dreeam.surf.modules.misc.antilag;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.SurfModule;
import cn.dreeam.surf.util.Util;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockFromToEvent;

public class BlockPhysics extends SurfModule {

    @Override
    public boolean shouldEnable() {
        return Config.AntiLag.limitLiquidSpreadEnabled;
    }

    @EventHandler
    public void onLiquidSpread(BlockFromToEvent event) {
        if (Util.getTps() <= Config.AntiLag.limitLiquidSpreadDisableTPS) {
            if (event.getBlock().isLiquid()) {
                event.setCancelled(true);
            }
        }
    }
}