package cn.dreeam.surf.modules.checks.impl;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.ItemCheck;
import cn.dreeam.surf.modules.checks.ItemContext;
import cn.dreeam.surf.modules.checks.SanitizeAction;
import cn.dreeam.surf.util.item.ItemUtil;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.Nullable;

public class CheckItemFlags extends ItemCheck {

    public CheckItemFlags() {
        super(Category.GENERAL, "itemflags");
    }

    @Override
    public boolean enabled() {
        return Config.ItemChecks.checkRuleFlags;
    }

    @Override
    public boolean appliesTo(ItemStack i) {
        return i.hasItemMeta();
    }

    @Override
    public @Nullable String check(ItemContext ctx) {
        final ItemMeta meta = ctx.meta();

        if (meta.getItemFlags().isEmpty()) return null;

        final boolean isBanner = isBanner(ctx.item());

        for (ItemFlag flag : ItemUtil.illegalItemFlags) {
            if (!isAllowed(flag, isBanner) && meta.hasItemFlag(flag)) {
                return "item flag " + flag;
            }
        }

        return null;
    }

    @Override
    public SanitizeAction sanitize(ItemContext ctx) {
        final ItemMeta meta = ctx.editMeta();
        final boolean isBanner = isBanner(ctx.item());

        for (ItemFlag flag : ItemUtil.illegalItemFlags) {
            if (!isAllowed(flag, isBanner) && meta.hasItemFlag(flag)) {
                meta.removeItemFlags(flag);
            }
        }

        return SanitizeAction.SANITIZED;
    }

    private static boolean isBanner(ItemStack i) {
        return i.getType().toString().contains("BANNER");
    }

    // Skip ominous banner
    private static boolean isAllowed(ItemFlag flag, boolean isBanner) {
        return isBanner && flag.name().equalsIgnoreCase("HIDE_ADDITIONAL_TOOLTIP");
    }
}
