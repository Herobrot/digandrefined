package com.herobrot.digandrefined.loot;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.herobrot.digandrefined.item.PickMaterial;
import com.herobrot.digandrefined.registry.ModTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class GradedDropFunction extends LootItemConditionalFunction.ContextUser {
    private static final Codec<Map<String, Map<String, GradeWeights>>> WEIGHTS_CODEC =
            Codec.unboundedMap(Codec.STRING, Codec.unboundedMap(Codec.STRING, GradeWeights.CODEC));

    public static final MapCodec<GradedDropFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> commonFields(i)
            .and(i.group(
                    Item.CODEC.fieldOf("impure_item").forGetter(f -> f.impureItem),
                    Item.CODEC.fieldOf("pure_item").forGetter(f -> f.pureItem),
                    ContextIntProviders.CODEC.optionalFieldOf("impure_count").forGetter(f -> f.impureCount),
                    WEIGHTS_CODEC.fieldOf("weights").forGetter(f -> f.weights)))
            .apply(i, GradedDropFunction::new));

    private enum Outcome { IMPURE, NORMAL, PURE }

    private final Holder<Item> impureItem;
    private final Holder<Item> pureItem;
    private final Optional<Holder<ContextIntProvider>> impureCount;
    private final Map<String, Map<String, GradeWeights>> weights;

    public GradedDropFunction(Optional<Holder<LootItemCondition>> condition, Holder<Item> impureItem,
                              Holder<Item> pureItem, Optional<Holder<ContextIntProvider>> impureCount,
                              Map<String, Map<String, GradeWeights>> weights) {
        super(condition);
        this.impureItem = impureItem;
        this.pureItem = pureItem;
        this.impureCount = impureCount;
        this.weights = weights;
    }

    @Override
    public @NotNull MapCodec<GradedDropFunction> codec() { return MAP_CODEC; }

    @Override
    public @NotNull Set<ContextKey<?>> getRequiredParams() { return Set.of(LootContextParams.TOOL); }

    @Override
    protected void validateCustom(@NotNull ValidationContext context) {
        super.validateCustom(context);
        Validatable.validateHolder(context, "impure_count", this.impureCount);
    }

    @Override
    protected @NotNull ItemStack run(@NotNull ItemStack stack, LootContext context) {
        GradeWeights row = findRow(context.getOptional(LootContextParams.TOOL));
        if (row == null) return stack;

        WeightedList.Builder<Outcome> builder = WeightedList.builder();
        if (row.impure() > 0) builder.add(Outcome.IMPURE, row.impure());
        if (row.normal() > 0) builder.add(Outcome.NORMAL, row.normal());
        if (row.pure() > 0) builder.add(Outcome.PURE, row.pure());
        WeightedList<Outcome> list = builder.build();
        if (list.isEmpty()) return stack;

        return switch (list.getRandomOrThrow(context.getRandom())) {
            case NORMAL -> stack;
            case IMPURE -> new ItemStack(impureItem.value(),
                    impureCount.map(count -> count.value().getInt(context)).orElse(stack.getCount()));
            case PURE -> new ItemStack(pureItem.value(), stack.getCount());
        };
    }

    private GradeWeights findRow(ItemInstance tool) {
        if (tool != null)
            for (PickMaterial material : PickMaterial.values())
                if (tool.is(material.tag())) {
                    String grade = tool.is(ModTags.PICKAXE_IMPURE)
                            ? material.impureKey() : tool.is(ModTags.PICKAXE_PURE)
                            ? material.pureKey() : "normal";
                    GradeWeights found = lookup(material.id(), grade);
                    if (found != null) return found;
                    break;
                }
        return poorestRow();
    }

    private GradeWeights poorestRow() {
        for (PickMaterial material : PickMaterial.values()) {
            GradeWeights found = lookup(material.id(), "normal");
            if (found != null) return found;
        }
        return null;
    }

    private GradeWeights lookup(String material, String grade) {
        Map<String, GradeWeights> byGrade = weights.get(material);
        return byGrade == null ? null : byGrade.get(grade);
    }

    public static LootItemConditionalFunction.Builder<?> builder(Holder<Item> impureItem, Holder<Item> pureItem, Optional<Holder<ContextIntProvider>> impureCount, Map<String, Map<String, GradeWeights>> weights) {
        return simpleBuilder(conditions -> new GradedDropFunction(conditions, impureItem, pureItem, impureCount, weights));
    }
}