package com.simpletiers.tier;

import com.simpletiers.registry.ModComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class TierLogic {
    private TierLogic() {}

    /**
     * Elegível = item com durabilidade que é ferramenta, armadura ou arma.
     * Detectado pelos componentes do item (não pelo ID), então vale para outros mods.
     * Usa só componentes diretos para não disparar o evento de atributos (evita recursão).
     */
    public static boolean isEligible(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return false;
        if (stack.has(DataComponents.TOOL) || stack.getItem() instanceof ArmorItem) return true;
        ItemAttributeModifiers mods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return mods.modifiers().stream().anyMatch(e -> e.attribute().equals(Attributes.ATTACK_DAMAGE));
    }

    /** Sorteia a categoria na primeira vez que o item é visto. Itens já marcados não são mexidos. */
    public static void ensureRolled(ItemStack stack, RandomSource random) {
        if (stack.isEmpty() || stack.has(ModComponents.TIER_DATA.get()) || !isEligible(stack)) return;
        int base = stack.getMaxDamage();
        QualityTier tier = MaterialLevel.of(stack, base).roll(random);
        apply(stack, tier, base);
    }

    /** Grava a categoria e ajusta a durabilidade máxima. Dano, ataque, armadura e mineração são aplicados por evento. */
    public static void apply(ItemStack stack, QualityTier tier, int baseDurability) {
        stack.set(ModComponents.TIER_DATA.get(), new TierData(tier, baseDurability));
        int newMax = Math.max(1, Math.round(baseDurability * (1.0F + (float) tier.multiplier())));
        stack.set(DataComponents.MAX_DAMAGE, newMax);
        if (stack.getDamageValue() >= newMax) stack.setDamageValue(newMax - 1);
    }

    /** Sobe 1 categoria (usado pela futura Tier Upgrade Table). Retorna false se não der. */
    public static boolean upgrade(ItemStack stack) {
        TierData data = stack.get(ModComponents.TIER_DATA.get());
        if (data == null || data.tier().isMax()) return false;
        apply(stack, data.tier().next(), data.baseDurability());
        return true;
    }
}
