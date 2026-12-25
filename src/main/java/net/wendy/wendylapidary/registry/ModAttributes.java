package net.wendy.wendylapidary.registry;

import net.wendy.wendylapidary.WendyLapidaryMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModAttributes {
    private ModAttributes() {}

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, WendyLapidaryMod.MODID);

    public static final Holder<Attribute> CRITICAL_HIT = ATTRIBUTES.register("critical_hit",
            () -> new RangedAttribute("attribute.name.wendylapidary.critical_hit", 0.0, 0.0, 1.0)
                    .setSyncable(true));

    public static final Holder<Attribute> CRITICAL_DAMAGE = ATTRIBUTES.register("critical_damage",
            () -> new RangedAttribute("attribute.name.wendylapidary.critical_damage", 0.0, 0.0, 10.0)
                    .setSyncable(true));

    public static final Holder<Attribute> LIGHT = ATTRIBUTES.register("light",
            () -> new RangedAttribute("attribute.name.wendylapidary.light", 0.0, 0.0, 1000000.0)
                    .setSyncable(true));

    public static final Holder<Attribute> HEALTH_REGENERATION = ATTRIBUTES.register("health_regeneration",
            () -> new RangedAttribute("attribute.name.wendylapidary.health_regeneration", 0.0, 0.0, 20.0)
                    .setSyncable(true));

    public static void onAttributeModification(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, CRITICAL_HIT);
        event.add(EntityType.PLAYER, CRITICAL_DAMAGE);
        event.add(EntityType.PLAYER, LIGHT);
        event.add(EntityType.PLAYER, HEALTH_REGENERATION);
    }
}