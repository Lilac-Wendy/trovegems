package net.wendy.wendylapidary.block;

import net.wendy.wendylapidary.menu.GemForgeMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;


public class GemForgeBlock extends Block {

    public GemForgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new GemForgeMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                    Component.translatable("block.wendylapidary.gem_forge")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
