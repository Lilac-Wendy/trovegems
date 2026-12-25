package net.wendy.wendylapidary.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.wendy.wendylapidary.gem.GemBalance;
import net.wendy.wendylapidary.gem.GemData;
import net.wendy.wendylapidary.gem.GemEffects;
import net.wendy.wendylapidary.gem.GemElement;
import net.wendy.wendylapidary.gem.GemLoadout;
import net.wendy.wendylapidary.gem.GemRarity;
import net.wendy.wendylapidary.gem.GemSize;
import net.wendy.wendylapidary.gem.GemStatCatalog;
import net.wendy.wendylapidary.gem.GemStatRules;
import net.wendy.wendylapidary.item.GemItem;
import net.wendy.wendylapidary.registry.ModAttachments;

import java.util.List;

public final class ModCommands {
    private ModCommands() {}

    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("wendylapidary")
                .requires(source -> source.hasPermission(2));

        root.then(Commands.literal("reload").executes(ModCommands::reload));

        root.then(Commands.literal("reroll")
                .executes(ModCommands::rerollHand)
                .then(Commands.literal("equipped").executes(ModCommands::rerollEquipped))
                .then(Commands.literal("slot")
                        .then(Commands.argument("index", IntegerArgumentType.integer(0, GemLoadout.SIZE - 1))
                                .executes(ModCommands::rerollSlot))));

        LiteralArgumentBuilder<CommandSourceStack> rarity = Commands.literal("rarity");
        for (GemRarity r : GemRarity.values()) {
            rarity.then(Commands.literal(r.getSerializedName()).executes(ctx -> setRarity(ctx, r)));
        }
        root.then(rarity);

        root.then(Commands.literal("setlevel")
                .then(Commands.argument("level", IntegerArgumentType.integer(1, GemBalance.ABSOLUTE_MAX_LEVEL))
                        .executes(ModCommands::setLevel)));

        LiteralArgumentBuilder<CommandSourceStack> give = Commands.literal("give");
        for (GemElement element : GemElement.values()) {
            LiteralArgumentBuilder<CommandSourceStack> elementNode = Commands.literal(element.getSerializedName());
            for (GemSize size : GemSize.values()) {
                LiteralArgumentBuilder<CommandSourceStack> sizeNode = Commands.literal(size.getSerializedName());
                for (GemRarity r : GemRarity.values()) {
                    sizeNode.then(Commands.literal(r.getSerializedName())
                            .executes(ctx -> give(ctx, element, size, r, 1))
                            .then(Commands.argument("level",
                                            IntegerArgumentType.integer(1, GemBalance.ABSOLUTE_MAX_LEVEL))
                                    .executes(ctx -> give(ctx, element, size, r,
                                            IntegerArgumentType.getInteger(ctx, "level")))));
                }
                elementNode.then(sizeNode);
            }
            give.then(elementNode);
        }
        root.then(give);

        event.getDispatcher().register(root);
    }

    private static ItemStack heldGem(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof GemItem) return stack;
        ctx.getSource().sendFailure(Component.translatable("command.wendylapidary.no_gem_in_hand"));
        return null;
    }

    private static void rerollStack(ItemStack stack, ServerPlayer player) {
        GemItem item = (GemItem) stack.getItem();
        GemData data = GemItem.getData(stack);
        GemItem.applyData(stack, data.reroll(item.getElement(), item.getSize(), player.getRandom()));
    }

    private static int rerollHand(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ItemStack stack = heldGem(ctx, player);
        if (stack == null) return 0;
        rerollStack(stack, player);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.wendylapidary.reroll_done", 1), true);
        return 1;
    }

    private static int rerollEquipped(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        List<ItemStack> equipped = player.getData(ModAttachments.GEM_LOADOUT).stacks();
        int count = 0;
        for (ItemStack stack : equipped) {
            if (stack.getItem() instanceof GemItem) {
                rerollStack(stack, player);
                count++;
            }
        }
        GemEffects.refresh(player);
        int total = count;
        ctx.getSource().sendSuccess(() -> Component.translatable("command.wendylapidary.reroll_done", total), true);
        return count;
    }

    private static int rerollSlot(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int index = IntegerArgumentType.getInteger(ctx, "index");
        ItemStack stack = player.getData(ModAttachments.GEM_LOADOUT).stacks().get(index);
        if (!(stack.getItem() instanceof GemItem)) {
            ctx.getSource().sendFailure(Component.translatable("command.wendylapidary.empty_slot", index));
            return 0;
        }
        rerollStack(stack, player);
        GemEffects.refresh(player);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.wendylapidary.reroll_done", 1), true);
        return 1;
    }

    private static int setRarity(CommandContext<CommandSourceStack> ctx, GemRarity rarity)
            throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ItemStack stack = heldGem(ctx, player);
        if (stack == null) return 0;

        GemItem item = (GemItem) stack.getItem();
        GemData before = GemItem.getData(stack);
        GemData after = before.withRarity(rarity, item.getSize());
        GemItem.applyData(stack, after);

        boolean clamped = after.level() < before.level();
        ctx.getSource().sendSuccess(() -> Component.translatable(
                clamped ? "command.wendylapidary.rarity_set_clamped" : "command.wendylapidary.rarity_set",
                rarity.displayName(), after.level()), true);
        return 1;
    }

    private static int setLevel(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ItemStack stack = heldGem(ctx, player);
        if (stack == null) return 0;

        int requested = IntegerArgumentType.getInteger(ctx, "level");
        GemItem item = (GemItem) stack.getItem();
        GemData after = GemItem.getData(stack).withLevel(item.getElement(), item.getSize(), requested,
                player.getRandom());
        GemItem.applyData(stack, after);

        ctx.getSource().sendSuccess(() -> Component.translatable(
                after.level() != requested ? "command.wendylapidary.level_set_clamped" : "command.wendylapidary.level_set",
                after.level(), after.maxLevel()), true);
        return 1;
    }

    private static int give(CommandContext<CommandSourceStack> ctx, GemElement element, GemSize size,
                            GemRarity rarity, int level) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ItemStack gem = GemItem.createAtLevel(element, size, rarity, level, player.getRandom());
        int finalLevel = GemItem.getData(gem).level();
        player.getInventory().placeItemBackInInventory(gem);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.wendylapidary.given",
                gem.getHoverName(), finalLevel), true);
        return 1;
    }

    private static int reload(CommandContext<CommandSourceStack> ctx) {
        MinecraftServer server = ctx.getSource().getServer();
        try {
            GemStatCatalog.reload(server.getResourceManager());
            GemStatRules.reload(server.getResourceManager());
        } catch (Exception e) {
            ctx.getSource().sendFailure(Component.translatable("command.wendylapidary.reload_failed", String.valueOf(e.getMessage())));
            return 0;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            GemEffects.refresh(player);
        }
        int count = GemStatCatalog.all().size();
        ctx.getSource().sendSuccess(() -> Component.translatable("command.wendylapidary.reload_done", count), true);
        return 1;
    }
}
