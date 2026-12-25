package net.wendy.wendylapidary.gem;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.wendy.wendylapidary.gem.GemData;
import net.wendy.wendylapidary.gem.GemRarity;
import net.wendy.wendylapidary.gem.GemSources;
import net.wendy.wendylapidary.item.GemItem;
import net.wendy.wendylapidary.registry.ModComponents;
import net.wendy.wendylapidary.registry.ModLootFunctions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Optional;

public class GemDataFunction extends LootItemConditionalFunction {

    public static final MapCodec<GemDataFunction> CODEC =
            RecordCodecBuilder.mapCodec(inst -> commonFields(inst)
                    .and(GemRarity.CODEC.optionalFieldOf("rarity").forGetter(f -> f.rarity))
                    .apply(inst, GemDataFunction::new));

    private final Optional<GemRarity> rarity;

    protected GemDataFunction(List<LootItemCondition> conditions, Optional<GemRarity> rarity) {
        super(conditions);
        this.rarity = rarity;
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        if (stack.getItem() instanceof GemItem gem && !stack.has(ModComponents.GEM_DATA.get())) {
            Entity source = context.getParamOrNull(LootContextParams.THIS_ENTITY);
            GemRarity resolved = GemSources.resolveRarity(gem, rarity.orElse(null), source);
            GemItem.applyData(stack, GemData.roll(gem.getElement(), gem.getSize(), resolved, context.getRandom()));
        }
        return stack;
    }

    @Override
    public LootItemFunctionType<? extends LootItemConditionalFunction> getType() {
        return ModLootFunctions.GEM_DATA.get();
    }
}