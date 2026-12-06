package cn.dreeam.surf.modules.checks;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.impl.*;
import cn.dreeam.surf.modules.checks.impl.specific.*;
import cn.dreeam.surf.perm.PermissionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ItemCheckRegistry {

    // Register new checks here
    private static final List<Supplier<ItemCheck>> CHECKS = List.of(
            CheckAmount::new,
            CheckDurability::new,
            CheckEnchantments::new,
            CheckItemAttributes::new,
            CheckItemFlags::new,
            CheckUnbreakable::new,

            CheckLegacyEnchantedGoldenApple::new,
            CheckPotion::new
    );

    // Everything that a scan needs, swapped as a whole on reload
    public record Snapshot(ItemCheck[] checks, CheckResultAction action, boolean log) {
    }

    private static volatile Snapshot snapshot = new Snapshot(new ItemCheck[0], CheckResultAction.NONE, false);

    // Must be called after config loaded
    public static void reload() {
        final List<ItemCheck> activeChecks = new ArrayList<>();

        for (Supplier<ItemCheck> supplier : CHECKS) {
            final ItemCheck check = supplier.get();

            PermissionManager.registerBypassPermission(check);

            if (check.enabled()) {
                activeChecks.add(check);
            }
        }

        snapshot = new Snapshot(activeChecks.toArray(new ItemCheck[0]), Config.ItemChecks.checkResultAction, Config.ItemChecks.checkResultLog);
    }

    public static Snapshot snapshot() {
        return snapshot;
    }
}
