package net.wendy.wendylapidary.compat;

import com.mojang.logging.LogUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.ModList;
import net.wendy.wendylapidary.GemConfig;
import net.wendy.wendylapidary.gem.GemRarity;
import org.slf4j.Logger;

import java.lang.reflect.Method;


public final class RarityCoreCompat {
    private RarityCoreCompat() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MOD_ID = "raritycore";
    private static final String API_CLASS = "org.yanbwe.raritycore.api.RarityCoreAPI";

    private static Boolean loaded;
    private static Method invalidateMethod;
    private static boolean invalidateUnavailable;

    public static boolean isLoaded() {
        if (loaded == null) {
            ModList list = ModList.get();
            if (list == null) return false;             loaded = list.isLoaded(MOD_ID);
        }
        return loaded;
    }

    
    public static int levelFor(GemRarity rarity) {
        return GemConfig.rarityCoreLevel(rarity);
    }

    
    public static void sync(ItemStack stack, GemRarity rarity) {
        if (!isLoaded() || !GemConfig.RARITYCORE_SYNC.get()) return;

        int level = levelFor(rarity);
        CompoundTag current = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (current.getCompound("raritycore").getInt("Level") == level && current.contains("raritycore")) {
            return;
        }

        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            CompoundTag rc = tag.getCompound("raritycore");
            rc.putInt("Level", level);
            tag.put("raritycore", rc);
        });
        invalidate(stack);
    }

    
    private static void invalidate(ItemStack stack) {
        if (invalidateUnavailable) return;
        try {
            if (invalidateMethod == null) {
                invalidateMethod = Class.forName(API_CLASS).getMethod("invalidateItem", ItemStack.class);
            }
            invalidateMethod.invoke(null, stack);
        } catch (Throwable t) {
            invalidateUnavailable = true;
            LOGGER.warn("[wendylapidary] RarityCoreAPI.invalidateItem indisponivel ({}); "
                    + "se a borda de raridade ficar desatualizada, use /raritycore reload.", t.toString());
        }
    }
}
