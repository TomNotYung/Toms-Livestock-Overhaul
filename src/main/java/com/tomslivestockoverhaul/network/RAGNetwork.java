package com.tomslivestockoverhaul.network;

import com.tomslivestockoverhaul.TomsLivestockOverhaul;
import com.tomslivestockoverhaul.client.ClientGenotypeHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = TomsLivestockOverhaul.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class RAGNetwork {

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(GenotypeSyncPayload.TYPE, GenotypeSyncPayload.STREAM_CODEC, ClientGenotypeHandler::handle);
    }

    private RAGNetwork() {}
}
