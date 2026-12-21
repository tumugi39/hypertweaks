package com.tumugi.network;

import com.tumugi.Constants;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public final class HyperTweaksPayloads {

    private static final int MAX_MAP_ENTRIES = 64;
    private static final int MAX_PHASE_ENTRIES = 16;
    private static final int MAX_CONDITION_LIST_ENTRIES = 32;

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

    private static void writeIntMap(RegistryFriendlyByteBuf buf, Map<String, Integer> map) {
        int size = Math.min(map.size(), MAX_MAP_ENTRIES);
        buf.writeVarInt(size);
        int written = 0;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (written >= size) {
                break;
            }
            buf.writeUtf(entry.getKey(), 64);
            buf.writeVarInt(entry.getValue());
            written++;
        }
    }

    private static Map<String, Integer> readIntMap(RegistryFriendlyByteBuf buf) {
        int size = Math.max(0, Math.min(buf.readVarInt(), MAX_MAP_ENTRIES));
        Map<String, Integer> map = new LinkedHashMap<>(size);
        for (int i = 0; i < size; i++) {
            String key = buf.readUtf(64);
            int value = buf.readVarInt();
            map.put(key, value);
        }
        return map;
    }

    private static void writeStringList(RegistryFriendlyByteBuf buf, List<String> list) {
        int size = Math.min(list.size(), MAX_CONDITION_LIST_ENTRIES);
        buf.writeVarInt(size);
        for (int i = 0; i < size; i++) {
            buf.writeUtf(list.get(i), 128);
        }
    }

    private static List<String> readStringList(RegistryFriendlyByteBuf buf) {
        int size = Math.max(0, Math.min(buf.readVarInt(), MAX_CONDITION_LIST_ENTRIES));
        List<String> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(buf.readUtf(128));
        }
        return List.copyOf(list);
    }

    private static void writePhaseRequirementMap(RegistryFriendlyByteBuf buf, Map<Integer, PhaseRequirementInfo> map) {
        int size = Math.min(map.size(), MAX_PHASE_ENTRIES);
        buf.writeVarInt(size);
        int written = 0;
        for (Map.Entry<Integer, PhaseRequirementInfo> entry : map.entrySet()) {
            if (written >= size) {
                break;
            }
            buf.writeVarInt(entry.getKey());
            PhaseRequirementInfo info = entry.getValue();
            buf.writeBoolean(info.isDefault());
            buf.writeUtf(info.customDescription(), 256);
            writeStringList(buf, info.items());
            writeStringList(buf, info.itemTags());
            writeStringList(buf, info.advancements());
            buf.writeBoolean(info.requireEndReturn());
            written++;
        }
    }

    private static Map<Integer, PhaseRequirementInfo> readPhaseRequirementMap(RegistryFriendlyByteBuf buf) {
        int size = Math.max(0, Math.min(buf.readVarInt(), MAX_PHASE_ENTRIES));
        Map<Integer, PhaseRequirementInfo> map = new LinkedHashMap<>(size);
        for (int i = 0; i < size; i++) {
            int phase = buf.readVarInt();
            boolean isDefault = buf.readBoolean();
            String customDescription = buf.readUtf(256);
            List<String> items = readStringList(buf);
            List<String> itemTags = readStringList(buf);
            List<String> advancements = readStringList(buf);
            boolean requireEndReturn = buf.readBoolean();
            map.put(phase, new PhaseRequirementInfo(isDefault, customDescription, items, itemTags, advancements, requireEndReturn));
        }
        return map;
    }

    public record PhaseRequirementInfo(
            boolean isDefault,
            String customDescription,
            List<String> items,
            List<String> itemTags,
            List<String> advancements,
            boolean requireEndReturn
    ) {
    }

    public record S2CPermissionSyncPayload(
            boolean serverAllowed,
            boolean singleplayer,
            boolean singleplayerStrict,
            long allowedMask,
            long unlockedMask,
            long activeMask,
            int highestPhase,
            long missingItemMask,
            boolean envTimeLocked,
            boolean envWeatherLocked,
            int envWeatherState,
            Map<String, Double> values,
            Map<String, Integer> tweakPhases,
            Map<Integer, PhaseRequirementInfo> phaseRequirements
    ) implements CustomPacketPayload {

        public static final Type<S2CPermissionSyncPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "permission_sync")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, S2CPermissionSyncPayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    buf.writeBoolean(payload.serverAllowed());
                    buf.writeBoolean(payload.singleplayer());
                    buf.writeBoolean(payload.singleplayerStrict());
                    buf.writeLong(payload.allowedMask());
                    buf.writeLong(payload.unlockedMask());
                    buf.writeLong(payload.activeMask());
                    buf.writeVarInt(payload.highestPhase());
                    buf.writeLong(payload.missingItemMask());
                    buf.writeBoolean(payload.envTimeLocked());
                    buf.writeBoolean(payload.envWeatherLocked());
                    buf.writeVarInt(payload.envWeatherState());
                    writeValueMap(buf, payload.values());
                    writeIntMap(buf, payload.tweakPhases());
                    writePhaseRequirementMap(buf, payload.phaseRequirements());
                },
                buf -> new S2CPermissionSyncPayload(
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readLong(),
                        buf.readLong(),
                        buf.readLong(),
                        buf.readVarInt(),
                        buf.readLong(),
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readVarInt(),
                        readValueMap(buf),
                        readIntMap(buf),
                        readPhaseRequirementMap(buf)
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
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "tweak_update")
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
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "batch_sync")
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

    public record C2SOpenDirectMenuPayload(String tweakId) implements CustomPacketPayload {

        public static final Type<C2SOpenDirectMenuPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "open_direct_menu")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, C2SOpenDirectMenuPayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> buf.writeUtf(payload.tweakId(), 64),
                buf -> new C2SOpenDirectMenuPayload(buf.readUtf(64))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record C2SEnvironmentControlPayload(int action, long value) implements CustomPacketPayload {

        public static final int ACTION_SET_TIME = 0;
        public static final int ACTION_TOGGLE_TIME_LOCK = 1;
        public static final int ACTION_SET_WEATHER = 2;
        public static final int ACTION_TOGGLE_WEATHER_LOCK = 3;

        public static final Type<C2SEnvironmentControlPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "environment_control")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, C2SEnvironmentControlPayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    buf.writeVarInt(payload.action());
                    buf.writeLong(payload.value());
                },
                buf -> new C2SEnvironmentControlPayload(
                        buf.readVarInt(),
                        buf.readLong()
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record C2STeleportPayload() implements CustomPacketPayload {

        public static final Type<C2STeleportPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "teleport")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, C2STeleportPayload> STREAM_CODEC =
                StreamCodec.unit(new C2STeleportPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record S2CChunkBorderPayload(
            int chunkX,
            int chunkZ,
            int blockY,
            int colorArgb,
            int durationTicks
    ) implements CustomPacketPayload {

        public static final Type<S2CChunkBorderPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "chunk_border")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, S2CChunkBorderPayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    buf.writeVarInt(payload.chunkX());
                    buf.writeVarInt(payload.chunkZ());
                    buf.writeVarInt(payload.blockY());
                    buf.writeInt(payload.colorArgb());
                    buf.writeVarInt(payload.durationTicks());
                },
                buf -> new S2CChunkBorderPayload(
                        buf.readVarInt(),
                        buf.readVarInt(),
                        buf.readVarInt(),
                        buf.readInt(),
                        buf.readVarInt()
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
