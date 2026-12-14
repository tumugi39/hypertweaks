package com.tumugi.client;

import com.tumugi.config.ClientConfig;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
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
            Identifier id = Identifier.tryParse(idStr.trim());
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
        if (state.is(BlockTags.ORES)) {
            return true;
        }
        return visibleBlocks.contains(state.getBlock());
    }
}
