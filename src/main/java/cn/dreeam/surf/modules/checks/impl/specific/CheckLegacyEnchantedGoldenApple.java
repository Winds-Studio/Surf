package cn.dreeam.surf.modules.checks.impl.specific;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.ItemCheck;
import cn.dreeam.surf.modules.checks.ItemContext;
import cn.dreeam.surf.modules.checks.SanitizeAction;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public class CheckLegacyEnchantedGoldenApple extends ItemCheck {

    public CheckLegacyEnchantedGoldenApple() {
        super(Category.SPECIFIC, "legacyenchantedgoldenapple");
    }

    @Override
    public boolean enabled() {
        return Config.ItemChecks.checkRuleRemoveLegacyEnchantedGoldenApple;
    }

    @Override
    public boolean appliesTo(ItemStack i) {
        return i.getType() == Material.GOLDEN_APPLE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public @Nullable String check(ItemContext ctx) {
        // Code from https://github.com/xGinko/AnarchyExploitFixes/blob/b82a47bc23462900ece0ec3c30cfce0b25ff36f9/src/main/java/me/moomoo/anarchyexploitfixes/Main.java#L299
        final String itemData = ctx.item().getData().toString();
        final boolean isLegacy = itemData.equals("GOLDEN_APPLE(0)") || itemData.equals("GOLDEN_APPLE(1)") || itemData.equals("GOLDEN_APPLE0");

        return isLegacy ? "legacy golden apple data " + itemData : null;
    }

    @Override
    public SanitizeAction sanitize(ItemContext ctx) {
        return SanitizeAction.REMOVE;
    }
}
