package net.wendy.wendylapidary.network;

import net.wendy.wendylapidary.gem.GemEffects;
import net.wendy.wendylapidary.gem.GemLoadout;
import net.wendy.wendylapidary.menu.GemLoadoutMenu;
import net.wendy.wendylapidary.registry.ModAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {}

    private static final String PROTOCOL_VERSION = "1";

    public static void init(IEventBus modBus) {
        modBus.addListener(ModNetwork::register);
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(OpenLoadoutPayload.TYPE, OpenLoadoutPayload.STREAM_CODEC,
                ModNetwork::handleOpenLoadout);
    }

    private static void handleOpenLoadout(OpenLoadoutPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                openLoadout(player);
            }
        });
    }

    
    public static void openLoadout(ServerPlayer player) {
        GemLoadout loadout = player.getData(ModAttachments.GEM_LOADOUT);
        SimpleContainer container = new SimpleContainer(GemLoadout.SIZE);
        loadout.fill(container);
                container.addListener(changed -> {
            loadout.readFrom(changed);
            GemEffects.refresh(player);
        });
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new GemLoadoutMenu(id, inventory, container),
                Component.translatable("screen.wendylapidary.loadout")));
    }
}
