package com.tumugi.network;

import com.tumugi.Constants;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class HyperTweaksPayloads {

    private static final int MAX_MAP_ENTRIES = 64;

    private HyperTweaksPayloads() {
    }

    private static void writeValueMap(RegistryFriendlyByteBuf buf, Map<String, Double> map) {
        int size = Math.min(map.size(), MAX_MAP_ENTRIES);
        buf.writeVarInt(size);
        int written = 0;
        for (Map.Entry<String, Double> entry : map.entrySet()) {
            if (written >= size) {
                break;
            }
            buf.writeUtf(entry.getKey(), 64);
            buf.writeDouble(entry.getValue());
            written++;
        }
    }

    private static Map<String, Double> readValueMap(RegistryFriendlyByteBuf buf) {
        int size = Math.max(0, Math.min(buf.readVarInt(), MAX_MAP_ENTRIES));
        Map<String, Double> map = new LinkedHashMap<>(size);
        for (int i = 0; i < size; i++) {
            String key = buf.readUtf(64);
            double value = buf.readDouble();
            map.put(key, value);
        }
        return map;
    }

    public record S2CPermissionSyncPayload(
            boolean serverAllowed,
            boolean singleplayer,
            long allowedMask,
            long unlockedMask,
            long activeMask,
            Map<String, Double> values
    ) implements CustomPacketPayload {

        public static final Type<S2CPermissionSyncPayload> TYPE = new Type<>(
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "permission_sync")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, S2CPermissionSyncPayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    buf.writeBoolean(payload.serverAllowed());
                    buf.writeBoolean(payload.singleplayer());
                    buf.writeLong(payload.allowedMask());
                    buf.writeLong(payload.unlockedMask());
                    buf.writeLong(payload.activeMask());
                    writeValueMap(buf, payload.values());
                },
                buf -> new S2CPermissionSyncPayload(
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readLong(),
                        buf.readLong(),
                        buf.readLong(),
                        readValueMap(buf)
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record C2STweakUpdatePayload(
            String tweakId,
            boolean enabled,
            double value
    ) implements CustomPacketPayload {

        public static final Type<C2STweakUpdatePayload> TYPE = new Type<>(
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "tweak_update")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, C2STweakUpdatePayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    buf.writeUtf(payload.tweakId(), 64);
                    buf.writeBoolean(payload.enabled());
                    buf.writeDouble(payload.value());
                },
                buf -> new C2STweakUpdatePayload(
                        buf.readUtf(64),
                        buf.readBoolean(),
                        buf.readDouble()
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record C2SBatchSyncPayload(
            long enabledMask,
            Map<String, Double> values
    ) implements CustomPacketPayload {

        public static final Type<C2SBatchSyncPayload> TYPE = new Type<>(
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "batch_sync")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, C2SBatchSyncPayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    buf.writeLong(payload.enabledMask());
                    writeValueMap(buf, payload.values());
                },
                buf -> new C2SBatchSyncPayload(
                        buf.readLong(),
                        readValueMap(buf)
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
