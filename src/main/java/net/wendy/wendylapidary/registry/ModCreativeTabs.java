package net.wendy.wendylapidary.registry;

import net.wendy.wendylapidary.WendyLapidaryMod;
import net.wendy.wendylapidary.gem.GemData;
import net.wendy.wendylapidary.gem.GemElement;
import net.wendy.wendylapidary.gem.GemRarity;
import net.wendy.wendylapidary.gem.GemSize;
import net.wendy.wendylapidary.item.GemItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WendyLapidaryMod.MODID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.wendylapidary"))
                    .icon(() -> new ItemStack(ModItems.gem(GemElement.END, GemSize.EMPOWERED).get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.GEM_FORGE.get());
                        for (GemElement element : GemElement.values()) {
                            output.accept(ModItems.dust(element).get());
                        }
                        output.accept(ModItems.GEM_BOOSTER.get());

                        RandomSource random = RandomSource.create();

                        for (GemElement element : GemElement.values()) {
                            for (GemSize size : GemSize.values()) {
                                output.accept(GemItem.create(element, size, random));
                            }
                        }

                        for (GemRarity rarity : GemRarity.values()) {
                            for (GemElement element : GemElement.values()) {
                                for (GemSize size : GemSize.values()) {
                                    ItemStack stack = new ItemStack(ModItems.gem(element, size).get());
                                    GemItem.applyData(stack, GemData.maxed(element, size, rarity, random));
                                    output.accept(stack);
                                }
                            }
                        }
                    })
                    .build());
}