package com.herobrot.digandrefined.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.ExtraCodecs;

public record GradeWeights(int impure, int normal, int pure) {
    public static final Codec<GradeWeights> CODEC = RecordCodecBuilder.create(i -> i.group(
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("impure").forGetter(GradeWeights::impure),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("normal").forGetter(GradeWeights::normal),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("pure").forGetter(GradeWeights::pure))
            .apply(i, GradeWeights::new));
}