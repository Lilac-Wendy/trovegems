package net.wendy.wendylapidary.registry;

import net.wendy.wendylapidary.WendyLapidaryMod;
import net.wendy.wendylapidary.gem.GemDataFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModLootFunctions {
    private ModLootFunctions() {}

    public static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, WendyLapidaryMod.MODID);

    public static final Supplier<LootItemFunctionType<GemDataFunction>> GEM_DATA =
            LOOT_FUNCTIONS.register("gem_data",
                    () -> new LootItemFunctionType<>(GemDataFunction.CODEC));
}