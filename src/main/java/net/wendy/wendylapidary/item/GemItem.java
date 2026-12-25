package net.wendy.wendylapidary.item;

import net.wendy.wendylapidary.compat.RarityCoreCompat;
import net.wendy.wendylapidary.gem.*;
import net.wendy.wendylapidary.registry.ModComponents;
import net.wendy.wendylapidary.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class GemItem extends Item {
    private final GemElement element;
    private final GemSize size;

    public GemItem(Properties properties, GemElement element, GemSize size) {
        super(properties);
        this.element = element;
        this.size = size;
    }

    public GemElement getElement() { return element; }
    public GemSize getSize() { return size; }

    public static GemData getData(ItemStack stack) {
        return stack.getOrDefault(ModComponents.GEM_DATA.get(), GemData.DEFAULT);
    }

    
    public static void applyData(ItemStack stack, GemData data) {
        stack.set(ModComponents.GEM_DATA.get(), data);
        RarityCoreCompat.sync(stack, data.rarity());
    }

    
    public static ItemStack create(GemElement element, GemSize size, RandomSource random) {
        return create(element, size, null, null, random);
    }

    
    public static ItemStack create(GemElement element, GemSize size, GemRarity rarity, RandomSource random) {
        return create(element, size, rarity, null, random);
    }

    
    public static ItemStack create(GemElement element, GemSize size, GemRarity rarity, Entity source,
                                   RandomSource random) {
        Item item = ModItems.gem(element, size).get();
        GemRarity resolved = GemSources.resolveRarity(item, rarity, source);
        ItemStack stack = new ItemStack(item);
        applyData(stack, GemData.roll(element, size, resolved, random));
        return stack;
    }

    
    public static ItemStack createAtLevel(GemElement element, GemSize size, GemRarity rarity, int level,
                                          RandomSource random) {
        ItemStack stack = new ItemStack(ModItems.gem(element, size).get());
        applyData(stack, GemData.atLevel(element, size, rarity, level, random));
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide) {
            if (!stack.has(ModComponents.GEM_DATA.get())) {
                                GemRarity rarity = GemSources.resolveRarity(this, null, null);
                applyData(stack, GemData.roll(element, size, rarity, level.getRandom()));
            } else if (RarityCoreCompat.isLoaded() && (entity.tickCount + slotId) % 40 == 0) {
                                RarityCoreCompat.sync(stack, getData(stack).rarity());
            }
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getData(stack).isMaxLevel();
    }

    
    @Override
    public Component getName(ItemStack stack) {
        int color = getData(stack).rarity().color();
        return super.getName(stack).copy().withStyle(style -> style.withColor(color));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GemData data = getData(stack);
        int level = data.level();

        tooltip.add(Component.translatable("tooltip.wendylapidary.type", element.displayName(), size.displayName())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.wendylapidary.rarity", data.rarity().displayName())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.wendylapidary.level", level, data.maxLevel())
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.wendylapidary.power_rank",
                        GemBalance.powerRank(size, data.rarity(), level))
                .withStyle(ChatFormatting.GOLD));

        for (StatEntry entry : data.stats()) {
            GemStatDef def = GemStatCatalog.get(entry.statId());
            if (def == null) {
                tooltip.add(Component.literal("[?] " + entry.statId()).withStyle(ChatFormatting.DARK_RED));
                continue;
            }
            double value = entry.valueAt(level);
            Component line = Component.literal(def.format(value) + " ")
                    .append(def.displayName())
                    .withStyle(ChatFormatting.GREEN);

            if (entry.pearls() > 0) {
                line = line.copy().append(Component.literal(" (")
                        .append(Component.translatable("tooltip.wendylapidary.pearls", entry.pearls()))
                        .append(Component.literal(")"))
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            tooltip.add(line);
        }

                int projectedStats = data.stats().size();
        for (int unlock : GemBalance.UNLOCK_LEVELS) {
            if (unlock <= level || unlock > data.maxLevel()) continue;
            if (projectedStats < GemBalance.MAX_STATS) {
                tooltip.add(Component.translatable("tooltip.wendylapidary.locked_stat", unlock)
                        .withStyle(ChatFormatting.DARK_GRAY));
                projectedStats++;
            } else {
                tooltip.add(Component.translatable("tooltip.wendylapidary.locked_pearl", unlock)
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        tooltip.add(Component.translatable("tooltip.wendylapidary.equip_hint").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
