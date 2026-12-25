package net.wendy.wendylapidary.registry;

import net.wendy.wendylapidary.WendyLapidaryMod;
import net.wendy.wendylapidary.menu.GemForgeMenu;
import net.wendy.wendylapidary.menu.GemLoadoutMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModMenus {
    private ModMenus() {}

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, WendyLapidaryMod.MODID);

    public static final Supplier<MenuType<GemLoadoutMenu>> GEM_LOADOUT = MENUS.register("gem_loadout",
            () -> IMenuTypeExtension.<GemLoadoutMenu>create((id, inv, buf) -> new GemLoadoutMenu(id, inv)));

    public static final Supplier<MenuType<GemForgeMenu>> GEM_FORGE = MENUS.register("gem_forge",
            () -> IMenuTypeExtension.<GemForgeMenu>create((id, inv, buf) -> new GemForgeMenu(id, inv)));
}
