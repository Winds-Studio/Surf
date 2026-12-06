package cn.dreeam.surf.listener.hook;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.SurfModule;
import cn.dreeam.surf.modules.checks.ItemCheckHandler;
import cn.dreeam.surf.util.MessageUtil;
import dev.rosewood.rosestacker.event.ItemPickupEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;

public class ListenerRoseStackerItem extends SurfModule {

    @Override
    public boolean shouldEnable() {
        return Config.ItemChecks.checkTriggerOnPickup;
    }

    @EventHandler(ignoreCancelled = true)
    private void onPickup(ItemPickupEvent event) {
        final ItemStack i = event.getStackedItem().getItem().getItemStack();
        final Entity entity = event.getEntity();

        if (ItemCheckHandler.scanSingleItemOrReact(i, entity)) {
            event.setCancelled(true);
            event.getStackedItem().getItem().remove();
            if (entity instanceof Player player) {
                MessageUtil.sendMessage(player, "&6You can not pick up this illegal item.");
            } else {
                MessageUtil.println(String.format(
                        "%s try to pick up an illegal item at %s",
                        event.getEntity().getName().toLowerCase(),
                        MessageUtil.locToString(event.getStackedItem().getLocation())
                ));
            }
        }
    }
}
