package com.herobrot.digandrefined.block;

import java.util.*;

import com.herobrot.digandrefined.recipe.AlloyInput;
import com.herobrot.digandrefined.recipe.AlloyingRecipe;
import com.herobrot.digandrefined.recipe.ScrapSmeltingRecipe;
import com.herobrot.digandrefined.registry.ModBlockEntities;
import com.herobrot.digandrefined.registry.ModTags;
import com.mojang.serialization.Codec;

import it.unimi.dsi.fastutil.objects.Reference2IntMap.Entry;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.NeoForgeLootContextParams;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public class ForgeBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeCraftingHolder {
    public static final int SLOT_COUNT = 8;
    public static final int DATA_LIT_TIME = 0;
    public static final int DATA_LIT_DURATION = 1;
    public static final int DATA_COOKING_PROGRESS = 2;
    public static final int DATA_COOKING_TOTAL = 3;
    public static final int DATA_TOGGLE = 4;
    public static final int DATA_LIT_TIME_B = 5;
    public static final int DATA_LIT_DURATION_B = 6;
    public static final int DATA_UNLOCKED = 7;
    public static final int DATA_COUNT = 8;
    public static final int TOGGLE_COOK_ONLY = 1;
    public static final int TOGGLE_ALLOY_ONLY = 2;
    private static final int[] FUEL_SLOTS = {1, 5};
    private static final int[] INPUT_SLOTS = {0, 3, 4};
    private static final int[] OUTPUT_SLOTS = {2, 6, 7};
    private static final int[] SLOTS_UP_LOCKED = {0};
    private static final int[] SLOTS_SIDES = {1, 5};
    private static final int[] SLOTS_DOWN = {2, 6, 7, 1};
    private static final Component DEFAULT_NAME = Component.translatable("container.digandrefined.forge");
    private static final Codec<Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC = Codec.unboundedMap(Recipe.KEY_CODEC, Codec.INT);
    private record Candidate(int[] slots, RecipeHolder<?> recipe, ItemStack result, int time, boolean alloy) {}
    private record Op(int[] inputSlots, RecipeHolder<?> recipe, ItemStack result, int outputSlot, int time,
                      boolean alloy) {}
    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int toggleMode; // 0 = automático | 1 = cocción | 2 = aleación
    private final int[] litTime = new int[2];
    private final int[] litTotal = new int[2];
    private final boolean[] coalTimer = new boolean[2];
    private final int[] timerGrade = {-1, -1};
    private int lastUsedTimer = 1;
    private int cookingProgress;
    private int cookingTotalTime;
    private float speedMultiplier = 1.0F;
    private @Nullable Integer lastSignature;
    private boolean cacheUnlocked;
    @SuppressWarnings("unchecked")
    private final Reference2IntOpenHashMap<ResourceKey<Recipe<?>>>[] recipesUsed = new Reference2IntOpenHashMap[OUTPUT_SLOTS.length];
    @SuppressWarnings({"unchecked"})
    private final RecipeHolder<? extends AbstractCookingRecipe>[] cachedRecipes = new RecipeHolder[INPUT_SLOTS.length];
    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int dataId) {
            return switch (dataId) {
                case DATA_LIT_TIME -> syncedLit(0);
                case DATA_LIT_DURATION -> Math.min(litTotal[0], Short.MAX_VALUE);
                case DATA_COOKING_PROGRESS -> cookingProgress;
                case DATA_COOKING_TOTAL -> cookingTotalTime;
                case DATA_TOGGLE -> toggleMode;
                case DATA_LIT_TIME_B -> syncedLit(1);
                case DATA_LIT_DURATION_B -> Math.min(litTotal[1], Short.MAX_VALUE);
                case DATA_UNLOCKED -> isUnlocked() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int dataId, int value) {
            switch (dataId) {
                case DATA_LIT_TIME -> litTime[0] = value;
                case DATA_LIT_DURATION -> litTotal[0] = value;
                case DATA_COOKING_PROGRESS -> cookingProgress = value;
                case DATA_COOKING_TOTAL -> cookingTotalTime = value;
                case DATA_TOGGLE -> {
                    toggleMode = Math.clamp(value, 0, 2);
                    setChanged();
                }
                case DATA_LIT_TIME_B -> litTime[1] = value;
                case DATA_LIT_DURATION_B -> litTotal[1] = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {return DATA_COUNT;}
    };

    public ForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORGE.get(), pos, state);
        for (int i = 0; i < recipesUsed.length; i++) recipesUsed[i] = new Reference2IntOpenHashMap<>();
    }

    public static boolean isFuelA(ItemStack stack) {return stack.has(DataComponents.COOKING_FUEL);}

    public static boolean isFuelB(ItemStack stack) {return stack.is(ModTags.ALLOY_FUELS);}

    private int syncedLit(int timer) {
        return litTotal[timer] > Short.MAX_VALUE ? Mth.floor(((double) litTime[timer] / litTotal[timer]) * Short.MAX_VALUE) : litTime[timer];
    }

    private boolean fuelValid(int timer) {
        return (coalTimer[timer] && litTime[timer] > 0) || isFuelB(items.get(FUEL_SLOTS[timer]));
    }

    private static int coalGrade(ItemStack stack) {
        if (stack.is(ModTags.PURE_COAL)) return 1;
        if (stack.is(Items.COAL)) return 0;
        return -1;
    }

    private boolean canIgnite(int timer, boolean requireCoal) {
        ItemStack fuel = items.get(FUEL_SLOTS[timer]);
        return isFuelB(fuel) && (!requireCoal || coalGrade(fuel) >= 0);
    }

    private boolean bothAvailable() {
        for (int t = 0; t < 2; t++) if (litTime[t] <= 0 && !canIgnite(t, true)) return false;
        return true;
    }

    private int pureCoals() {
        int count = 0;
        for (int t = 0; t < 2; t++) {
            if (litTime[t] <= 0 || timerGrade[t] < 0) return -1;
            count += timerGrade[t];
        }
        return count;
    }

    public boolean isUnlocked() {return fuelValid(0) && fuelValid(1);}

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        boolean changed = false;
        boolean wasLit = litTime[0] > 0 || litTime[1] > 0;
        for (int t = 0; t < 2; t++) if (litTime[t] > 0) litTime[t]--;

        boolean unlocked = isUnlocked();
        List<Op> ops = buildOps(level, unlocked);
        boolean runnable = ops != null && !ops.isEmpty();

        int signature = runnable ? Objects.hash(unlocked, ops.stream().map(o -> Arrays.toString(o.inputSlots()) + ":" + o.recipe().id()).toList()) : 0;
        if (lastSignature != null && lastSignature != signature) cookingProgress = 0;
        lastSignature = signature;

        if (runnable) {
            boolean hasScrap = ops.stream().anyMatch(o -> o.recipe().value() instanceof ScrapSmeltingRecipe);
            boolean needsBoth = hasScrap || ops.stream().anyMatch(Op::alloy);
            cookingTotalTime = batchTime(ops, unlocked);

            if (needsBoth) {
                if (!hasScrap || bothAvailable()) for (int t = 0; t < 2; t++)
                    if (litTime[t] <= 0 && canIgnite(t, hasScrap) && ignite(level, pos, t, ops, true)) changed = true;
            } else if (litTime[0] <= 0 && litTime[1] <= 0) {
                int timer = pickTimer(unlocked);
                if (timer >= 0 && ignite(level, pos, timer, ops, unlocked)) changed = true;
            }

            boolean lit = needsBoth ? litTime[0] > 0 && litTime[1] > 0 : litTime[0] > 0 || litTime[1] > 0;
            boolean active = lit && (!hasScrap || pureCoals() >= 0);

            if (active) {
                cookingProgress++;
                if (cookingProgress >= cookingTotalTime) {
                    if (apply(level, ops, unlocked)) {
                        cookingProgress = 0;
                        changed = true;
                    } else cookingProgress = cookingTotalTime;
                }
            } else if (cookingProgress > 0)
                cookingProgress = Math.clamp(cookingProgress - 2, 0, Math.max(0, cookingTotalTime));
        } else cookingProgress = 0;

        boolean isLit = litTime[0] > 0 || litTime[1] > 0;
        if (wasLit != isLit) {
            changed = true;
            state = state.setValue(AbstractFurnaceBlock.LIT, isLit);
            level.setBlockAndUpdate(pos, state);
        }

        if (changed) setChanged(level, pos, state);
    }

    private @Nullable List<Op> buildOps(ServerLevel level, boolean unlocked) {
        int count = unlocked ? INPUT_SLOTS.length : 1;
        List<Integer> remaining = new ArrayList<>();

        for (int i = 0; i < count; i++)
            if (!items.get(INPUT_SLOTS[i]).isEmpty()) remaining.add(INPUT_SLOTS[i]);

        List<Candidate> candidates = new ArrayList<>();

        if (unlocked && toggleMode != TOGGLE_COOK_ONLY) {
            Candidate alloy;
            while ((alloy = findAlloy(level, remaining)) != null) {
                candidates.add(alloy);
                for (int slot : alloy.slots()) remaining.remove(Integer.valueOf(slot));
            }
        }

        for (int slot : remaining) {
            ItemStack input = items.get(slot);
            if (unlocked && toggleMode == TOGGLE_ALLOY_ONLY && !isPureRaw(input)) continue;
            RecipeHolder<? extends AbstractCookingRecipe> recipe = findRecipe(level, inputIndex(slot), input, unlocked);
            if (recipe == null) continue;
            ItemStack result = recipe.value().assemble(new SingleRecipeInput(input));
            if (result.isEmpty()) continue;
            candidates.add(new Candidate(new int[]{slot}, recipe, result, recipe.value().cookingTime(), false));
        }

        candidates.sort(Comparator.comparingInt(c -> c.slots()[0]));

        ItemStack[] simulated = new ItemStack[count];
        for (int i = 0; i < count; i++) simulated[i] = items.get(OUTPUT_SLOTS[i]).copy();

        List<Op> ops = new ArrayList<>();
        for (Candidate c : candidates) {
            if (c.recipe().value() instanceof ScrapSmeltingRecipe scrap) {
                ItemStack[] alternative = Arrays.stream(simulated).map(ItemStack::copy).toArray(ItemStack[]::new);
                if (allocate(alternative, scrap.pureResultStack()) < 0) return null;
            }
            int outSlot = allocate(simulated, c.result());
            if (outSlot < 0) return null;
            ops.add(new Op(c.slots(), c.recipe(), c.result(), outSlot, c.time(), c.alloy()));
        }
        return ops;
    }

    // 3 casillas > pares por orden de casilla
    private @Nullable Candidate findAlloy(ServerLevel level, List<Integer> remaining) {
        int n = remaining.size();
        if (n >= 3) {
            Candidate all = tryAlloy(level, remaining);
            if (all != null) return all;
        }

        for (int a = 0; a < n; a++)
            for (int b = a + 1; b < n; b++) {
                Candidate pair = tryAlloy(level, List.of(remaining.get(a), remaining.get(b)));
                if (pair != null) return pair;
            }

        return null;
    }

    private @Nullable Candidate tryAlloy(ServerLevel level, List<Integer> slots) {
        List<ItemStack> stacks = slots.stream().map(items::get).toList();
        return ForgeRecipes.findAlloy(level, stacks).map(holder -> new Candidate(slots.stream().mapToInt(Integer::intValue).toArray(), holder, holder.value().assemble(new AlloyInput(stacks)), holder.value().cookingTime(), true)).orElse(null);
    }

    private static int inputIndex(int slot) {
        for (int i = 0; i < INPUT_SLOTS.length; i++) if (INPUT_SLOTS[i] == slot) return i;
        return 0;
    }

    private static boolean isPureRaw(ItemStack stack) {
        return stack.is(ModTags.PURE_RAW_IRON) || stack.is(ModTags.PURE_RAW_COPPER) || stack.is(ModTags.PURE_RAW_GOLD);
    }

    // 0 -> 1; 3 -> 6; 4 -> 7; orElse("El primero que encuentre") <- chiste de programador loco
    private int allocate(ItemStack[] simulated, ItemStack result) {
        int limit = Math.min(getMaxStackSize(), result.getMaxStackSize());
        for (int i = 0; i < simulated.length; i++) {
            ItemStack s = simulated[i];
            if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, result) && s.getCount() + result.getCount() <= limit) {
                s.grow(result.getCount());
                return OUTPUT_SLOTS[i];
            }
        }

        for (int i = 0; i < simulated.length; i++)
            if (simulated[i].isEmpty()) {
                simulated[i] = result.copy();
                return OUTPUT_SLOTS[i];
            }

        return -1;
    }

    private boolean apply(ServerLevel level, List<Op> ops, boolean unlocked) {
        int count = unlocked ? INPUT_SLOTS.length : 1;
        ItemStack[] simulated = new ItemStack[count];
        for (int i = 0; i < count; i++) simulated[i] = items.get(OUTPUT_SLOTS[i]).copy();

        int pureCoals = pureCoals();
        ItemStack[] results = new ItemStack[ops.size()];
        int[] slots = new int[ops.size()];
        for (int k = 0; k < ops.size(); k++) {
            Op op = ops.get(k);
            results[k] = op.recipe().value() instanceof ScrapSmeltingRecipe scrap
                    ? scrap.roll(level.getRandom(), pureCoals)
                    : op.result();
            slots[k] = allocate(simulated, results[k]);
            if (slots[k] < 0) return false;
        }

        for (int k = 0; k < ops.size(); k++) {
            Op op = ops.get(k);
            ItemStack out = items.get(slots[k]);
            if (out.isEmpty()) items.set(slots[k], results[k].copy());
            else out.grow(results[k].getCount());
            for (int slot : op.inputSlots()) items.get(slot).shrink(1);
            addRecipeUsed(slots[k], op.recipe());
        }
        return true;
    }

    private @Nullable RecipeHolder<? extends AbstractCookingRecipe> findRecipe(ServerLevel level, int index, ItemStack input, boolean unlocked) {
        if (unlocked != cacheUnlocked) {
            Arrays.fill(cachedRecipes, null);
            cacheUnlocked = unlocked;
        }
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        RecipeHolder<? extends AbstractCookingRecipe> cached = cachedRecipes[index];
        if (cached != null && cached.value().matches(recipeInput, level)) return cached;
        cachedRecipes[index] = ForgeRecipes.find(level, recipeInput, unlocked).orElse(null);
        return cachedRecipes[index];
    }

    // Bloqueada: receta con la velocidad del combustible.
    // Desbloqueada: Si hay aleación, manda la aleación más lenta. Si no hay aleación,
    // la fundición más lenta entre la velocidad por entradas.
    private int batchTime(List<Op> ops, boolean unlocked) {
        if (!unlocked) {
            int time = ops.getFirst().time();
            return speedMultiplier > 0.0F ? (int) Math.ceil(time / speedMultiplier) : time;
        }

        int alloyTime = 0;
        int slowest = 0;
        for (Op op : ops) {
            if (op.alloy()) alloyTime = Math.max(alloyTime, op.time());
            slowest = Math.max(slowest, op.time());
        }

        if (alloyTime > 0) return alloyTime;
        return (int) Math.ceil(slowest / individualSpeed(ops.size()));
    }

    private static float individualSpeed(int count) {
        return count <= 1 ? 2.0F : count == 2 ? 1.5F : 1.0F;
    }

    // Bloqueada: primero la casilla 1, luego la 5.
    // Desbloqueada: la opuesta a la última usada, solo con carbón para la 5 (combustible secundario).
    // Con escombros en el lote solo valen carbón normal o puro.
    private int pickTimer(boolean unlocked) {
        if (!unlocked) {
            for (int t = 0; t < 2; t++) {
                ItemStack fuel = items.get(FUEL_SLOTS[t]);
                if (isFuelA(fuel)) return t;
            }
            return -1;
        }
        int preferred = 1 - lastUsedTimer;
        if (canIgnite(preferred, false)) return preferred;
        if (canIgnite(lastUsedTimer, false)) return lastUsedTimer;
        return -1;
    }

    private boolean ignite(ServerLevel level, BlockPos pos, int timer, List<Op> ops, boolean unlocked) {
        int slot = FUEL_SLOTS[timer];
        ItemStack fuel = items.get(slot);
        LootContext context = fastCookingContext(level, fuel);
        int burnTime = ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
        if (burnTime <= 0) return false;
        float speed = ResolvableFloat.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::speedMultiplier, context, 1.0F);

        float ratio = cookingTotalTime > 0 ? (float) cookingProgress / cookingTotalTime : 0.0F;
        litTime[timer] = burnTime;
        litTotal[timer] = burnTime;
        coalTimer[timer] = isFuelB(fuel);
        timerGrade[timer] = coalGrade(fuel);
        speedMultiplier = speed;
        lastUsedTimer = timer;
        cookingTotalTime = batchTime(ops, unlocked);
        cookingProgress = (int) Math.ceil(ratio * cookingTotalTime);

        consumeFuel(level, pos, slot);
        return true;
    }

    // La Fragua siempre se resuelve como horno rápido. El contexto simula un Alto Horno.
    private LootContext fastCookingContext(ServerLevel level, ItemStack fuel) {
        return new LootContext.Builder(
                new LootParams.Builder(level)
                        .withParameter(LootContextParams.BLOCK_STATE, Blocks.BLAST_FURNACE.defaultBlockState())
                        .withParameter(LootContextParams.BLOCK_ENTITY, this)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()))
                        .withParameter(LootContextParams.CONTAINER, this)
                        .withOptionalParameter(NeoForgeLootContextParams.QUERIED_STACK,
                                fuel.isEmpty() ? null : fuel)
                        .create(LootContextParamSets.CONTAINER_PROCESS)
        ).create(Optional.empty());
    }

    private void consumeFuel(ServerLevel level, BlockPos pos, int fuelSlot) {
        ItemStack fuel = items.get(fuelSlot);
        ItemStackTemplate remainder = fuel.getCraftingRemainder();
        ItemStack newFuel = fuel;
        fuel.shrink(1);
        if (remainder != null) {
            if (fuel.isEmpty()) newFuel = remainder.create();
            else Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), remainder.create());
        }
        items.set(fuelSlot, newFuel);
    }

    private static int outputIndex(int slot) {
        for (int i = 0; i < OUTPUT_SLOTS.length; i++) if (OUTPUT_SLOTS[i] == slot) return i;
        return -1;
    }

    private void addRecipeUsed(int outputSlot, RecipeHolder<?> recipe) {
        int i = outputIndex(outputSlot);
        if (i >= 0) recipesUsed[i].addTo(recipe.id(), 1);
    }

    @Override
    public void setRecipeUsed(@Nullable RecipeHolder<?> recipeUsed) {
        if (recipeUsed != null) addRecipeUsed(OUTPUT_SLOTS[0], recipeUsed);
    }

    @Override
    public @Nullable RecipeHolder<?> getRecipeUsed() { return null; }

    public void awardUsedRecipesAndPopExperience(ServerPlayer player, int outputSlot) {
        int i = outputIndex(outputSlot);
        if (i < 0) return;
        List<RecipeHolder<?>> recipes = getRecipesToAwardAndPopExperience(player.level(), player.position(), i);
        player.awardRecipes(recipes);
        for (RecipeHolder<?> recipe : recipes) player.triggerRecipeCrafted(recipe, items);
        recipesUsed[i].clear();
    }

    private List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(ServerLevel level, Vec3 position, int index) {
        List<RecipeHolder<?>> toAward = new ArrayList<>();
        for (Entry<ResourceKey<Recipe<?>>> entry : recipesUsed[index].reference2IntEntrySet()) {
            level.recipeAccess().byKey(entry.getKey()).ifPresent(recipe -> {
                if (!recipe.value().isSpecial()) toAward.add(recipe);

                if (recipe.value() instanceof AbstractCookingRecipe cooking)
                    createExperience(level, position, entry.getIntValue(), cooking.experience());
                else if (recipe.value() instanceof AlloyingRecipe alloying)
                    createExperience(level, position, entry.getIntValue(), alloying.experience());
            });
        }
        return toAward;
    }

    private static void createExperience(ServerLevel level, Vec3 position, int amount, float value) {
        int reward = Mth.floor(amount * value);
        float fraction = Mth.frac(amount * value);
        if (fraction != 0.0F && level.getRandom().nextFloat() < fraction) reward++;
        ExperienceOrb.award(level, position, reward);
    }

    @Override
    public void preRemoveSideEffects(@NotNull BlockPos pos, @NotNull BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level instanceof ServerLevel serverLevel)
            for (int i = 0; i < OUTPUT_SLOTS.length; i++)
                getRecipesToAwardAndPopExperience(serverLevel, Vec3.atCenterOf(pos), i);
    }

    @Override
    protected @NotNull Component getDefaultName() { return DEFAULT_NAME; }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory) {
        return new ForgeMenu(containerId, inventory, this, dataAccess);
    }

    @Override
    protected @NotNull NonNullList<ItemStack> getItems() { return items; }

    @Override
    protected void setItems(@NotNull NonNullList<ItemStack> items) { this.items = items; }

    @Override
    public int getContainerSize() { return SLOT_COUNT; }

    @Override
    public void setItem(int slot, ItemStack stack, boolean insideTransaction) {
        ItemStack old = items.get(slot);
        boolean same = !stack.isEmpty() && ItemStack.isSameItemSameComponents(old, stack);
        super.setItem(slot, stack, insideTransaction);
        if (slot == INPUT_SLOTS[0] && !same && !insideTransaction) cookingProgress = 0;
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.toggleMode = Math.clamp(input.getIntOr("toggle_mode", 0), 0, 2);
        this.cookingProgress = input.getIntOr("cooking_time_spent", 0);
        this.cookingTotalTime = input.getIntOr("cooking_total_time", 0);
        this.litTime[0] = input.getIntOr("lit_time_a", 0);
        this.litTime[1] = input.getIntOr("lit_time_b", 0);
        this.litTotal[0] = input.getIntOr("lit_total_a", 0);
        this.litTotal[1] = input.getIntOr("lit_total_b", 0);
        this.coalTimer[0] = input.getBooleanOr("coal_timer_a", false);
        this.coalTimer[1] = input.getBooleanOr("coal_timer_b", false);
        this.timerGrade[0] = input.getIntOr("coal_grade_a", -1);
        this.timerGrade[1] = input.getIntOr("coal_grade_b", -1);
        this.lastUsedTimer = Math.clamp(input.getIntOr("last_used_timer", 1), 0, 1);
        this.speedMultiplier = input.getFloatOr("speed_multiplier", 1.0F);
        this.lastSignature = null;
        for (int i = 0; i < recipesUsed.length; i++) {
            recipesUsed[i].clear();
            recipesUsed[i].putAll(input.read("recipes_used_" + i, RECIPES_USED_CODEC).orElse(Map.of()));
        }
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("toggle_mode", this.toggleMode);
        output.putInt("cooking_time_spent", this.cookingProgress);
        output.putInt("cooking_total_time", this.cookingTotalTime);
        output.putInt("lit_time_a", this.litTime[0]);
        output.putInt("lit_time_b", this.litTime[1]);
        output.putInt("lit_total_a", this.litTotal[0]);
        output.putInt("lit_total_b", this.litTotal[1]);
        output.putBoolean("coal_timer_a", this.coalTimer[0]);
        output.putBoolean("coal_timer_b", this.coalTimer[1]);
        output.putInt("coal_grade_a", this.timerGrade[0]);
        output.putInt("coal_grade_b", this.timerGrade[1]);
        output.putInt("last_used_timer", this.lastUsedTimer);
        output.putFloat("speed_multiplier", this.speedMultiplier);
        for (int i = 0; i < recipesUsed.length; i++)
            output.store("recipes_used_" + i, RECIPES_USED_CODEC, recipesUsed[i]);
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return switch (slot) {
            case 0 -> inputOk(stack, isUnlocked());
            case 1 -> isFuelA(stack);
            case 3, 4 -> isUnlocked() && inputOk(stack, true);
            case 5 -> isFuelB(stack);
            default -> false;
        };
    }

    private boolean inputOk(ItemStack stack, boolean unlocked) {
        if (unlocked && toggleMode == TOGGLE_ALLOY_ONLY) return stack.is(ModTags.FORGE_ALLOY_INPUTS);
        return !(level instanceof ServerLevel serverLevel)
                || ForgeRecipes.find(serverLevel, new SingleRecipeInput(stack), unlocked).isPresent();
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction direction) {
        return switch (direction) {
            case UP -> isUnlocked() ? inputsByCount() : SLOTS_UP_LOCKED;
            case DOWN -> SLOTS_DOWN;
            default -> SLOTS_SIDES;
        };
    }

    private int[] inputsByCount() {
        return Arrays.stream(INPUT_SLOTS).boxed()
                .sorted(Comparator.comparingInt(slot -> items.get(slot).getCount()))
                .mapToInt(Integer::intValue)
                .toArray();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NotNull ItemStack stack, @Nullable Direction direction) {
        return direction != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NotNull ItemStack stack, @NotNull Direction direction) {
        if (direction != Direction.DOWN) return false;
        return switch (slot) {
            case 2, 6, 7 -> true;
            case 1 -> stack.is(ItemTags.FURNACE_FUEL_BOTTOM_TAKEABLE);
            default -> false;
        };
    }
}