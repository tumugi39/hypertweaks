package com.tumugi.client;

import com.tumugi.config.ClientConfig;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class XRayBlocks {

    public static final List<String> DEFAULT_BLOCK_IDS = List.of(
            "minecraft:coal_ore",
            "minecraft:deepslate_coal_ore",
            "minecraft:iron_ore",
            "minecraft:deepslate_iron_ore",
            "minecraft:copper_ore",
            "minecraft:deepslate_copper_ore",
            "minecraft:gold_ore",
            "minecraft:deepslate_gold_ore",
            "minecraft:redstone_ore",
            "minecraft:deepslate_redstone_ore",
            "minecraft:lapis_ore",
            "minecraft:deepslate_lapis_ore",
            "minecraft:diamond_ore",
            "minecraft:deepslate_diamond_ore",
            "minecraft:emerald_ore",
            "minecraft:deepslate_emerald_ore",
            "minecraft:nether_gold_ore",
            "minecraft:nether_quartz_ore",
            "minecraft:ancient_debris",
            "minecraft:raw_iron_block",
            "minecraft:raw_copper_block",
            "minecraft:raw_gold_block",
            "minecraft:spawner",
            "minecraft:trial_spawner",
            "minecraft:vault",
            "minecraft:chest",
            "minecraft:trapped_chest",
            "minecraft:ender_chest",
            "minecraft:barrel",
            "minecraft:end_portal_frame",
            "minecraft:lava"
    );

    private static volatile Set<Block> visibleBlocks = Collections.emptySet();

    private XRayBlocks() {
    }

    public static void reloadFromConfig() {
        Set<Block> resolved = new HashSet<>();
        for (String idStr : ClientConfig.getXrayBlocks()) {
            if (idStr == null || idStr.isBlank()) {
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(idStr.trim());
            if (id != null) {
                BuiltInRegistries.BLOCK.getOptional(id).ifPresent(resolved::add);
            }
        }
        visibleBlocks = Collections.unmodifiableSet(resolved);
    }

    public static boolean isVisible(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        return visibleBlocks.contains(state.getBlock());
    }

    public static int getHighlightColor(Block block) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        String path = key.getPath().toLowerCase(Locale.ROOT);
        if (path.contains("diamond")) {
            return 0xFF00F0FF;
        }
        if (path.contains("emerald")) {
            return 0xFF00FF66;
        }
        if (path.contains("gold")) {
            return 0xFFFFD700;
        }
        if (path.contains("iron")) {
            return 0xFFF2C9A0;
        }
        if (path.contains("copper")) {
            return 0xFFE67E22;
        }
        if (path.contains("redstone")) {
            return 0xFFFF3333;
        }
        if (path.contains("lapis")) {
            return 0xFF3B7BFF;
        }
        if (path.contains("coal")) {
            return 0xFF8892A0;
        }
        if (path.contains("ancient_debris") || path.contains("netherite")) {
            return 0xFFE040FB;
        }
        if (path.contains("quartz")) {
            return 0xFFFFFFFF;
        }
        if (path.contains("chest") || path.contains("barrel") || path.contains("shulker")) {
            return 0xFFFFA726;
        }
        if (path.contains("spawner") || path.contains("vault")) {
            return 0xFFFF2E93;
        }
        if (path.contains("lava")) {
            return 0xFFFF5722;
        }
        if (path.contains("end_portal")) {
            return 0xFF4ADE80;
        }
        return 0xFF67E8F9;
    }
}
