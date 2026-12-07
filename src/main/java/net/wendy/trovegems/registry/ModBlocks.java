package net.wendy.trovegems.registry;

import net.wendy.trovegems.TroveGemsMod;
import net.wendy.trovegems.block.GemForgeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TroveGemsMod.MODID);

    public static final DeferredBlock<GemForgeBlock> GEM_FORGE = BLOCKS.register("gem_forge",
            () -> new GemForgeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.METAL)));
}
