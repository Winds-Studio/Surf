package cn.dreeam.surf.modules;

import cn.dreeam.surf.Surf;
import cn.dreeam.surf.listener.*;
import cn.dreeam.surf.listener.hook.ListenerRoseStackerItem;
import cn.dreeam.surf.modules.misc.ConnectionEvent;
import cn.dreeam.surf.modules.misc.NetherCheck;
import cn.dreeam.surf.modules.misc.antilag.BlockPhysics;
import cn.dreeam.surf.modules.misc.antilag.MinecartLag;
import cn.dreeam.surf.modules.misc.antilag.Offhand;
import cn.dreeam.surf.modules.misc.antilag.WitherSpawn;
import cn.dreeam.surf.modules.misc.patch.BookBan;
import cn.dreeam.surf.modules.misc.patch.BucketEvent;
import cn.dreeam.surf.modules.misc.patch.ChunkBan;
import cn.dreeam.surf.modules.misc.patch.DispenserCrash;
import cn.dreeam.surf.modules.misc.patch.GateWay;
import cn.dreeam.surf.modules.misc.patch.NBTBan;
import cn.dreeam.surf.modules.misc.patch.PreventEnderPearlClip;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModuleManager {

    private static List<SurfModule> enabledModules = List.of();

    // Register new modules here
    private static List<Supplier<SurfModule>> modules() {
        final List<Supplier<SurfModule>> modules = new ArrayList<>(List.of(
                // Item check triggers & general checks
                ListenerBasic::new,
                ListenerBlock::new,
                ListenerDamage::new,
                ListenerEntityDamage::new,
                ListenerPotion::new,

                // AntiLag
                BlockPhysics::new,
                MinecartLag::new,
                Offhand::new,
                WitherSpawn::new,

                // Patches
                BookBan::new,
                BucketEvent::new,
                ChunkBan::new,
                DispenserCrash::new,
                GateWay::new,
                NBTBan::new,
                PreventEnderPearlClip::new,

                // Misc
                ConnectionEvent::new,
                NetherCheck::new
        ));

        // Hooks, only touch the classes when the target plugin presents
        if (Surf.getInstance().isRoseStackerEnabled) {
            modules.add(ListenerRoseStackerItem::new);
        }

        return modules;
    }

    // Must be called after config loaded
    public static void reload(Plugin plugin) {
        disableAll();

        final List<SurfModule> enabled = new ArrayList<>();

        for (Supplier<SurfModule> supplier : modules()) {
            final SurfModule module = supplier.get();

            if (module.shouldEnable()) {
                plugin.getServer().getPluginManager().registerEvents(module, plugin);
                enabled.add(module);
            }
        }

        enabledModules = enabled;
    }

    public static void disableAll() {
        enabledModules.forEach(HandlerList::unregisterAll);
        enabledModules = List.of();
    }
}
