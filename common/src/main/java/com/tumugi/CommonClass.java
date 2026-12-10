package com.tumugi;

import com.tumugi.platform.Services;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class CommonClass {

    private static final AtomicReference<Consumer<CustomPacketPayload>> CLIENT_PACKET_SENDER = new AtomicReference<>();

    private CommonClass() {
    }

    public static void init() {
        Constants.LOG.info("Initializing {} on {} ({})", Constants.MOD_NAME, Services.PLATFORM.getPlatformName(), Services.PLATFORM.getEnvironmentName());
    }

    public static void setClientPacketSender(Consumer<CustomPacketPayload> sender) {
        CLIENT_PACKET_SENDER.set(sender);
    }

    public static void sendClientPayload(CustomPacketPayload payload) {
        Consumer<CustomPacketPayload> sender = CLIENT_PACKET_SENDER.get();
        if (sender != null) {
            sender.accept(payload);
        }
    }
}
