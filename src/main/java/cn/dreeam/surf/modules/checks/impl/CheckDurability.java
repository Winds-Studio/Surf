package cn.dreeam.surf.modules.checks.impl;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.ItemCheck;
import cn.dreeam.surf.modules.checks.ItemContext;
import cn.dreeam.surf.modules.checks.SanitizeAction;
import cn.dreeam.surf.util.PlatformUtil;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.jspecify.annotations.Nullable;

public class CheckDurability extends ItemCheck {

    // Since 1.13, durability is stored as damage in item meta
    private static final boolean DAMAGE_IN_META = PlatformUtil.isNewerAndEqual(13, 0);

    public CheckDurability() {
        super(Category.GENERAL, "durability");
    }

    @Override
    public boolean enabled() {
        return Config.ItemChecks.checkRuleDurability;
    }

    @Override
    public boolean appliesTo(ItemStack i) {
        // Before 1.13, durability is also the data value of non-damageable items (e.g. wool color)
        return DAMAGE_IN_META ? i.hasItemMeta() : i.getType().getMaxDurability() > 0;
    }

    @Override
    public @Nullable String check(ItemContext ctx) {
        final int damage = getDamage(ctx);
        final int maxDurability = ctx.item().getType().getMaxDurability();

        return damage > maxDurability || damage < 0
                ? "durability " + damage + " out of range [0, " + maxDurability + "]"
                : null;
    }

    @Override
    public SanitizeAction sanitize(ItemContext ctx) {
        setDamage(ctx, getDamage(ctx) < 0 ? 0 : ctx.item().getType().getMaxDurability());
        return SanitizeAction.SANITIZED;
    }

    @SuppressWarnings("deprecation")
    private static int getDamage(ItemContext ctx) {
        if (!DAMAGE_IN_META) return ctx.item().getDurability();

        return ctx.meta() instanceof Damageable damageable ? damageable.getDamage() : 0;
    }

    @SuppressWarnings("deprecation")
    private static void setDamage(ItemContext ctx, int damage) {
        if (!DAMAGE_IN_META) {
            ctx.item().setDurability((short) damage);
            return;
        }

        if (ctx.editMeta() instanceof Damageable damageable) {
            damageable.setDamage(damage);
        }
    }
}
