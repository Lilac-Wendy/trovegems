package net.wendy.trovegems.registry;

import net.wendy.trovegems.TroveGemsMod;
import net.wendy.trovegems.gem.GemDataFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModLootFunctions {
    private ModLootFunctions() {}

    public static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, TroveGemsMod.MODID);

    public static final Supplier<LootItemFunctionType<GemDataFunction>> GEM_DATA =
            LOOT_FUNCTIONS.register("gem_data",
                    () -> new LootItemFunctionType<>(GemDataFunction.CODEC));
}