package com.tumugi.server;

import com.tumugi.Constants;
import com.tumugi.config.ServerConfig;
import com.tumugi.menu.DirectMenuHandler;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.platform.Services;
import com.tumugi.tweak.PlayerTweakData;
import com.tumugi.tweak.TweakId;
import com.tumugi.tweak.TweakUnlockTier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class ServerTweakManager {

    private static final float DEFAULT_FLYING_SPEED = 0.05F;
    private static final double DEFAULT_STEP_HEIGHT = 0.6;
    private static final long FLIGHT_FALL_GRACE_TICKS = 100L;
    private static final long TELEPORT_COOLDOWN_TICKS = 5L;
    private static final int GROWTH_BOOST_RADIUS = 16;

    private static final ResourceLocation MOD_SPEED = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "speed_boost");
    private static final ResourceLocation MOD_NO_FALL = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "no_fall");
    private static final ResourceLocation MOD_STEP_ASSIST = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "step_assist");
    private static final ResourceLocation MOD_ATTACK_DAMAGE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "attack_damage");
    private static final ResourceLocation MOD_ATTACK_SPEED = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "attack_speed");
    private static final ResourceLocation MOD_NO_KNOCKBACK = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "no_knockback");
    private static final ResourceLocation MOD_NO_EXPLOSION_KNOCKBACK = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "no_explosion_knockback");
    private static final ResourceLocation MOD_REACH_BLOCK = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "reach_block");
    private static final ResourceLocation MOD_REACH_ENTITY = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "reach_entity");
    private static final ResourceLocation MOD_FAST_BREAK = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "fast_break");

    private static final Map<UUID, PlayerTweakData> PLAYER_DATA = new ConcurrentHashMap<>();
    private static final Set<UUID> GRANTED_FLIGHT = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> MODIFIED_FLYING_SPEED = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> ACTIVE_MOB_STEALTH = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> FLIGHT_FALL_GRACE_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> TELEPORT_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_ALLOWED_MASK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_UNLOCKED_MASK = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> JOIN_GRACE_TICKS = new ConcurrentHashMap<>();
    private static int unlockCheckTickCounter = 0;
    private static boolean lastStrictSingleplayer = false;
    private static volatile @Nullable Thread serverThread = null;

    private ServerTweakManager() {
    }

    public static boolean isServerThread() {
        Thread thread = serverThread;
        return thread != null && Thread.currentThread() == thread;
    }

    public static void onServerStarting(MinecraftServer server) {
        Thread runningThread = server.getRunningThread();
        serverThread = runningThread != null ? runningThread : Thread.currentThread();
        ServerConfig.load();
        PlayerUnlockStore.load(server);
        ChunkBlockManager.onServerStarting(server);
        PLAYER_DATA.clear();
        GRANTED_FLIGHT.clear();
        MODIFIED_FLYING_SPEED.clear();
        ACTIVE_MOB_STEALTH.clear();
        FLIGHT_FALL_GRACE_UNTIL.clear();
        TELEPORT_COOLDOWN_UNTIL.clear();
        LAST_ALLOWED_MASK.clear();
        LAST_UNLOCKED_MASK.clear();
        JOIN_GRACE_TICKS.clear();
        unlockCheckTickCounter = 0;
        lastStrictSingleplayer = ServerConfig.isStrictSingleplayer(server);
        if (!lastStrictSingleplayer && (PlayerUnlockStore.isEnvTimeLocked() || PlayerUnlockStore.isEnvWeatherLocked())) {
            releaseEnvironmentLocks(server);
        }
    }

    public static void onServerStarted(MinecraftServer server) {
        ChunkBlockManager.onServerStarted(server);
    }

    public static void onServerStopping(MinecraftServer server) {
        ChunkBlockManager.onServerStopping(server);
        PlayerUnlockStore.saveIfDirty();
        PlayerUnlockStore.clear();
        PLAYER_DATA.clear();
        GRANTED_FLIGHT.clear();
        MODIFIED_FLYING_SPEED.clear();
        ACTIVE_MOB_STEALTH.clear();
        FLIGHT_FALL_GRACE_UNTIL.clear();
        TELEPORT_COOLDOWN_UNTIL.clear();
        LAST_ALLOWED_MASK.clear();
        LAST_UNLOCKED_MASK.clear();
        JOIN_GRACE_TICKS.clear();
        unlockCheckTickCounter = 0;
        lastStrictSingleplayer = false;
        serverThread = null;
    }

    public static void onPlayerJoin(MinecraftServer server, ServerPlayer player) {
        UUID uuid = player.getUUID();
        PLAYER_DATA.computeIfAbsent(uuid, ignored -> new PlayerTweakData());
        JOIN_GRACE_TICKS.put(uuid, 40);
        evaluateUnlocks(server, player, false);
        long allowedMask = ServerConfig.getAllowedMask(server, player);
        long unlockedMask = getEffectiveUnlockedMask(server, player);
        long usableMask = allowedMask & unlockedMask;
        LAST_ALLOWED_MASK.put(uuid, allowedMask);
        LAST_UNLOCKED_MASK.put(uuid, unlockedMask);
        PlayerTweakData data = PLAYER_DATA.get(uuid);
        data.filterByAllowedMask(usableMask);
        applyPersistentEffects(player, data, usableMask);
        syncToPlayer(server, player, allowedMask, unlockedMask, data);
    }

    public static void onPlayerLeave(ServerPlayer player) {
        UUID uuid = player.getUUID();
        removeAllModifiers(player);
        revokeGrantedFlight(player);
        PLAYER_DATA.remove(uuid);
        ACTIVE_MOB_STEALTH.remove(uuid);
        FLIGHT_FALL_GRACE_UNTIL.remove(uuid);
        TELEPORT_COOLDOWN_UNTIL.remove(uuid);
        LAST_ALLOWED_MASK.remove(uuid);
        LAST_UNLOCKED_MASK.remove(uuid);
        JOIN_GRACE_TICKS.remove(uuid);
        MiningTweakHandler.clearPlayer(uuid);
    }

    public static void onPlayerRespawn(MinecraftServer server, ServerPlayer player) {
        UUID uuid = player.getUUID();
        FLIGHT_FALL_GRACE_UNTIL.remove(uuid);
        PlayerTweakData data = PLAYER_DATA.computeIfAbsent(uuid, ignored -> new PlayerTweakData());
        long allowedMask = ServerConfig.getAllowedMask(server, player);
        long unlockedMask = getEffectiveUnlockedMask(server, player);
        long usableMask = allowedMask & unlockedMask;
        LAST_ALLOWED_MASK.put(uuid, allowedMask);
        LAST_UNLOCKED_MASK.put(uuid, unlockedMask);
        data.filterByAllowedMask(usableMask);
        applyPersistentEffects(player, data, usableMask);
        syncToPlayer(server, player, allowedMask, unlockedMask, data);
    }

    public static void handleUpdate(MinecraftServer server, ServerPlayer player, HyperTweaksPayloads.C2STweakUpdatePayload payload) {
        UUID uuid = player.getUUID();
        PlayerTweakData data = PLAYER_DATA.computeIfAbsent(uuid, ignored -> new PlayerTweakData());
        long allowedMask = ServerConfig.getAllowedMask(server, player);
        long unlockedMask = getEffectiveUnlockedMask(server, player);
        long usableMask = allowedMask & unlockedMask;
        LAST_ALLOWED_MASK.put(uuid, allowedMask);
        LAST_UNLOCKED_MASK.put(uuid, unlockedMask);

        TweakId id = TweakId.byId(payload.tweakId());
        if (id != null && (usableMask & id.bit()) != 0L) {
            data.setEnabled(id, payload.enabled());
            if (id.hasParameter()) {
                data.setValue(id, payload.value());
            }
        }
        data.filterByAllowedMask(usableMask);
        applyPersistentEffects(player, data, usableMask);
        if (id == TweakId.ENVIRONMENT_CONTROL && !isEffective(data, usableMask, TweakId.ENVIRONMENT_CONTROL)) {
            releaseEnvironmentLocks(server);
        }
        syncToPlayer(server, player, allowedMask, unlockedMask, data);
    }

    public static void handleBatchSync(MinecraftServer server, ServerPlayer player, HyperTweaksPayloads.C2SBatchSyncPayload payload) {
        UUID uuid = player.getUUID();
        JOIN_GRACE_TICKS.remove(uuid);
        PlayerTweakData data = PLAYER_DATA.computeIfAbsent(uuid, ignored -> new PlayerTweakData());
        long allowedMask = ServerConfig.getAllowedMask(server, player);
        long unlockedMask = getEffectiveUnlockedMask(server, player);
        long usableMask = allowedMask & unlockedMask;
        LAST_ALLOWED_MASK.put(uuid, allowedMask);
        LAST_UNLOCKED_MASK.put(uuid, unlockedMask);

        data.applyValueMap(payload.values());
        data.applyMask(payload.enabledMask() & usableMask);
        applyPersistentEffects(player, data, usableMask);
        if (!isEffective(data, usableMask, TweakId.ENVIRONMENT_CONTROL)) {
            releaseEnvironmentLocks(server);
        }
        syncToPlayer(server, player, allowedMask, unlockedMask, data);
    }

    public static void handleOpenDirectMenu(MinecraftServer server, ServerPlayer player, HyperTweaksPayloads.C2SOpenDirectMenuPayload payload) {
        TweakId id = TweakId.byId(payload.tweakId());
        if (id != null && id.hasOpenAction() && id != TweakId.ENVIRONMENT_CONTROL) {
            DirectMenuHandler.openDirectMenu(player, id);
        }
    }

    public static void handleTeleport(MinecraftServer server, ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator() || !isTweakActive(player, TweakId.TELEPORT)) {
            return;
        }
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        UUID uuid = player.getUUID();
        Long cooldownUntil = TELEPORT_COOLDOWN_UNTIL.get(uuid);
        if (cooldownUntil != null && now < cooldownUntil) {
            return;
        }

        double maxDist = getTweakValue(player, TweakId.TELEPORT);
        Vec3 eyePos = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 endPos = eyePos.add(look.scale(maxDist));
        BlockHitResult hit = level.clip(new ClipContext(
                eyePos,
                endPos,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));

        Vec3 dest = findSafeTeleportDestination(level, player, eyePos, endPos, look, hit);
        if (dest == null) {
            player.displayClientMessage(
                    Component.translatable("hypertweaks.message.teleport_no_safe_space").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        if (player.isPassenger()) {
            player.stopRiding();
        }
        double oldX = player.getX();
        double oldY = player.getY();
        double oldZ = player.getZ();
        level.sendParticles(ParticleTypes.PORTAL, oldX, oldY + 1.0, oldZ, 18, 0.3, 0.5, 0.3, 0.1);
        level.playSound(null, oldX, oldY, oldZ, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.0F);

        player.resetFallDistance();
        player.teleportTo(dest.x, dest.y, dest.z);
        level.sendParticles(ParticleTypes.PORTAL, dest.x, dest.y + 1.0, dest.z, 24, 0.3, 0.5, 0.3, 0.1);
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.05F);
        TELEPORT_COOLDOWN_UNTIL.put(uuid, now + TELEPORT_COOLDOWN_TICKS);
    }

    private static @Nullable Vec3 findSafeTeleportDestination(
            ServerLevel level,
            ServerPlayer player,
            Vec3 eyePos,
            Vec3 endPos,
            Vec3 look,
            BlockHitResult hit
    ) {
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos hitPos = hit.getBlockPos();
            Direction dir = hit.getDirection();
            BlockPos facePos = hitPos.relative(dir);
            if (dir == Direction.DOWN) {
                BlockPos belowFace = facePos.below();
                if (isSafeTeleportSpot(level, player, belowFace)) {
                    return toFeetCenter(belowFace);
                }
            }
            if (isSafeTeleportSpot(level, player, facePos)) {
                return toFeetCenter(facePos);
            }
            if (dir.getAxis().isHorizontal()) {
                BlockPos ledgeTop = hitPos.above();
                if (isSafeTeleportSpot(level, player, ledgeTop)) {
                    return toFeetCenter(ledgeTop);
                }
            }
            double hitDist = hit.getLocation().distanceTo(eyePos);
            for (double d = hitDist - 0.5; d >= 1.0; d -= 0.5) {
                Vec3 sample = eyePos.add(look.scale(d));
                BlockPos candidate = BlockPos.containing(sample);
                if (isSafeTeleportSpot(level, player, candidate)) {
                    return toFeetCenter(candidate);
                }
                if (isSafeTeleportSpot(level, player, candidate.above())) {
                    return toFeetCenter(candidate.above());
                }
                if (isSafeTeleportSpot(level, player, candidate.below())) {
                    return toFeetCenter(candidate.below());
                }
            }
            return null;
        }

        double maxDist = endPos.distanceTo(eyePos);
        for (double d = maxDist; d >= 1.0; d -= 0.5) {
            Vec3 sample = eyePos.add(look.scale(d));
            BlockPos candidate = BlockPos.containing(sample);
            if (isSafeTeleportSpot(level, player, candidate)) {
                return toFeetCenter(candidate);
            }
            if (isSafeTeleportSpot(level, player, candidate.above())) {
                return toFeetCenter(candidate.above());
            }
            if (isSafeTeleportSpot(level, player, candidate.below())) {
                return toFeetCenter(candidate.below());
            }
        }
        return null;
    }

    private static boolean isSafeTeleportSpot(ServerLevel level, ServerPlayer player, BlockPos feetPos) {
        if (feetPos.getY() < level.getMinBuildHeight() || feetPos.getY() >= level.getMaxBuildHeight() - 1) {
            return false;
        }
        if (!level.isLoaded(feetPos)) {
            return false;
        }
        BlockState feetState = level.getBlockState(feetPos);
        BlockState headState = level.getBlockState(feetPos.above());
        if (isHazard(feetState) || isHazard(headState)) {
            return false;
        }
        AABB box = player.getDimensions(player.getPose()).makeBoundingBox(
                feetPos.getX() + 0.5,
                feetPos.getY(),
                feetPos.getZ() + 0.5
        );
        return level.noCollision(player, box.deflate(1.0E-4));
    }

    private static boolean isHazard(BlockState state) {
        return state.getFluidState().is(FluidTags.LAVA) || state.is(BlockTags.FIRE);
    }

    private static Vec3 toFeetCenter(BlockPos pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    }

    public static void handleEnvironmentControl(MinecraftServer server, ServerPlayer player, HyperTweaksPayloads.C2SEnvironmentControlPayload payload) {
        if (!ServerConfig.isStrictSingleplayer(server) || !isTweakActive(player, TweakId.ENVIRONMENT_CONTROL)) {
            refreshPlayerState(server, player, true);
            return;
        }
        switch (payload.action()) {
            case HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_SET_TIME -> {
                ServerLevel overworld = server.overworld();
                if (overworld != null) {
                    long currentTotal = overworld.getDayTime();
                    long dayBase = Math.floorDiv(currentTotal, 24000L) * 24000L;
                    long timeOfDay = Math.floorMod(payload.value(), 24000L);
                    long targetTime = dayBase + timeOfDay;
                    for (ServerLevel lvl : server.getAllLevels()) {
                        lvl.setDayTime(targetTime);
                    }
                }
            }
            case HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_TOGGLE_TIME_LOCK -> {
                boolean lock = payload.value() != 0L;
                server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(!lock, server);
                PlayerUnlockStore.setEnvTimeLocked(lock);
            }
            case HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_SET_WEATHER -> {
                ServerLevel overworld = server.overworld();
                if (overworld != null) {
                    int mode = (int) payload.value();
                    switch (mode) {
                        case 0 -> overworld.setWeatherParameters(ServerLevel.RAIN_DELAY.sample(overworld.getRandom()), 0, false, false);
                        case 1 -> overworld.setWeatherParameters(0, ServerLevel.RAIN_DURATION.sample(overworld.getRandom()), true, false);
                        case 2 -> overworld.setWeatherParameters(0, ServerLevel.THUNDER_DURATION.sample(overworld.getRandom()), true, true);
                        default -> {
                        }
                    }
                }
            }
            case HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_TOGGLE_WEATHER_LOCK -> {
                boolean lock = payload.value() != 0L;
                server.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(!lock, server);
                PlayerUnlockStore.setEnvWeatherLocked(lock);
            }
            default -> {
            }
        }
        refreshPlayerState(server, player, true);
    }

    public static void onServerTick(MinecraftServer server) {
        ChunkBlockManager.onServerTick(server);
        unlockCheckTickCounter++;
        boolean checkUnlocks = (unlockCheckTickCounter % 10 == 0);
        boolean strictSingleplayer = ServerConfig.isStrictSingleplayer(server);
        if (!strictSingleplayer && (lastStrictSingleplayer || PlayerUnlockStore.isEnvTimeLocked() || PlayerUnlockStore.isEnvWeatherLocked())) {
            releaseEnvironmentLocks(server);
            if (lastStrictSingleplayer) {
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    p.sendSystemMessage(
                            Component.translatable("hypertweaks.message.env_locked_lan").withStyle(ChatFormatting.RED)
                    );
                }
            }
        }
        lastStrictSingleplayer = strictSingleplayer;

        boolean anyEnvControlActiveOrGrace = false;
        Map<ServerLevel, List<ServerPlayer>> growthBoostPlayers = new HashMap<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            Integer grace = JOIN_GRACE_TICKS.get(uuid);
            if (grace != null) {
                if (grace <= 1) {
                    JOIN_GRACE_TICKS.remove(uuid);
                } else {
                    JOIN_GRACE_TICKS.put(uuid, grace - 1);
                }
            }

            PlayerTweakData data = PLAYER_DATA.computeIfAbsent(uuid, ignored -> new PlayerTweakData());
            if (checkUnlocks) {
                evaluateUnlocks(server, player, true);
            }
            long allowedMask = ServerConfig.getAllowedMask(server, player);
            long unlockedMask = getEffectiveUnlockedMask(server, player);
            long usableMask = allowedMask & unlockedMask;
            Long previousAllowed = LAST_ALLOWED_MASK.put(uuid, allowedMask);
            Long previousUnlocked = LAST_UNLOCKED_MASK.put(uuid, unlockedMask);
            if (previousAllowed == null || previousAllowed != allowedMask
                    || previousUnlocked == null || previousUnlocked != unlockedMask) {
                data.filterByAllowedMask(usableMask);
                applyPersistentEffects(player, data, usableMask);
                syncToPlayer(server, player, allowedMask, unlockedMask, data);
            }

            if (JOIN_GRACE_TICKS.containsKey(uuid) || isEffective(data, usableMask, TweakId.ENVIRONMENT_CONTROL)) {
                anyEnvControlActiveOrGrace = true;
            }

            if (usableMask == 0L) {
                continue;
            }

            applyFlightTick(player, data, usableMask);

            if (isEffective(data, usableMask, TweakId.NO_HUNGER)) {
                FoodData food = player.getFoodData();
                if (food.getFoodLevel() < 20) {
                    food.setFoodLevel(20);
                }
                if (food.getSaturationLevel() < 20.0F) {
                    food.setSaturation(20.0F);
                }
            }

            if (isEffective(data, usableMask, TweakId.ITEM_MAGNET)
                    && player.isAlive()
                    && !player.isSpectator()
                    && !player.isShiftKeyDown()) {
                applyItemMagnet(player, data.getValue(TweakId.ITEM_MAGNET));
            }

            if (isEffective(data, usableMask, TweakId.GROWTH_BOOST)
                    && player.isAlive()
                    && !player.isSpectator()) {
                growthBoostPlayers.computeIfAbsent(player.serverLevel(), ignored -> new ArrayList<>()).add(player);
            }
        }

        for (Map.Entry<ServerLevel, List<ServerPlayer>> entry : growthBoostPlayers.entrySet()) {
            applyGrowthBoost(entry.getKey(), entry.getValue());
        }

        if (strictSingleplayer
                && (PlayerUnlockStore.isEnvTimeLocked() || PlayerUnlockStore.isEnvWeatherLocked())
                && !anyEnvControlActiveOrGrace) {
            releaseEnvironmentLocks(server);
        }
    }

    private static long getEffectiveUnlockedMask(MinecraftServer server, ServerPlayer player) {
        if (!ServerConfig.isRequireUnlockInSurvival() || player.isCreative()) {
            return TweakId.allMask();
        }
        return PlayerUnlockStore.getPersistedUnlockedMask(player.getUUID());
    }

    private static long evaluateUnlocks(MinecraftServer server, ServerPlayer player, boolean notifyPlayer) {
        if (!ServerConfig.isRequireUnlockInSurvival() || player.isCreative() || player.isSpectator()) {
            return 0L;
        }
        UUID uuid = player.getUUID();
        PlayerUnlockStore.pruneSuppressedAdvancements(uuid, advId -> {
            AdvancementHolder holder = server.getAdvancements().get(advId);
            return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
        });

        for (TweakId id : TweakId.values()) {
            if (!id.hasRequiredItems()) {
                continue;
            }
            for (String itemIdStr : id.requiredItemIds()) {
                if (PlayerUnlockStore.hasObtainedItem(uuid, itemIdStr)) {
                    continue;
                }
                ResourceLocation itemId = ResourceLocation.tryParse(itemIdStr);
                if (itemId == null) {
                    continue;
                }
                var itemOpt = BuiltInRegistries.ITEM.getOptional(itemId);
                if (itemOpt.isEmpty()) {
                    continue;
                }
                var targetItem = itemOpt.get();
                boolean inInventory = player.getInventory().contains(stack -> stack.is(targetItem));
                boolean inStats = !PlayerUnlockStore.isItemStatSuppressed(uuid, itemIdStr)
                        && (player.getStats().getValue(Stats.ITEM_CRAFTED.get(targetItem)) > 0
                                || player.getStats().getValue(Stats.ITEM_PICKED_UP.get(targetItem)) > 0
                                || player.getStats().getValue(Stats.ITEM_USED.get(targetItem)) > 0);
                if (inInventory || inStats) {
                    PlayerUnlockStore.recordObtainedItem(uuid, itemIdStr);
                }
            }
        }

        long existing = PlayerUnlockStore.getPersistedUnlockedMask(uuid);
        int highestStoredPhase = PlayerUnlockStore.getHighestPhase(uuid);
        if (highestStoredPhase >= TweakUnlockTier.MAX_PHASE && (existing & TweakId.allMask()) == TweakId.allMask()) {
            return 0L;
        }

        TweakUnlockTier highestMatched = TweakUnlockTier.NONE;
        for (TweakUnlockTier tier : TweakUnlockTier.values()) {
            if (!tier.requiresUnlock()) {
                continue;
            }
            if (tier.phaseNumber() > highestMatched.phaseNumber()
                    && ServerConfig.matchesPhaseCondition(server, player, tier)) {
                highestMatched = tier;
            }
        }

        boolean phaseAdvanced = false;
        if (highestMatched.requiresUnlock()) {
            phaseAdvanced = PlayerUnlockStore.recordPhaseReached(uuid, highestMatched.phaseNumber());
        }
        int effectivePhase = Math.max(highestStoredPhase, highestMatched.phaseNumber());
        if (effectivePhase <= 0) {
            return 0L;
        }

        // Unlock tweaks up to effectivePhase whose item prerequisites (if any) are also satisfied
        long candidateMask = 0L;
        for (TweakId id : TweakId.values()) {
            int phase = ServerConfig.getTweakPhase(id);
            if (phase > 0 && phase <= effectivePhase) {
                if (!id.hasRequiredItems() || PlayerUnlockStore.hasObtainedAnyItem(uuid, id.requiredItemIds())) {
                    candidateMask |= id.bit();
                }
            }
        }

        long newlyUnlocked = PlayerUnlockStore.grantUnlocks(uuid, candidateMask);
        if (notifyPlayer && (newlyUnlocked != 0L || phaseAdvanced)) {
            long allowedMask = ServerConfig.getAllowedMask(server, player);
            long visibleMask = newlyUnlocked & allowedMask;
            if (visibleMask != 0L) {
                MutableComponent names = Component.empty();
                boolean first = true;
                for (TweakId id : TweakId.values()) {
                    if ((visibleMask & id.bit()) != 0L) {
                        if (!first) {
                            names.append(", ");
                        }
                        names.append(id.displayName());
                        first = false;
                    }
                }
                if (phaseAdvanced && highestMatched.requiresUnlock()) {
                    player.sendSystemMessage(
                            Component.translatable("hypertweaks.message.unlocked_phase", highestMatched.phaseLabel(), names)
                                    .withStyle(ChatFormatting.GOLD)
                    );
                } else {
                    player.sendSystemMessage(
                            Component.translatable("hypertweaks.message.unlocked", names)
                                    .withStyle(ChatFormatting.GOLD)
                    );
                }
                player.level().playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.PLAYER_LEVELUP,
                        SoundSource.PLAYERS,
                        0.5F,
                        1.2F
                );
            } else if (phaseAdvanced && allowedMask != 0L && highestMatched.requiresUnlock()) {
                player.sendSystemMessage(
                        Component.translatable("hypertweaks.message.unlocked_phase_only", highestMatched.phaseLabel())
                                .withStyle(ChatFormatting.GOLD)
                );
                player.level().playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.PLAYER_LEVELUP,
                        SoundSource.PLAYERS,
                        0.5F,
                        1.2F
                );
            }
        }
        return newlyUnlocked;
    }

    private static long getMissingItemMask(ServerPlayer player) {
        if (!ServerConfig.isRequireUnlockInSurvival() || player.isCreative()) {
            return 0L;
        }
        UUID uuid = player.getUUID();
        long persisted = PlayerUnlockStore.getPersistedUnlockedMask(uuid);
        long mask = 0L;
        for (TweakId id : TweakId.values()) {
            if (id.hasRequiredItems()
                    && ServerConfig.requiresUnlock(id)
                    && (persisted & id.bit()) == 0L
                    && !PlayerUnlockStore.hasObtainedAnyItem(uuid, id.requiredItemIds())) {
                mask |= id.bit();
            }
        }
        return mask;
    }

    private static void releaseEnvironmentLocks(MinecraftServer server) {
        boolean changed = false;
        if (PlayerUnlockStore.isEnvTimeLocked()) {
            server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, server);
            PlayerUnlockStore.setEnvTimeLocked(false);
            changed = true;
        }
        if (PlayerUnlockStore.isEnvWeatherLocked()) {
            server.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(true, server);
            PlayerUnlockStore.setEnvWeatherLocked(false);
            changed = true;
        }
        if (changed) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                refreshPlayerState(server, player, true);
            }
        }
    }

    public static ServerConfig.ReloadResult reloadConfig(MinecraftServer server) {
        ServerConfig.ReloadResult result = ServerConfig.reload();
        if (result.success()) {
            ChunkBlockManager.syncConfig(server);
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                evaluateUnlocks(server, player, true);
                refreshPlayerState(server, player, true);
            }
        }
        return result;
    }

    public static ServerConfig.ReloadResult resetPhaseConfigToDefaults(MinecraftServer server) {
        ServerConfig.ReloadResult result = ServerConfig.resetPhasesToDefaults();
        if (result.success()) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                evaluateUnlocks(server, player, true);
                refreshPlayerState(server, player, true);
            }
        }
        return result;
    }

    public static void resetPlayerUnlocks(MinecraftServer server, ServerPlayer player) {
        PlayerUnlockStore.resetPlayer(server, player);
        refreshPlayerState(server, player, true);
        if (!isTweakActive(player, TweakId.ENVIRONMENT_CONTROL)) {
            releaseEnvironmentLocks(server);
        }
    }

    public static void unlockAllForPlayer(MinecraftServer server, ServerPlayer player) {
        UUID uuid = player.getUUID();
        PlayerUnlockStore.clearSuppressions(uuid);
        PlayerUnlockStore.recordPhaseReached(uuid, TweakUnlockTier.MAX_PHASE);
        PlayerUnlockStore.grantUnlocks(uuid, TweakId.allMask());
        refreshPlayerState(server, player, true);
    }

    public static void unlockPhaseForPlayer(MinecraftServer server, ServerPlayer player, TweakUnlockTier tier) {
        if (!tier.requiresUnlock()) {
            return;
        }
        UUID uuid = player.getUUID();
        PlayerUnlockStore.clearSuppressions(uuid);
        PlayerUnlockStore.recordPhaseReached(uuid, tier.phaseNumber());
        PlayerUnlockStore.grantUnlocks(uuid, ServerConfig.getMaskUpToPhase(tier.phaseNumber()));
        refreshPlayerState(server, player, true);
    }

    public static void unlockTweakForPlayer(MinecraftServer server, ServerPlayer player, TweakId id) {
        PlayerUnlockStore.grantUnlocks(player.getUUID(), id.bit());
        refreshPlayerState(server, player, true);
    }

    public static void recheckUnlocksForPlayer(MinecraftServer server, ServerPlayer player) {
        PlayerUnlockStore.clearSuppressions(player.getUUID());
        evaluateUnlocks(server, player, true);
        refreshPlayerState(server, player, true);
    }

    public static long getCurrentEffectiveUnlockedMask(MinecraftServer server, ServerPlayer player) {
        return getEffectiveUnlockedMask(server, player);
    }

    private static void refreshPlayerState(MinecraftServer server, ServerPlayer player, boolean forceSync) {
        UUID uuid = player.getUUID();
        PlayerTweakData data = PLAYER_DATA.computeIfAbsent(uuid, ignored -> new PlayerTweakData());
        long allowedMask = ServerConfig.getAllowedMask(server, player);
        long unlockedMask = getEffectiveUnlockedMask(server, player);
        long usableMask = allowedMask & unlockedMask;
        Long previousAllowed = LAST_ALLOWED_MASK.put(uuid, allowedMask);
        Long previousUnlocked = LAST_UNLOCKED_MASK.put(uuid, unlockedMask);
        if (forceSync || previousAllowed == null || previousAllowed != allowedMask
                || previousUnlocked == null || previousUnlocked != unlockedMask) {
            data.filterByAllowedMask(usableMask);
            applyPersistentEffects(player, data, usableMask);
            syncToPlayer(server, player, allowedMask, unlockedMask, data);
        }
    }

    public static boolean isGodModeActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.GOD_MODE);
    }

    public static boolean isNoFallActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.NO_FALL);
    }

    public static boolean isFallDamageProtected(ServerPlayer player) {
        if (isNoFallActive(player)) {
            return true;
        }
        UUID uuid = player.getUUID();
        Long graceUntil = FLIGHT_FALL_GRACE_UNTIL.get(uuid);
        if (graceUntil == null) {
            return false;
        }
        long now = player.serverLevel().getGameTime();
        if (now <= graceUntil) {
            return true;
        }
        FLIGHT_FALL_GRACE_UNTIL.remove(uuid, graceUntil);
        return false;
    }

    public static boolean isFastChargeActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.FAST_CHARGE);
    }

    public static boolean isNoKnockbackActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.NO_KNOCKBACK);
    }

    public static boolean isUnbreakableActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.UNBREAKABLE);
    }

    public static boolean isGrowthBoostActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.GROWTH_BOOST);
    }

    public static boolean isXpBoostActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.XP_BOOST);
    }

    public static boolean isDropBoostActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.DROP_BOOST);
    }

    public static boolean isMobStealthActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.MOB_STEALTH);
    }

    public static boolean isKeepInventoryActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.KEEP_INVENTORY);
    }

    public static boolean isRightClickHarvestActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.RIGHT_CLICK_HARVEST);
    }

    public static boolean isAutoSmeltActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.AUTO_SMELT);
    }

    public static boolean isAutoRefillActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.AUTO_REFILL);
    }

    public static boolean isSmeltingBoostActive(ServerPlayer player) {
        return isTweakActive(player, TweakId.SMELTING_BOOST);
    }

    public static int getNearbySmeltingBoostMultiplier(ServerLevel level, BlockPos pos) {
        int maxMultiplier = 1;
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator() || !isSmeltingBoostActive(player)) {
                continue;
            }
            if (player.distanceToSqr(cx, cy, cz) <= 256.0) {
                int mult = (int) Math.round(getTweakValue(player, TweakId.SMELTING_BOOST));
                if (mult > maxMultiplier) {
                    maxMultiplier = mult;
                }
            }
        }
        return Math.clamp(maxMultiplier, 1, 10);
    }

    public static boolean isTweakActive(ServerPlayer player, TweakId id) {
        PlayerTweakData data = PLAYER_DATA.get(player.getUUID());
        if (data == null || !data.isEnabled(id)) {
            return false;
        }
        Long allowedMask = LAST_ALLOWED_MASK.get(player.getUUID());
        Long unlockedMask = LAST_UNLOCKED_MASK.get(player.getUUID());
        return allowedMask != null && unlockedMask != null
                && ((allowedMask & unlockedMask) & id.bit()) != 0L;
    }

    public static double getTweakValue(ServerPlayer player, TweakId id) {
        PlayerTweakData data = PLAYER_DATA.get(player.getUUID());
        if (data == null) {
            return id.defaultValue();
        }
        return data.getValue(id);
    }

    private static boolean isEffective(PlayerTweakData data, long allowedMask, TweakId id) {
        return (allowedMask & id.bit()) != 0L && data.isEnabled(id);
    }

    private static void applyPersistentEffects(ServerPlayer player, PlayerTweakData data, long allowedMask) {
        applyFlightTick(player, data, allowedMask);

        if (isEffective(data, allowedMask, TweakId.SPEED_BOOST)) {
            double multiplier = data.getValue(TweakId.SPEED_BOOST);
            setModifier(player, Attributes.MOVEMENT_SPEED, MOD_SPEED, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        } else {
            removeModifier(player, Attributes.MOVEMENT_SPEED, MOD_SPEED);
        }

        if (isEffective(data, allowedMask, TweakId.NO_FALL)) {
            setModifier(player, Attributes.FALL_DAMAGE_MULTIPLIER, MOD_NO_FALL, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        } else {
            removeModifier(player, Attributes.FALL_DAMAGE_MULTIPLIER, MOD_NO_FALL);
        }

        if (isEffective(data, allowedMask, TweakId.STEP_ASSIST)) {
            double targetHeight = data.getValue(TweakId.STEP_ASSIST);
            setModifier(player, Attributes.STEP_HEIGHT, MOD_STEP_ASSIST, Math.max(0.0, targetHeight - DEFAULT_STEP_HEIGHT), AttributeModifier.Operation.ADD_VALUE);
        } else {
            removeModifier(player, Attributes.STEP_HEIGHT, MOD_STEP_ASSIST);
        }

        if (isEffective(data, allowedMask, TweakId.EXTENDED_REACH)) {
            double bonus = data.getValue(TweakId.EXTENDED_REACH);
            setModifier(player, Attributes.BLOCK_INTERACTION_RANGE, MOD_REACH_BLOCK, bonus, AttributeModifier.Operation.ADD_VALUE);
            setModifier(player, Attributes.ENTITY_INTERACTION_RANGE, MOD_REACH_ENTITY, bonus, AttributeModifier.Operation.ADD_VALUE);
        } else {
            removeModifier(player, Attributes.BLOCK_INTERACTION_RANGE, MOD_REACH_BLOCK);
            removeModifier(player, Attributes.ENTITY_INTERACTION_RANGE, MOD_REACH_ENTITY);
        }

        if (isEffective(data, allowedMask, TweakId.FAST_BREAK)) {
            double multiplier = data.getValue(TweakId.FAST_BREAK);
            setModifier(player, Attributes.BLOCK_BREAK_SPEED, MOD_FAST_BREAK, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        } else {
            removeModifier(player, Attributes.BLOCK_BREAK_SPEED, MOD_FAST_BREAK);
        }

        if (isEffective(data, allowedMask, TweakId.ATTACK_DAMAGE)) {
            double multiplier = data.getValue(TweakId.ATTACK_DAMAGE);
            setModifier(player, Attributes.ATTACK_DAMAGE, MOD_ATTACK_DAMAGE, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        } else {
            removeModifier(player, Attributes.ATTACK_DAMAGE, MOD_ATTACK_DAMAGE);
        }

        if (isEffective(data, allowedMask, TweakId.ATTACK_SPEED)) {
            double multiplier = data.getValue(TweakId.ATTACK_SPEED);
            setModifier(player, Attributes.ATTACK_SPEED, MOD_ATTACK_SPEED, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        } else {
            removeModifier(player, Attributes.ATTACK_SPEED, MOD_ATTACK_SPEED);
        }

        if (isEffective(data, allowedMask, TweakId.NO_KNOCKBACK)) {
            setModifier(player, Attributes.KNOCKBACK_RESISTANCE, MOD_NO_KNOCKBACK, 1.0, AttributeModifier.Operation.ADD_VALUE);
            setModifier(player, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, MOD_NO_EXPLOSION_KNOCKBACK, 1.0, AttributeModifier.Operation.ADD_VALUE);
        } else {
            removeModifier(player, Attributes.KNOCKBACK_RESISTANCE, MOD_NO_KNOCKBACK);
            removeModifier(player, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, MOD_NO_EXPLOSION_KNOCKBACK);
        }

        if (isEffective(data, allowedMask, TweakId.MOB_STEALTH)) {
            if (ACTIVE_MOB_STEALTH.add(player.getUUID())) {
                clearMobTargetsFor(player);
            }
        } else {
            ACTIVE_MOB_STEALTH.remove(player.getUUID());
        }
    }

    private static void clearMobTargetsFor(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        AABB box = player.getBoundingBox().inflate(64.0);
        UUID playerUuid = player.getUUID();
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, box, mob -> mob.isAlive());
        for (Mob mob : mobs) {
            if (mob.getTarget() == player) {
                mob.setTarget(null);
            }
            if (mob.getLastHurtByMob() == player) {
                mob.setLastHurtByMob(null);
            }
            if (mob instanceof NeutralMob neutral && playerUuid.equals(neutral.getPersistentAngerTarget())) {
                neutral.stopBeingAngry();
            }
            var brain = mob.getBrain();
            if (brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                    && brain.getMemory(MemoryModuleType.ATTACK_TARGET).map(e -> e == player).orElse(false)) {
                brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            }
            if (brain.hasMemoryValue(MemoryModuleType.ANGRY_AT)
                    && brain.getMemory(MemoryModuleType.ANGRY_AT).map(playerUuid::equals).orElse(false)) {
                brain.eraseMemory(MemoryModuleType.ANGRY_AT);
            }
        }
    }

    private static void applyFlightTick(ServerPlayer player, PlayerTweakData data, long allowedMask) {
        UUID uuid = player.getUUID();
        Abilities abilities = player.getAbilities();
        if (player.isSpectator()) {
            GRANTED_FLIGHT.remove(uuid);
            if (MODIFIED_FLYING_SPEED.remove(uuid)) {
                abilities.setFlyingSpeed(DEFAULT_FLYING_SPEED);
                player.onUpdateAbilities();
            }
            return;
        }
        if (player.isCreative()) {
            GRANTED_FLIGHT.remove(uuid);
            if (isEffective(data, allowedMask, TweakId.FLIGHT)) {
                float targetSpeed = (float) data.getValue(TweakId.FLIGHT);
                MODIFIED_FLYING_SPEED.add(uuid);
                if (Math.abs(abilities.getFlyingSpeed() - targetSpeed) > 0.0005F) {
                    abilities.setFlyingSpeed(targetSpeed);
                    player.onUpdateAbilities();
                }
            } else if (MODIFIED_FLYING_SPEED.remove(uuid)) {
                abilities.setFlyingSpeed(DEFAULT_FLYING_SPEED);
                player.onUpdateAbilities();
            }
            return;
        }
        if (isEffective(data, allowedMask, TweakId.FLIGHT)) {
            float targetSpeed = (float) data.getValue(TweakId.FLIGHT);
            boolean changed = false;
            if (!abilities.mayfly) {
                abilities.mayfly = true;
                changed = true;
            }
            if (Math.abs(abilities.getFlyingSpeed() - targetSpeed) > 0.0005F) {
                abilities.setFlyingSpeed(targetSpeed);
                changed = true;
            }
            GRANTED_FLIGHT.add(uuid);
            MODIFIED_FLYING_SPEED.add(uuid);
            FLIGHT_FALL_GRACE_UNTIL.remove(uuid);
            if (changed) {
                player.onUpdateAbilities();
            }
        } else {
            revokeGrantedFlight(player);
        }
    }

    private static void revokeGrantedFlight(ServerPlayer player) {
        UUID uuid = player.getUUID();
        boolean hadGranted = GRANTED_FLIGHT.remove(uuid);
        boolean hadSpeed = MODIFIED_FLYING_SPEED.remove(uuid);
        if (!hadGranted && !hadSpeed) {
            return;
        }
        Abilities abilities = player.getAbilities();
        if (player.isCreative() || player.isSpectator()) {
            if (hadSpeed) {
                abilities.setFlyingSpeed(DEFAULT_FLYING_SPEED);
                player.onUpdateAbilities();
            }
            return;
        }
        if (hadGranted) {
            abilities.mayfly = false;
            abilities.flying = false;
            abilities.setFlyingSpeed(DEFAULT_FLYING_SPEED);
            player.resetFallDistance();
            FLIGHT_FALL_GRACE_UNTIL.put(uuid, player.serverLevel().getGameTime() + FLIGHT_FALL_GRACE_TICKS);
            player.onUpdateAbilities();
        } else if (hadSpeed) {
            abilities.setFlyingSpeed(DEFAULT_FLYING_SPEED);
            player.onUpdateAbilities();
        }
    }

    private static void applyGrowthBoost(ServerLevel level, List<ServerPlayer> activePlayers) {
        Map<Long, Integer> sectionMultipliers = new HashMap<>();
        int minSectionY = level.getMinSection();
        int maxSectionY = level.getMaxSection();

        for (ServerPlayer player : activePlayers) {
            int multiplier = Math.clamp((int) Math.round(getTweakValue(player, TweakId.GROWTH_BOOST)), 2, 10);
            BlockPos pPos = player.blockPosition();
            int minChunkX = SectionPos.blockToSectionCoord(pPos.getX() - GROWTH_BOOST_RADIUS);
            int maxChunkX = SectionPos.blockToSectionCoord(pPos.getX() + GROWTH_BOOST_RADIUS);
            int minChunkZ = SectionPos.blockToSectionCoord(pPos.getZ() - GROWTH_BOOST_RADIUS);
            int maxChunkZ = SectionPos.blockToSectionCoord(pPos.getZ() + GROWTH_BOOST_RADIUS);
            int minSecY = Math.max(minSectionY, SectionPos.blockToSectionCoord(pPos.getY() - GROWTH_BOOST_RADIUS));
            int maxSecY = Math.min(maxSectionY - 1, SectionPos.blockToSectionCoord(pPos.getY() + GROWTH_BOOST_RADIUS));

            for (int cx = minChunkX; cx <= maxChunkX; cx++) {
                for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                    LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                    if (chunk == null) {
                        continue;
                    }
                    LevelChunkSection[] sections = chunk.getSections();
                    for (int sy = minSecY; sy <= maxSecY; sy++) {
                        int idx = level.getSectionIndexFromSectionY(sy);
                        if (idx < 0 || idx >= sections.length) {
                            continue;
                        }
                        LevelChunkSection section = sections[idx];
                        if (section == null || !section.isRandomlyTickingBlocks()) {
                            continue;
                        }
                        long key = SectionPos.asLong(cx, sy, cz);
                        sectionMultipliers.merge(key, multiplier, Math::max);
                    }
                }
            }
        }

        if (sectionMultipliers.isEmpty()) {
            return;
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Map.Entry<Long, Integer> entry : sectionMultipliers.entrySet()) {
            long secLong = entry.getKey();
            int cx = SectionPos.x(secLong);
            int sy = SectionPos.y(secLong);
            int cz = SectionPos.z(secLong);
            LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk == null) {
                continue;
            }
            int idx = level.getSectionIndexFromSectionY(sy);
            LevelChunkSection section = chunk.getSection(idx);
            if (section == null || !section.isRandomlyTickingBlocks()) {
                continue;
            }
            int baseX = SectionPos.sectionToBlockCoord(cx);
            int baseY = SectionPos.sectionToBlockCoord(sy);
            int baseZ = SectionPos.sectionToBlockCoord(cz);
            int samples = 6 * entry.getValue();

            for (int i = 0; i < samples; i++) {
                int lx = level.random.nextInt(16);
                int ly = level.random.nextInt(16);
                int lz = level.random.nextInt(16);
                BlockState state = section.getBlockState(lx, ly, lz);
                if (!state.isRandomlyTicking() || !isBoostablePlant(state)) {
                    continue;
                }
                int wx = baseX + lx;
                int wy = baseY + ly;
                int wz = baseZ + lz;
                if (!isWithinAnyPlayerRadius(activePlayers, wx, wy, wz, GROWTH_BOOST_RADIUS)) {
                    continue;
                }
                cursor.set(wx, wy, wz);
                state.randomTick(level, cursor.immutable(), level.random);
            }
        }
    }

    private static boolean isWithinAnyPlayerRadius(List<ServerPlayer> players, int x, int y, int z, int radius) {
        int rSq = radius * radius;
        for (ServerPlayer player : players) {
            BlockPos p = player.blockPosition();
            int dx = x - p.getX();
            int dy = y - p.getY();
            int dz = z - p.getZ();
            if (dx * dx + dy * dy + dz * dz <= rSq) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBoostablePlant(BlockState state) {
        Block block = state.getBlock();
        return block instanceof CropBlock
                || block instanceof SaplingBlock
                || block instanceof SugarCaneBlock
                || block instanceof NetherWartBlock
                || block instanceof CactusBlock
                || block instanceof StemBlock
                || block instanceof SweetBerryBushBlock
                || block instanceof CocoaBlock
                || block instanceof BambooStalkBlock
                || block instanceof BambooSaplingBlock
                || block instanceof GrowingPlantHeadBlock
                || block instanceof PitcherCropBlock
                || block instanceof ChorusFlowerBlock;
    }

    private static void applyItemMagnet(ServerPlayer player, double radius) {
        ServerLevel level = player.serverLevel();
        AABB box = player.getBoundingBox().inflate(radius);
        Vec3 target = new Vec3(player.getX(), player.getY() + player.getBbHeight() * 0.5, player.getZ());

        Inventory inv = player.getInventory();
        boolean hasFreeSlot = inv.getFreeSlot() != -1;
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box, item -> !item.isRemoved() && !item.hasPickUpDelay());
        for (ItemEntity item : items) {
            if (hasFreeSlot || inv.getSlotWithRemainingSpace(item.getItem()) != -1) {
                pullEntityToward(item, target);
            }
        }

        List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, box, orb -> !orb.isRemoved());
        for (ExperienceOrb orb : orbs) {
            pullEntityToward(orb, target);
        }
    }

    private static void pullEntityToward(net.minecraft.world.entity.Entity entity, Vec3 target) {
        Vec3 diff = target.subtract(entity.position());
        double distSq = diff.lengthSqr();
        if (distSq < 0.001) {
            return;
        }
        if (distSq < 2.25) {
            entity.setDeltaMovement(diff.scale(0.55));
        } else {
            Vec3 pull = diff.normalize().scale(0.65);
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5).add(pull.scale(0.5)));
        }
        entity.hasImpulse = true;
    }

    private static void setModifier(
            ServerPlayer player,
            Holder<Attribute> attribute,
            ResourceLocation modifierId,
            double amount,
            AttributeModifier.Operation operation
    ) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(modifierId);
        if (existing != null && existing.operation() == operation && Math.abs(existing.amount() - amount) < 1e-6) {
            return;
        }
        instance.addOrUpdateTransientModifier(new AttributeModifier(modifierId, amount, operation));
    }

    private static void removeModifier(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation modifierId) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null && instance.hasModifier(modifierId)) {
            instance.removeModifier(modifierId);
        }
    }

    private static void removeAllModifiers(ServerPlayer player) {
        removeModifier(player, Attributes.MOVEMENT_SPEED, MOD_SPEED);
        removeModifier(player, Attributes.FALL_DAMAGE_MULTIPLIER, MOD_NO_FALL);
        removeModifier(player, Attributes.STEP_HEIGHT, MOD_STEP_ASSIST);
        removeModifier(player, Attributes.BLOCK_INTERACTION_RANGE, MOD_REACH_BLOCK);
        removeModifier(player, Attributes.ENTITY_INTERACTION_RANGE, MOD_REACH_ENTITY);
        removeModifier(player, Attributes.BLOCK_BREAK_SPEED, MOD_FAST_BREAK);
        removeModifier(player, Attributes.ATTACK_DAMAGE, MOD_ATTACK_DAMAGE);
        removeModifier(player, Attributes.ATTACK_SPEED, MOD_ATTACK_SPEED);
        removeModifier(player, Attributes.KNOCKBACK_RESISTANCE, MOD_NO_KNOCKBACK);
        removeModifier(player, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, MOD_NO_EXPLOSION_KNOCKBACK);
    }

    private static void syncToPlayer(MinecraftServer server, ServerPlayer player, long allowedMask, long unlockedMask, PlayerTweakData data) {
        ServerLevel overworld = server.overworld();
        int weatherState = overworld != null ? (overworld.isThundering() ? 2 : (overworld.isRaining() ? 1 : 0)) : 0;
        int highestPhase = player.isCreative() || !ServerConfig.isRequireUnlockInSurvival()
                ? TweakUnlockTier.MAX_PHASE
                : PlayerUnlockStore.getHighestPhase(player.getUUID());
        HyperTweaksPayloads.S2CPermissionSyncPayload payload = new HyperTweaksPayloads.S2CPermissionSyncPayload(
                allowedMask != 0L,
                server.isSingleplayer(),
                ServerConfig.isStrictSingleplayer(server),
                allowedMask,
                unlockedMask,
                data.toMask(),
                highestPhase,
                getMissingItemMask(player),
                PlayerUnlockStore.isEnvTimeLocked(),
                PlayerUnlockStore.isEnvWeatherLocked(),
                weatherState,
                data.toValueMap(),
                ServerConfig.getTweakPhaseMap(),
                ServerConfig.getPhaseRequirementSyncMap()
        );
        Services.PLATFORM.sendToPlayer(player, payload);
    }
}
