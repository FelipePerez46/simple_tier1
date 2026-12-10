package com.simpletiers.tier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Dado guardado dentro do item.
 * baseDurability é a durabilidade ORIGINAL do item, para o upgrade recalcular sem acumular erro.
 */
public record TierData(QualityTier tier, int baseDurability) {
    public static final Codec<TierData> CODEC = RecordCodecBuilder.create(i -> i.group(
            QualityTier.CODEC.fieldOf("tier").forGetter(TierData::tier),
            Codec.INT.fieldOf("base_durability").forGetter(TierData::baseDurability)
    ).apply(i, TierData::new));

    public static final StreamCodec<ByteBuf, TierData> STREAM_CODEC = StreamCodec.composite(
            QualityTier.STREAM_CODEC, TierData::tier,
            ByteBufCodecs.VAR_INT, TierData::baseDurability,
            TierData::new
    );
}
