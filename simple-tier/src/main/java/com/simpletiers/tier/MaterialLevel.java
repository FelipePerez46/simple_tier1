package com.simpletiers.tier;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/**
 * "Nível" do material do item. É descoberto pelas PROPRIEDADES do item (durabilidade),
 * não pelo ID, então ferramentas de outros mods se encaixam sozinhas.
 *
 * Pesos em %, na ordem de QualityTier (Super Poop ... Ultimate). Cada linha soma 100.
 * Só a coluna Ultimate (madeira 1%, netherite 5%) veio de você; o resto é ponto de partida.
 */
public enum MaterialLevel {
    //        SPoop VPoor Poor Weak Dull Norm Good Rare Epic Lend Ultm
    LOW      (new int[]{14,   16,  16,  15,  12,  10,   7,   5,   3,   1,   1}),   // madeira, ouro, couro
    STONE    (new int[]{10,   13,  15,  15,  13,  11,   8,   6,   4,   3,   2}),
    IRON     (new int[]{ 7,   10,  13,  14,  14,  13,  10,   8,   5,   3,   3}),
    DIAMOND  (new int[]{ 4,    6,   9,  12,  14,  15,  13,  11,   7,   5,   4}),
    NETHERITE(new int[]{ 2,    3,   5,   8,  11,  14,  16,  15,  11,  10,   5});

    private final int[] weights;
    private final int total;

    MaterialLevel(int[] weights) {
        if (weights.length != QualityTier.values().length) {
            throw new IllegalStateException("Tabela de pesos com tamanho errado");
        }
        this.weights = weights;
        int sum = 0;
        for (int w : weights) sum += w;
        this.total = sum;
    }

    public QualityTier roll(RandomSource random) {
        int n = random.nextInt(total);
        for (int i = 0; i < weights.length; i++) {
            n -= weights[i];
            if (n < 0) return QualityTier.values()[i];
        }
        return QualityTier.NORMAL;
    }

    /** Limiares de durabilidade (ajustáveis). Vanilla: madeira 59, pedra 131, ferro 250, diamante 1561, netherite 2031. */
    public static MaterialLevel of(ItemStack stack, int baseDurability) {
        if (stack.getItem() instanceof ArmorItem armor) {
            // divide pela durabilidade-base da peça para obter o multiplicador do material (couro 5, ferro 15, diamante 33, netherite 37)
            int mult = baseDurability / Math.max(1, armor.getType().getDurability(1));
            if (mult < 10) return LOW;
            if (mult <= 15) return IRON;
            if (mult < 35) return DIAMOND;
            return NETHERITE;
        }
        if (baseDurability < 100) return LOW;
        if (baseDurability < 200) return STONE;
        if (baseDurability < 500) return IRON;
        if (baseDurability < 1800) return DIAMOND;
        return NETHERITE;
    }
}
