package net.wendy.trovegems.gem;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

public enum GemElement implements StringRepresentable {
    FIRE("fire", 0xFF6A2C, "physical_damage"),
    WATER("water", 0x3FA9F5, "max_health"),
    AIR("air", 0x8FE8C8, "move_speed"),
    
    END("end", 0xB26BE8, "critical_hit");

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
        return ResourceLocation.fromNamespaceAndPath("trovegems", primaryStatName);
    }

    public Component displayName() {
        return Component.translatable("element.trovegems." + name).withStyle(style -> style.withColor(color));
    }

    
    public static GemElement find(String name) {
        for (GemElement e : values()) {
            if (e.name.equals(name)) return e;
        }
        return null;
    }
}
