package cn.dreeam.surf.modules.checks.impl;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.ItemCheck;
import cn.dreeam.surf.modules.checks.ItemContext;
import cn.dreeam.surf.modules.checks.SanitizeAction;
import cn.dreeam.surf.util.PlatformUtil;
import cn.dreeam.surf.util.item.ItemUtil;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.Nullable;

public class CheckItemAttributes extends ItemCheck {

    public CheckItemAttributes() {
        super(Category.GENERAL, "attributes");
    }

    @Override
    public boolean enabled() {
        return Config.ItemChecks.checkRuleAttributes && PlatformUtil.isNewerAndEqual(13, 0);
    }

    @Override
    public boolean appliesTo(ItemStack i) {
        return i.hasItemMeta();
    }

    @Override
    public @Nullable String check(ItemContext ctx) {
        final ItemMeta meta = ctx.meta();

        if (!meta.hasAttributeModifiers()) return null;

        for (Attribute attribute : ItemUtil.illegalAttributes) {
            if (meta.getAttributeModifiers(attribute) != null) {
                return "attribute modifier " + nameOf(attribute);
            }
        }

        return null;
    }

    private static String nameOf(Attribute attribute) {
        return PlatformUtil.isNewerThan(21, 1) ? attribute.key().value() : ItemUtil.getAttributeName(attribute);
    }

    @Override
    public SanitizeAction sanitize(ItemContext ctx) {
        final ItemMeta meta = ctx.editMeta();

        for (Attribute attribute : ItemUtil.illegalAttributes) {
            if (meta.getAttributeModifiers(attribute) != null) {
                meta.removeAttributeModifier(attribute);
            }
        }

        return SanitizeAction.SANITIZED;
    }
}
