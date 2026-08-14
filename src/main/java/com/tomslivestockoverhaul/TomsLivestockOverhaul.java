package com.tomslivestockoverhaul;

import com.tomslivestockoverhaul.config.RAGConfig;
import com.tomslivestockoverhaul.registry.RAGAttachments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.ModConfigSpec;

@Mod(TomsLivestockOverhaul.MODID)
public class TomsLivestockOverhaul {

    public static final String MODID = "tomslivestockoverhaul";

    public TomsLivestockOverhaul(IEventBus modEventBus, ModContainer container) {
        RAGAttachments.ATTACHMENT_TYPES.register(modEventBus);
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, RAGConfig.SPEC);
        // GeneticsEvents / CrowdingHandler use @EventBusSubscriber so they self-register on the
        // NeoForge (game) bus.
    }
}
