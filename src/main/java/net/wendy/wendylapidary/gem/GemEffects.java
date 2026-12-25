package net.wendy.wendylapidary.gem;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.wendy.wendylapidary.WendyLapidaryMod;
import net.wendy.wendylapidary.item.GemItem;
import net.wendy.wendylapidary.registry.ModAttachments;
import net.wendy.wendylapidary.registry.ModAttributes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GemEffects {
    private GemEffects() {}

    private static final ResourceLocation LIGHT_ID =
            ResourceLocation.fromNamespaceAndPath(WendyLapidaryMod.MODID, "gem_light");

    public record Totals(Map<ResourceLocation, Double> stats, int light) {
        public double get(ResourceLocation id) {
            return stats.getOrDefault(id, 0.0);
        }
    }

    public static Totals compute(Iterable<ItemStack> gems) {
        Map<ResourceLocation, Double> stats = new LinkedHashMap<>();
        int light = 0;
        for (ItemStack stack : gems) {
            if (!(stack.getItem() instanceof GemItem item)) continue;
            GemData data = GemItem.getData(stack);
            light += GemBalance.powerRank(item.getSize(), data.rarity(), data.level());
            for (StatEntry entry : data.stats()) {
                double value = entry.valueAt(data.level());
                if (value != 0.0) stats.merge(entry.statId(), value, Double::sum);
            }
        }
        List<ResourceLocation> keys = new ArrayList<>(stats.keySet());
        for (ResourceLocation statId : keys) {
            double raw = stats.getOrDefault(statId, 0.0);
            GemStatDef def = GemStatCatalog.get(statId);
            double rounded = def != null ? def.roundValue(raw) : raw;
            if (rounded == 0.0) {
                stats.remove(statId);
            } else {
                stats.put(statId, rounded);
            }
        }
        return new Totals(stats, light);
    }

    public static void refresh(ServerPlayer player) {
        GemLoadout loadout = player.getData(ModAttachments.GEM_LOADOUT);
        Totals totals = compute(loadout.stacks());
        for (Map.Entry<ResourceLocation, GemStatDef> e : GemStatCatalog.all().entrySet()) {
            GemStatDef def = e.getValue();
            Holder<Attribute> attr = def.attribute();
            if (attr != null) {
                apply(player, attr, e.getKey(), totals.get(e.getKey()), def.operation());
            }
        }
        apply(player, ModAttributes.LIGHT, LIGHT_ID, totals.light(),
                AttributeModifier.Operation.ADD_VALUE);
    }

    private static void apply(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation id,
                              double value, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        if (value != 0.0) {
            instance.addTransientModifier(new AttributeModifier(id, value, operation));
        }
    }
}