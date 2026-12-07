package net.wendy.trovegems.registry;

import net.wendy.trovegems.TroveGemsMod;
import net.wendy.trovegems.gem.GemData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModComponents {
    private ModComponents() {}

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, TroveGemsMod.MODID);

    public static final Supplier<DataComponentType<GemData>> GEM_DATA = COMPONENTS.register("gem_data",
            () -> DataComponentType.<GemData>builder()
                    .persistent(GemData.CODEC)
                    .networkSynchronized(GemData.STREAM_CODEC)
                    .build());
}
