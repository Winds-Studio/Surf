package cn.dreeam.surf.modules.checks;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Item being scanned, shared by all checks in one scan.
 * <p>
 * {@link ItemStack#getItemMeta()} returns a copy every time, so the meta is cached here,
 * and only set back once after all checks are done.
 * <p>
 * Rule for checks: read and modify meta-backed data (enchantments, flags, damage on 1.13+, etc.)
 * only through {@link #meta()} / {@link #editMeta()}. Modifying them on the ItemStack directly
 * will be overwritten by the cached meta. Stack-level data (type, amount) can be accessed by {@link #item()}.
 */
public final class ItemContext {

    private final ItemStack item;
    private ItemMeta meta;
    private boolean metaChanged;

    ItemContext(ItemStack item) {
        this.item = item;
    }

    public ItemStack item() {
        return item;
    }

    // For reading
    public ItemMeta meta() {
        if (meta == null) {
            meta = item.getItemMeta();
        }

        return meta;
    }

    // For modifying, will be set back to the item after the scan
    public ItemMeta editMeta() {
        metaChanged = true;
        return meta();
    }

    void applyMeta() {
        if (metaChanged) {
            item.setItemMeta(meta);
            metaChanged = false;
        }
    }
}
