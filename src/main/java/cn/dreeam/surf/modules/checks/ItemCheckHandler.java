package cn.dreeam.surf.modules.checks;

import cn.dreeam.surf.perm.PermissionManager;
import cn.dreeam.surf.util.MessageUtil;
import cn.dreeam.surf.util.item.ItemUtil;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public class ItemCheckHandler {

    public static void scanInv(Inventory inv, @Nullable Entity entity, String name) {
        final ItemStack[] contents = inv.getContents();

        // if inventory is empty, skip
        if (contents.length == 0) return;

        final ScanContext scan = ScanContext.create(entity, name);

        for (ItemStack item : contents) {
            // if item is null, skip
            if (item == null || ItemUtil.isAir(item)) continue;

            scanItemOrReact(item, scan);
        }
    }

    // Returns true if the item is illegal
    public static boolean scanSingleItemOrReact(ItemStack i, @Nullable Entity entity) {
        return scanItemOrReact(i, ScanContext.create(entity, entity != null ? entity.getName() : "unknown"));
    }

    // One per event trigger. Holds the checks snapshot and resolved bypass permissions,
    // so concurrent scans (e.g. on Folia) and reload in the middle of a scan won't affect each other.
    private record ScanContext(ItemCheckRegistry.Snapshot snapshot, boolean[] bypassStates, String holder) {

        static ScanContext create(@Nullable Entity entity, String holder) {
            // Only check permissions for the real player
            final Player player = entity instanceof Player serverPlayer ? serverPlayer : null;
            final ItemCheckRegistry.Snapshot snapshot = ItemCheckRegistry.snapshot();

            return new ScanContext(snapshot, PermissionManager.bypassStates(player, snapshot.checks()), holder);
        }
    }

    // Returns true if any check detected the item as illegal
    private static boolean scanItemOrReact(ItemStack i, ScanContext scan) {
        final ItemCheck[] checks = scan.snapshot().checks();
        final CheckResultAction action = scan.snapshot().action();
        final ItemContext ctx = new ItemContext(i);

        boolean isIllegal = false;

        for (int idx = 0; idx < checks.length; idx++) {
            final ItemCheck itemCheck = checks[idx];

            if (scan.bypassStates()[idx]) continue;
            if (!itemCheck.appliesTo(i)) continue;

            final String reason = itemCheck.check(ctx);
            if (reason == null) continue;

            isIllegal = true;

            if (scan.snapshot().log()) {
                MessageUtil.println(String.format(
                        "Detected illegal item %s on %s, check: %s, reason: %s, action: %s",
                        i.getType(),
                        scan.holder(),
                        itemCheck.id(),
                        reason,
                        action
                ));
            }

            switch (action) {
                case REMOVE -> {
                    i.setAmount(0);
                    return true;
                }
                case SANITIZE -> {
                    if (itemCheck.sanitize(ctx) == SanitizeAction.REMOVE) {
                        i.setAmount(0);
                        return true;
                    }
                }
                case NONE -> {
                }
            }
        }

        ctx.applyMeta();

        return isIllegal;
    }
}
