package com.jounaid.speedrunrandom;

import java.util.Set;

/** Decides which items can be drawn as an objective. */
final class ObjectiveFilter {

    // Exact names on purpose: a partial match such as "LIGHT" would also
    // remove LIGHT_BLUE_WOOL, SHROOMLIGHT or LIGHTNING_ROD.
    private static final Set<String> UNOBTAINABLE = Set.of(
            // Creative and operator items
            "BARRIER", "COMMAND_BLOCK", "CHAIN_COMMAND_BLOCK", "REPEATING_COMMAND_BLOCK",
            "COMMAND_BLOCK_MINECART", "DEBUG_STICK", "JIGSAW", "KNOWLEDGE_BOOK", "LIGHT",
            "PETRIFIED_OAK_SLAB", "PLAYER_HEAD", "STRUCTURE_BLOCK", "STRUCTURE_VOID",
            "TEST_BLOCK", "TEST_INSTANCE_BLOCK", // 1.21.5+
            // Blocks that exist in survival but never drop as an item
            "BEDROCK", "BUDDING_AMETHYST", "CHORUS_PLANT", "DIRT_PATH", "END_PORTAL_FRAME",
            "FARMLAND", "FROGSPAWN", "REINFORCED_DEEPSLATE", "SPAWNER", "SUSPICIOUS_GRAVEL",
            "SUSPICIOUS_SAND", "TRIAL_SPAWNER", "VAULT",
            // No recipe without an experimental datapack before 1.21.2
            "BUNDLE");

    private ObjectiveFilter() {
    }

    static boolean isObtainable(String name) {
        return !name.startsWith("LEGACY_")
                && !name.startsWith("INFESTED_") // Drops the normal block, even with silk touch
                && !name.endsWith("_SPAWN_EGG")
                && !UNOBTAINABLE.contains(name);
    }
}
