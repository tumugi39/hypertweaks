package com.tumugi;

import com.tumugi.platform.Services;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

public final class CommonClass {

    private static final AtomicReference<Consumer<CustomPacketPayload>> CLIENT_PACKET_SENDER = new AtomicReference<>();
    private static final AtomicReference<ToDoubleFunction<Player>> CLIENT_FAST_CHARGE_PROVIDER = new AtomicReference<>(player -> 1.0);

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

    public static void setClientFastChargeProvider(ToDoubleFunction<Player> provider) {
        CLIENT_FAST_CHARGE_PROVIDER.set(provider != null ? provider : player -> 1.0);
    }

    public static double getClientFastChargeMultiplier(Player player) {
        ToDoubleFunction<Player> provider = CLIENT_FAST_CHARGE_PROVIDER.get();
        return provider != null ? provider.applyAsDouble(player) : 1.0;
    }
}
