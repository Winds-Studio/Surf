package cn.dreeam.surf.modules.checks.impl;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.ItemCheck;
import cn.dreeam.surf.modules.checks.ItemContext;
import cn.dreeam.surf.modules.checks.SanitizeAction;
import cn.dreeam.surf.util.PlatformUtil;
import cn.dreeam.surf.util.item.ItemUtil;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Map;

public class CheckEnchantments extends ItemCheck {

    public CheckEnchantments() {
        super(Category.GENERAL, "enchantments");
    }

    @Override
    public boolean enabled() {
        return Config.ItemChecks.checkRuleEnchantments;
    }

    @Override
    public boolean appliesTo(ItemStack i) {
        return i.hasItemMeta();
    }

    @Override
    public @Nullable String check(ItemContext ctx) {
        final Object2IntOpenHashMap<Enchantment> maxLevels = ItemUtil.maxEnchantLevels;

        for (Map.Entry<Enchantment, Integer> entry : ctx.meta().getEnchants().entrySet()) {
            final int level = entry.getValue();
            final int maxLevel = maxLevels.getInt(entry.getKey());

            if (maxLevel > 0 && level > maxLevel) {
                return "enchantment " + nameOf(entry.getKey()) + " level " + level + " > " + maxLevel;
            }
        }

        return null;
    }

    @SuppressWarnings("deprecation")
    private static String nameOf(Enchantment enchantment) {
        return PlatformUtil.isNewerAndEqual(13, 0) ? enchantment.getKey().getKey() : enchantment.getName().toLowerCase(Locale.ROOT);
    }

    @Override
    public SanitizeAction sanitize(ItemContext ctx) {
        final Object2IntOpenHashMap<Enchantment> maxLevels = ItemUtil.maxEnchantLevels;
        final boolean noEnchantOnBlock = Config.ItemChecks.checkRuleEnchantmentsNoEnchantOnBlock;
        final boolean allowInapplicable = Config.ItemChecks.checkRuleEnchantmentsAllowInapplicableEnchant;

        final ItemStack i = ctx.item();
        final ItemMeta meta = ctx.editMeta();
        final boolean isBlock = i.getType().isBlock();

        // getEnchants() returns a copy, safe to modify meta in the loop
        meta.getEnchants().forEach((enchant, level) -> {
            // We don't need check canEnchantItem on blocks since we allow enchants on block there
            final boolean shouldRemove = isBlock
                    ? noEnchantOnBlock
                    // Should remove conflict/incompatible ench, since the item is illegal.
                    : !allowInapplicable && !enchant.canEnchantItem(i);

            if (shouldRemove) {
                meta.removeEnchant(enchant);
                return;
            }

            final int maxLevel = maxLevels.getInt(enchant);

            if (maxLevel > 0 && level > maxLevel) {
                meta.addEnchant(enchant, maxLevel, true);
            }
        });

        return SanitizeAction.SANITIZED;
    }
}
