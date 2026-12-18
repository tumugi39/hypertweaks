package com.tumugi.server;

import com.mojang.brigadier.CommandDispatcher;
import com.tumugi.config.ServerConfig;
import com.tumugi.tweak.TweakId;
import com.tumugi.tweak.TweakUnlockTier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class HyperTweaksCommands {

    private static final String[] TWEAK_IDS = Arrays.stream(TweakId.values())
            .map(TweakId::id)
            .toArray(String[]::new);

    private HyperTweaksCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("hypertweaks")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("reload")
                                .executes(ctx -> executeReload(ctx.getSource())))
                        .then(Commands.literal("phase")
                                .then(Commands.literal("list")
                                        .executes(ctx -> executePhaseList(ctx.getSource())))
                                .then(Commands.literal("reset")
                                        .executes(ctx -> executePhaseReset(ctx.getSource()))))
                        .then(Commands.literal("status")
                                .executes(ctx -> executeStatus(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> executeStatus(
                                                ctx.getSource(),
                                                EntityArgument.getPlayer(ctx, "player")
                                        ))))
                        .then(Commands.literal("reset")
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> executeReset(
                                                ctx.getSource(),
                                                EntityArgument.getPlayers(ctx, "targets")
                                        ))))
                        .then(Commands.literal("unlock")
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .then(Commands.literal("all")
                                                .executes(ctx -> executeUnlockAll(
                                                        ctx.getSource(),
                                                        EntityArgument.getPlayers(ctx, "targets")
                                                )))
                                        .then(Commands.literal("phase")
                                                .then(Commands.argument("phase", IntegerArgument.integer(1, TweakUnlockTier.MAX_PHASE))
                                                        .executes(ctx -> executeUnlockPhase(
                                                                ctx.getSource(),
                                                                EntityArgument.getPlayers(ctx, "targets"),
                                                                IntegerArgument.getInteger(ctx, "phase")
                                                        ))))
                                        .then(Commands.literal("tweak")
                                                .then(Commands.argument("tweak_id", StringArgument.word())
                                                        .suggests(SuggestLiteralString.suggestLiteral(TWEAK_IDS))
                                                        .executes(ctx -> executeUnlockTweak(
                                                                ctx.getSource(),
                                                                EntityArgument.getPlayers(ctx, "targets"),
                                                                StringArgument.getString(ctx, "tweak_id")
                                                        ))))
                                        .then(Commands.literal("recheck")
                                                .executes(ctx -> executeUnlockRecheck(
                                                        ctx.getSource(),
                                                        EntityArgument.getPlayers(ctx, "targets")
                                                )))))
        );
    }

    private static int executeReload(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        ServerConfig.ReloadResult result = ServerTweakManager.reloadConfig(server);
        if (!result.success()) {
            String err = result.errorMessage() != null ? result.errorMessage() : "Unknown error";
            source.sendFailure(Component.translatable("hypertweaks.command.reload.failure", err));
            return 0;
        }
        int playerCount = server.getPlayerList().getPlayers().size();
        source.sendSuccess(
                () -> Component.translatable("hypertweaks.command.reload.success", playerCount)
                        .withStyle(ChatFormatting.GREEN),
                true
        );
        return 1;
    }

    private static int executePhaseReset(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        ServerConfig.ReloadResult result = ServerTweakManager.resetPhaseConfigToDefaults(server);
        if (!result.success()) {
            String err = result.errorMessage() != null ? result.errorMessage() : "Unknown error";
            source.sendFailure(Component.translatable("hypertweaks.command.phase.reset.failure", err));
            return 0;
        }
        int playerCount = server.getPlayerList().getPlayers().size();
        source.sendSuccess(
                () -> Component.translatable("hypertweaks.command.phase.reset.success", playerCount)
                        .withStyle(ChatFormatting.GREEN),
                true
        );
        return 1;
    }

    private static int executePhaseList(CommandSourceStack source) {
        source.sendSuccess(
                () -> Component.translatable("hypertweaks.command.phase.list.header")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                false
        );

        boolean progressionEnabled = ServerConfig.isRequireUnlockInSurvival();
        Component progressionState = Component.translatable(
                progressionEnabled
                        ? "hypertweaks.command.phase.list.enabled"
                        : "hypertweaks.command.phase.list.disabled"
        ).withStyle(progressionEnabled ? ChatFormatting.GREEN : ChatFormatting.GRAY);
        source.sendSuccess(
                () -> Component.translatable("hypertweaks.command.phase.list.progression", progressionState),
                false
        );

        Component emptyMarker = Component.translatable("hypertweaks.command.status.empty")
                .withStyle(ChatFormatting.GRAY);

        for (TweakUnlockTier tier : TweakUnlockTier.values()) {
            Component headerLine;
            if (!tier.requiresUnlock()) {
                headerLine = Component.translatable("hypertweaks.command.phase.list.phase_0")
                        .withStyle(ChatFormatting.GOLD);
            } else {
                headerLine = formatPhaseRequirement(tier, ServerConfig.getPhaseCondition(tier))
                        .copy()
                        .withStyle(ChatFormatting.GOLD);
            }
            source.sendSuccess(() -> headerLine, false);

            MutableComponent tweakNames = Component.empty();
            int count = 0;
            for (TweakId id : TweakId.values()) {
                if (ServerConfig.getTweakPhase(id) != tier.phaseNumber()) {
                    continue;
                }
                if (count > 0) {
                    tweakNames.append(", ");
                }
                MutableComponent entry = id.displayName().copy();
                if (ServerConfig.isTweakDisabled(id)) {
                    entry.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.STRIKETHROUGH);
                } else {
                    entry.withStyle(ChatFormatting.WHITE);
                }
                tweakNames.append(entry);
                count++;
            }

            final int finalCount = count;
            source.sendSuccess(
                    () -> Component.translatable(
                            "hypertweaks.command.phase.list.tweaks",
                            finalCount,
                            finalCount > 0 ? tweakNames : emptyMarker
                    ),
                    false
            );
        }
        return 1;
    }

    private static Component formatPhaseRequirement(TweakUnlockTier tier, ServerConfig.PhaseCondition condition) {
        if (condition.description != null && !condition.description.isBlank()) {
            return Component.translatable(
                    "hypertweaks.unlock.custom",
                    tier.phaseLabel(),
                    Component.literal(condition.description.trim())
            );
        }
        if (condition.matchesDefault(tier)) {
            return tier.requirementText();
        }
        List<Component> parts = new ArrayList<>();
        for (String itemStr : condition.items) {
            Identifier itemId = Identifier.tryParse(itemStr);
            if (itemId != null) {
                var itemOpt = BuiltInRegistries.ITEM.getOptional(itemId);
                if (itemOpt.isPresent()) {
                    var item = itemOpt.get();
                    parts.add(item.getName(item.getDefaultInstance()));
                    continue;
                }
            }
            parts.add(Component.literal(itemStr));
        }
        for (String tagStr : condition.itemTags) {
            String normalized = tagStr.startsWith("#") ? tagStr : "#" + tagStr;
            parts.add(Component.literal(normalized));
        }
        for (String advStr : condition.advancements) {
            parts.add(Component.literal(advStr));
        }
        if (condition.requireEndReturn) {
            parts.add(Component.translatable("hypertweaks.unlock.condition.end_return"));
        }
        if (parts.isEmpty()) {
            return Component.translatable("hypertweaks.unlock.custom_admin", tier.phaseLabel());
        }
        MutableComponent joined = Component.empty();
        Component separator = Component.translatable("hypertweaks.unlock.condition.separator");
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                joined.append(separator);
            }
            joined.append(parts.get(i));
        }
        return Component.translatable("hypertweaks.unlock.custom", tier.phaseLabel(), joined);
    }

    private static int executeStatus(CommandSourceStack source, ServerPlayer target) {
        MinecraftServer server = source.getServer();
        boolean canUse = ServerConfig.canUseTweaks(server, target);
        long allowedMask = ServerConfig.getAllowedMask(server, target);
        long unlockedMask = ServerTweakManager.getCurrentEffectiveUnlockedMask(server, target);
        int highestPhase = PlayerUnlockStore.getHighestPhase(target.getUUID());
        boolean survivalUnlockRequired = ServerConfig.isRequireUnlockInSurvival();
        boolean creativeBypass = target.isCreative();

        source.sendSuccess(
                () -> Component.translatable("hypertweaks.command.status.header", target.getDisplayName())
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                false
        );

        Component permComponent = Component.translatable(
                canUse ? "hypertweaks.command.status.allowed" : "hypertweaks.command.status.denied"
        ).withStyle(canUse ? ChatFormatting.GREEN : ChatFormatting.RED);

        Component modeComponent;
        if (!survivalUnlockRequired) {
            modeComponent = Component.translatable("hypertweaks.command.status.mode.progression_disabled")
                    .withStyle(ChatFormatting.GRAY);
        } else if (creativeBypass) {
            modeComponent = Component.translatable("hypertweaks.command.status.mode.creative_bypass")
                    .withStyle(ChatFormatting.YELLOW);
        } else {
            modeComponent = Component.translatable("hypertweaks.command.status.mode.survival_progression")
                    .withStyle(ChatFormatting.GOLD);
        }

        source.sendSuccess(
                () -> Component.translatable("hypertweaks.command.status.permission", permComponent, modeComponent),
                false
        );

        Component phaseText = highestPhase > 0
                ? TweakUnlockTier.byPhaseNumberClamped(highestPhase).phaseLabel()
                : Component.translatable("hypertweaks.command.status.phase_none");
        source.sendSuccess(
                () -> Component.translatable("hypertweaks.command.status.highest_phase", phaseText),
                false
        );

        MutableComponent unlockedNames = Component.empty();
        MutableComponent lockedNames = Component.empty();
        int unlockedCount = 0;
        int lockedCount = 0;
        for (TweakId id : TweakId.values()) {
            boolean isUnlocked = (unlockedMask & id.bit()) != 0L;
            boolean isAllowed = (allowedMask & id.bit()) != 0L;
            if (isUnlocked) {
                if (unlockedCount > 0) {
                    unlockedNames.append(", ");
                }
                MutableComponent entry = id.displayName().copy();
                if (!isAllowed) {
                    entry.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.STRIKETHROUGH);
                } else {
                    entry.withStyle(ChatFormatting.GREEN);
                }
                unlockedNames.append(entry);
                unlockedCount++;
            } else {
                if (lockedCount > 0) {
                    lockedNames.append(", ");
                }
                TweakUnlockTier tier = ServerConfig.getTweakTier(id);
                MutableComponent entry = id.displayName().copy().withStyle(ChatFormatting.GOLD);
                if (tier.requiresUnlock()) {
                    entry.append(Component.literal(" (").withStyle(ChatFormatting.GRAY))
                            .append(tier.phaseLabel().copy().withStyle(ChatFormatting.GRAY))
                            .append(Component.literal(")").withStyle(ChatFormatting.GRAY));
                }
                lockedNames.append(entry);
                lockedCount++;
            }
        }

        final int finalUnlockedCount = unlockedCount;
        final int finalLockedCount = lockedCount;
        Component emptyMarker = Component.translatable("hypertweaks.command.status.empty").withStyle(ChatFormatting.GRAY);
        source.sendSuccess(
                () -> Component.translatable(
                        "hypertweaks.command.status.unlocked_list",
                        finalUnlockedCount,
                        finalUnlockedCount > 0 ? unlockedNames : emptyMarker
                ),
                false
        );
        source.sendSuccess(
                () -> Component.translatable(
                        "hypertweaks.command.status.locked_list",
                        finalLockedCount,
                        finalLockedCount > 0 ? lockedNames : emptyMarker
                ),
                false
        );
        return 1;
    }

    private static int executeReset(CommandSourceStack source, Collection<ServerPlayer> targets) {
        MinecraftServer server = source.getServer();
        for (ServerPlayer player : targets) {
            ServerTweakManager.resetPlayerUnlocks(server, player);
        }
        if (targets.size() == 1) {
            ServerPlayer single = targets.iterator().next();
            source.sendSuccess(
                    () -> Component.translatable("hypertweaks.command.reset.success_single", single.getDisplayName())
                            .withStyle(ChatFormatting.GOLD),
                    true
            );
        } else {
            source.sendSuccess(
                    () -> Component.translatable("hypertweaks.command.reset.success_multiple", targets.size())
                            .withStyle(ChatFormatting.GOLD),
                    true
            );
        }
        return targets.size();
    }

    private static int executeUnlockAll(CommandSourceStack source, Collection<ServerPlayer> targets) {
        MinecraftServer server = source.getServer();
        for (ServerPlayer player : targets) {
            ServerTweakManager.unlockAllForPlayer(server, player);
        }
        if (targets.size() == 1) {
            ServerPlayer single = targets.iterator().next();
            source.sendSuccess(
                    () -> Component.translatable("hypertweaks.command.unlock.all.single", single.getDisplayName())
                            .withStyle(ChatFormatting.GREEN),
                    true
            );
        } else {
            source.sendSuccess(
                    () -> Component.translatable("hypertweaks.command.unlock.all.multiple", targets.size())
                            .withStyle(ChatFormatting.GREEN),
                    true
            );
        }
        return targets.size();
    }

    private static int executeUnlockPhase(CommandSourceStack source, Collection<ServerPlayer> targets, int phaseNumber) {
        TweakUnlockTier tier = TweakUnlockTier.byPhaseNumberClamped(phaseNumber);
        MinecraftServer server = source.getServer();
        for (ServerPlayer player : targets) {
            ServerTweakManager.unlockPhaseForPlayer(server, player, tier);
        }
        if (targets.size() == 1) {
            ServerPlayer single = targets.iterator().next();
            source.sendSuccess(
                    () -> Component.translatable(
                            "hypertweaks.command.unlock.phase.single",
                            tier.phaseLabel(),
                            single.getDisplayName()
                    ).withStyle(ChatFormatting.GREEN),
                    true
            );
        } else {
            source.sendSuccess(
                    () -> Component.translatable(
                            "hypertweaks.command.unlock.phase.multiple",
                            tier.phaseLabel(),
                            targets.size()
                    ).withStyle(ChatFormatting.GREEN),
                    true
            );
        }
        return targets.size();
    }

    private static int executeUnlockTweak(CommandSourceStack source, Collection<ServerPlayer> targets, String tweakIdStr) {
        TweakId id = TweakId.byId(tweakIdStr);
        if (id == null) {
            source.sendFailure(Component.translatable("hypertweaks.command.unknown_tweak", tweakIdStr));
            return 0;
        }
        MinecraftServer server = source.getServer();
        for (ServerPlayer player : targets) {
            ServerTweakManager.unlockTweakForPlayer(server, player, id);
        }
        if (targets.size() == 1) {
            ServerPlayer single = targets.iterator().next();
            source.sendSuccess(
                    () -> Component.translatable(
                            "hypertweaks.command.unlock.tweak.single",
                            id.displayName(),
                            single.getDisplayName()
                    ).withStyle(ChatFormatting.GREEN),
                    true
            );
        } else {
            source.sendSuccess(
                    () -> Component.translatable(
                            "hypertweaks.command.unlock.tweak.multiple",
                            id.displayName(),
                            targets.size()
                    ).withStyle(ChatFormatting.GREEN),
                    true
            );
        }
        return targets.size();
    }

    private static int executeUnlockRecheck(CommandSourceStack source, Collection<ServerPlayer> targets) {
        MinecraftServer server = source.getServer();
        for (ServerPlayer player : targets) {
            ServerTweakManager.recheckUnlocksForPlayer(server, player);
        }
        if (targets.size() == 1) {
            ServerPlayer single = targets.iterator().next();
            source.sendSuccess(
                    () -> Component.translatable("hypertweaks.command.unlock.recheck.single", single.getDisplayName())
                            .withStyle(ChatFormatting.GREEN),
                    true
            );
        } else {
            source.sendSuccess(
                    () -> Component.translatable("hypertweaks.command.unlock.recheck.multiple", targets.size())
                            .withStyle(ChatFormatting.GREEN),
                    true
            );
        }
        return targets.size();
    }
}
