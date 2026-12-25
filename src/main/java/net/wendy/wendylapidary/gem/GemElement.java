package net.wendy.wendylapidary.gem;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

public enum GemElement implements StringRepresentable {
    FIRE("fire", 0xFF6A2C, "physical_damage"),
    WATER("water", 0x2B62D1, "max_health"),
    AIR("air", 0x0CD7D8, "move_speed"),
    
    END("end", 0xA42DD7, "critical_hit");

    private final String name;
    private final int color;
    private final String primaryStatName;

    GemElement(String name, int color, String primaryStatName) {
        this.name = name;
        this.color = color;
        this.primaryStatName = primaryStatName;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int color() {
        return color;
    }

    public ResourceLocation primaryStatId() {
        return ResourceLocation.fromNamespaceAndPath("wendylapidary", primaryStatName);
    }

    public Component displayName() {
        return Component.translatable("element.wendylapidary." + name).withStyle(style -> style.withColor(color));
    }

    
    public static GemElement find(String name) {
        for (GemElement e : values()) {
            if (e.name.equals(name)) return e;
        }
        return null;
    }
}
