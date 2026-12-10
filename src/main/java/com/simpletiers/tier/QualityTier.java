package com.simpletiers.tier;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * As 11 categorias, da pior para a melhor. A ordem do enum É a ordem da escala:
 * o ordinal é usado para sorteio, upgrade e sincronização de rede.
 * O multiplicador vale para TODOS os atributos ao mesmo tempo.
 */
public enum QualityTier implements StringRepresentable {
    SUPER_POOP("super_poop", -0.25, 0x7B4A1E),
    VERY_POOR("very_poor", -0.20, 0xAA0000),
    POOR("poor", -0.15, 0xFF5555),
    WEAK("weak", -0.10, 0xCC7722),
    DULL("dull", -0.05, 0xAAAAAA),
    NORMAL("normal", 0.0, 0xFFFFFF),
    GOOD("good", 0.05, 0x55FF55),
    RARE("rare", 0.10, 0x5555FF),
    EPIC("epic", 0.15, 0xAA00AA),
    LEGENDARY("legendary", 0.20, 0xFFAA00),
    ULTIMATE("ultimate", 0.25, 0x55FFFF);

    public static final Codec<QualityTier> CODEC = StringRepresentable.fromEnum(QualityTier::values);
    public static final StreamCodec<ByteBuf, QualityTier> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], QualityTier::ordinal);

    private final String id;
    private final double multiplier;
    private final int color;

    QualityTier(String id, double multiplier, int color) {
        this.id = id;
        this.multiplier = multiplier;
        this.color = color;
    }

    public double multiplier() { return multiplier; }
    public int color() { return color; }
    public String langKey() { return "tier.simpletiers." + id; }
    public boolean isMax() { return this == ULTIMATE; }

    /** Próxima categoria (para a mesa de upgrade). Ultimate continua Ultimate. */
    public QualityTier next() { return isMax() ? this : values()[ordinal() + 1]; }

    @Override
    public String getSerializedName() { return id; }
}
