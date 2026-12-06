package cn.dreeam.surf.modules.checks.impl;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.ItemCheck;
import cn.dreeam.surf.modules.checks.ItemContext;
import cn.dreeam.surf.modules.checks.SanitizeAction;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public class CheckUnbreakable extends ItemCheck {

    public CheckUnbreakable() {
        super(Category.GENERAL, "unbreakable");
    }

    @Override
    public boolean enabled() {
        return Config.ItemChecks.checkRuleUnbreakable;
    }

    @Override
    public boolean appliesTo(ItemStack i) {
        return i.hasItemMeta();
    }

    @Override
    public @Nullable String check(ItemContext ctx) {
        return ctx.meta().isUnbreakable() ? "unbreakable" : null;
    }

    @Override
    public SanitizeAction sanitize(ItemContext ctx) {
        ctx.editMeta().setUnbreakable(false);
        return SanitizeAction.SANITIZED;
    }
}
