package cn.dreeam.surf.modules.checks;

import cn.dreeam.surf.perm.PermissionNodes;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Base class of item checks.
 * <p>
 * To add a new check, extend this class, add its options to {@link cn.dreeam.surf.config.Config.ItemChecks},
 * then add it to {@link ItemCheckRegistry}.
 * Bypass permission is derived from the category and id: {@code surf.bypass.check.<item|specific>.<id>}
 */
public abstract class ItemCheck {

    public enum Category {
        // Checks for data that every item may have, e.g. enchantments, amount
        GENERAL("item-checks.rules.general.", PermissionNodes.BYPASS_ITEM_CHECK),
        // Checks for specific items, e.g. potion
        SPECIFIC("item-checks.rules.specific.", PermissionNodes.BYPASS_SPECIFIC_ITEM_CHECK);

        private final String configPrefix;
        private final String permissionParent;

        Category(String configPrefix, String permissionParent) {
            this.configPrefix = configPrefix;
            this.permissionParent = permissionParent;
        }

        public String permissionParent() {
            return permissionParent;
        }
    }

    private final Category category;
    private final String id;

    protected ItemCheck(Category category, String id) {
        this.category = category;
        this.id = id;
    }

    public final String id() {
        return id;
    }

    public final Category category() {
        return category;
    }

    public final String permission() {
        return category.permissionParent + "." + id;
    }

    // Config option enabled & supported on current platform
    public abstract boolean enabled();

    // Cheap pre-filter, avoid accessing item meta here if possible
    public abstract boolean appliesTo(ItemStack i);

    // Returns the reason if the item is illegal, otherwise null
    public abstract @Nullable String check(ItemContext ctx);

    // Only called when check() returns non-null
    public abstract SanitizeAction sanitize(ItemContext ctx);
}
