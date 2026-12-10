package com.simpletiers.event;

import com.simpletiers.SimpleTiers;
import com.simpletiers.registry.ModComponents;
import com.simpletiers.tier.TierData;
import com.simpletiers.tier.TierLogic;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

@EventBusSubscriber(modid = SimpleTiers.MODID)
public final class TierEvents {
    private TierEvents() {}

    /** Sorteia a categoria de qualquer item elegível que apareça no inventário (craft, loot, baús, itens de outros mods). */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            TierLogic.ensureRolled(inv.getItem(i), player.getRandom());
        }
    }

    /** Dano, velocidade de ataque, armadura e resistência: o MESMO percentual, sempre juntos. */
    @SubscribeEvent
    public static void onAttributes(ItemAttributeModifierEvent event) {
        TierData data = event.getItemStack().get(ModComponents.TIER_DATA.get());
        if (data == null || data.tier().multiplier() == 0.0) return;
        double pct = data.tier().multiplier();

        for (ItemAttributeModifiers.Entry entry : List.copyOf(event.getModifiers())) {
            if (entry.modifier().operation() != AttributeModifier.Operation.ADD_VALUE) continue;

            // valor de referência = valor total do atributo para o jogador com esse item
            double reference;
            String name;
            if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) {
                reference = 1.0 + entry.modifier().amount();   // base do jogador = 1
                name = "damage";
            } else if (entry.attribute().equals(Attributes.ATTACK_SPEED)) {
                reference = 4.0 + entry.modifier().amount();   // base do jogador = 4
                name = "attack_speed";
            } else if (entry.attribute().equals(Attributes.ARMOR)) {
                reference = entry.modifier().amount();
                name = "armor";
            } else if (entry.attribute().equals(Attributes.ARMOR_TOUGHNESS)) {
                reference = entry.modifier().amount();
                name = "toughness";
            } else {
                continue;
            }

            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                    SimpleTiers.MODID, "tier_" + name + "_" + entry.slot().getSerializedName());
            event.addModifier(entry.attribute(),
                    new AttributeModifier(id, reference * pct, AttributeModifier.Operation.ADD_VALUE),
                    entry.slot());
        }
    }

    /** Velocidade de mineração: aplica o percentual por cima do que o jogo (e outros mods) já calcularam. */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        TierData data = event.getEntity().getMainHandItem().get(ModComponents.TIER_DATA.get());
        if (data == null || event.getOriginalSpeed() <= 1.0F) return; // mão vazia / ferramenta errada: não mexe
        event.setNewSpeed(event.getNewSpeed() * (1.0F + (float) data.tier().multiplier()));
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        TierData data = event.getItemStack().get(ModComponents.TIER_DATA.get());
        if (data == null) return;
        int percent = (int) Math.round(data.tier().multiplier() * 100);
        Component tierName = Component.translatable(data.tier().langKey())
                .withStyle(s -> s.withColor(data.tier().color()));
        Component line = Component.translatable("tier.simpletiers.label", tierName, String.format("%+d%%", percent));
        List<Component> tooltip = event.getToolTip();
        tooltip.add(Math.min(1, tooltip.size()), line);
    }
}
