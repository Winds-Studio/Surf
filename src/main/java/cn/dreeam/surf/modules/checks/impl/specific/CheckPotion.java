package cn.dreeam.surf.modules.checks.impl.specific;

import cn.dreeam.surf.config.Config;
import cn.dreeam.surf.modules.checks.ItemCheck;
import cn.dreeam.surf.modules.checks.ItemContext;
import cn.dreeam.surf.modules.checks.SanitizeAction;
import cn.dreeam.surf.util.item.ItemUtil;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

public class CheckPotion extends ItemCheck {

    public CheckPotion() {
        super(Category.SPECIFIC, "potion");
    }

    @Override
    public boolean enabled() {
        return Config.ItemChecks.checkRulePotion;
    }

    @Override
    public boolean appliesTo(ItemStack i) {
        return ItemUtil.isPotion(i) && i.hasItemMeta();
    }

    @Override
    public @Nullable String check(ItemContext ctx) {
        if (!(ctx.meta() instanceof PotionMeta potionMeta)) return null;

        for (PotionEffect effect : potionMeta.getCustomEffects()) {
            if (ItemUtil.isIllegalEffect(effect)) {
                return "potion effect " + effectName(effect) + " amplifier " + effect.getAmplifier() + " duration " + effect.getDuration();
            }
        }

        return null;
    }

    @SuppressWarnings("deprecation")
    private static String effectName(PotionEffect effect) {
        return effect.getType().getName().toLowerCase(Locale.ROOT);
    }

    @Override
    public SanitizeAction sanitize(ItemContext ctx) {
        return SanitizeAction.REMOVE;
    }
}
