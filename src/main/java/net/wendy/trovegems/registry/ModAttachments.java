package net.wendy.trovegems.registry;

import net.wendy.trovegems.TroveGemsMod;
import net.wendy.trovegems.gem.GemLoadout;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    private ModAttachments() {}

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, TroveGemsMod.MODID);

    
    public static final Supplier<AttachmentType<GemLoadout>> GEM_LOADOUT = ATTACHMENTS.register("gem_loadout",
            () -> AttachmentType.serializable(GemLoadout::new).copyOnDeath().build());
}
