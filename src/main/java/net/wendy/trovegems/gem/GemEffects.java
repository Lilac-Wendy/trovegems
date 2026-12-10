package net.wendy.trovegems.gem;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.wendy.trovegems.TroveGemsMod;
import net.wendy.trovegems.item.GemItem;
import net.wendy.trovegems.registry.ModAttachments;
import net.wendy.trovegems.registry.ModAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

public final class GemEffects {
    private GemEffects() {}

    private static final ResourceLocation LIGHT_ID =
            ResourceLocation.fromNamespaceAndPath(TroveGemsMod.MODID, "gem_light");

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