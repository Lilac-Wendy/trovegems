package net.wendy.wendylapidary.event;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.wendy.wendylapidary.GemConfig;
import net.wendy.wendylapidary.command.ModCommands;
import net.wendy.wendylapidary.gem.*;
import net.wendy.wendylapidary.item.GemItem;
import net.wendy.wendylapidary.registry.ModAttributes;
import net.wendy.wendylapidary.registry.ModItems;

public final class GemEvents {
    private GemEvents() {}

    private static final double BASE_CRIT_MULTIPLIER = 1.5;
    private static final int REGEN_INTERVAL_TICKS = 20;

    public static void init() {
        NeoForge.EVENT_BUS.addListener(GemEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(GemEvents::onRespawn);
        NeoForge.EVENT_BUS.addListener(GemEvents::onChangeDimension);
        NeoForge.EVENT_BUS.addListener(GemEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(GemEvents::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(GemEvents::onAddReloadListener);
        NeoForge.EVENT_BUS.addListener(GemEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(ModCommands::register);
    }

    private static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new GemStatCatalog.ReloadListener());
        event.addListener(new GemStatRules.ReloadListener());
    }


    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) GemEffects.refresh(player);
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) GemEffects.refresh(player);
    }

    private static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) GemEffects.refresh(player);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % REGEN_INTERVAL_TICKS != 0) return;

        AttributeInstance attr = player.getAttribute(ModAttributes.HEALTH_REGENERATION);
        if (attr == null) return;

        double perSecond = attr.getValue();
        if (perSecond <= 0.0D) return;

        float current = player.getHealth();
        float max = player.getMaxHealth();
        if (current >= max) return;

        player.setHealth(Math.min(max, current + (float) perSecond));
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof ServerPlayer player)) return;
        if (attacker == event.getEntity()) return;

        float amount = event.getAmount();

        double light = player.getAttributeValue(ModAttributes.LIGHT);
        if (light > 0) {
            amount *= (float) (1.0 + light * GemConfig.LIGHT_DAMAGE_PER_POINT.get());
        }

        double critChance = player.getAttributeValue(ModAttributes.CRITICAL_HIT);
        if (critChance > 0 && player.getRandom().nextDouble() < critChance) {
            double critDamage = player.getAttributeValue(ModAttributes.CRITICAL_DAMAGE);
            amount *= (float) (BASE_CRIT_MULTIPLIER + critDamage);
            if (event.getEntity().level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.CRIT,
                        event.getEntity().getX(), event.getEntity().getY(0.5), event.getEntity().getZ(),
                        12, 0.3, 0.3, 0.3, 0.2);
            }
        }

        event.setAmount(amount);
    }

    private static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer)) return;
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Enemy)) return;

        RandomSource random = victim.getRandom();
        GemElement element = GemSources.elementFor(victim, random);
        GemRarity sourceRarity = GemSources.rarityFromEntity(victim);

        boolean hasTag = sourceRarity != null;
        GemRarity rarity = hasTag ? sourceRarity : GemRarity.COMMON;

        double x = victim.getX();
        double y = victim.getY();
        double z = victim.getZ();

        if (random.nextDouble() < GemConfig.DUST_DROP_CHANCE.get()) {
            int count = (1 + random.nextInt(3)) * GemBalance.dustDropMultiplier(rarity);
            Item dustItem = ModItems.dust(element).get();
            int perStack = new ItemStack(dustItem).getMaxStackSize();
            while (count > 0) {
                int n = Math.min(count, perStack);
                event.getDrops().add(new ItemEntity(victim.level(), x, y, z, new ItemStack(dustItem, n)));
                count -= n;
            }
        }

        if (random.nextDouble() < GemConfig.gemDropChance(rarity, hasTag)) {
            GemSize size = random.nextDouble() < GemConfig.EMPOWERED_SHARE.get()
                    ? GemSize.EMPOWERED : GemSize.LESSER;
            ItemStack gem = GemItem.create(element, size, rarity, victim, random);
            event.getDrops().add(new ItemEntity(victim.level(), x, y, z, gem));
        }
    }
}