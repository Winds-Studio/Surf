package cn.dreeam.surf.modules.checks.impl;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.ItemCheck;
import cn.dreeam.surf.modules.checks.ItemContext;
import cn.dreeam.surf.modules.checks.SanitizeAction;
import cn.dreeam.surf.util.item.ItemUtil;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public class CheckAmount extends ItemCheck {

    public CheckAmount() {
        super(Category.GENERAL, "amount");
    }

    @Override
    public boolean enabled() {
        return Config.ItemChecks.checkRuleAmount;
    }

    @Override
    public boolean appliesTo(ItemStack i) {
        // Whitelisted materials are allowed to exceed max stack size
        return !ItemUtil.checkRuleAmountWhitelistMaterials.contains(i.getType());
    }

    @Override
    public @Nullable String check(ItemContext ctx) {
        final ItemStack i = ctx.item();

        return i.getAmount() > i.getMaxStackSize()
                ? "amount " + i.getAmount() + " > max stack size " + i.getMaxStackSize()
                : null;
    }

    @Override
    public SanitizeAction sanitize(ItemContext ctx) {
        ctx.item().setAmount(ctx.item().getMaxStackSize());
        return SanitizeAction.SANITIZED;
    }
}
