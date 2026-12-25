package net.wendy.wendylapidary.registry;

import net.wendy.wendylapidary.WendyLapidaryMod;
import net.wendy.wendylapidary.gem.GemLoadout;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    private ModAttachments() {}

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, WendyLapidaryMod.MODID);

    
    public static final Supplier<AttachmentType<GemLoadout>> GEM_LOADOUT = ATTACHMENTS.register("gem_loadout",
            () -> AttachmentType.serializable(GemLoadout::new).copyOnDeath().build());
}
