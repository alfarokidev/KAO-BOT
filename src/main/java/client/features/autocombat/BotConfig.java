package client.features.autocombat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Central configuration for skills, potions, and other game cooldowns.
 * Reusable by all features (combat, AI, consumables).
 */
public final class BotConfig {

    // --- Skill cooldowns (ms) ---
    private static final Map<Integer, Long> SKILL_COOLDOWNS;

    // --- Potion cooldowns (ms) ---
    private static final Map<Integer, Long> POTION_COOLDOWNS;

    // Potion IDs
    public static final int HP_POTION_SMALL = 1;
    public static final int HP_POTION_MEDIUM = 2;
    public static final int HP_POTION_LARGE = 3;
    public static final int MP_POTION_SMALL = 4;
    public static final int MP_POTION_MEDIUM = 5;
    public static final int MP_POTION_LARGE = 6;

    static {
        // Skills
        Map<Integer, Long> skills = new HashMap<>();
        skills.put(0, 0L); // Basic attack → no cooldown
        skills.put(2, 1000L); // Skill 2 → 1.5s
        skills.put(4, 3000L); // Skill 4 → 3s
        skills.put(6, 6000L); // Skill 6 → 5s
        // add more skills here...

        SKILL_COOLDOWNS = Collections.unmodifiableMap(skills);

        // Potions
        Map<Integer, Long> potions = new HashMap<>();
        potions.put(HP_POTION_SMALL, 30000L); // 2s cooldown
        potions.put(HP_POTION_MEDIUM, 30000L); // 3s cooldown
        potions.put(HP_POTION_LARGE, 30000L); // 5s cooldown
        potions.put(MP_POTION_SMALL, 10000L);
        potions.put(MP_POTION_MEDIUM, 10000L);
        potions.put(MP_POTION_LARGE, 10000L);

        POTION_COOLDOWNS = Collections.unmodifiableMap(potions);
    }

    private BotConfig() {
        // prevent instantiation
    }

    // --- API ---

    /** Get skill cooldown by skillId */
    public static long getSkillCooldown(int skillId) {
        return SKILL_COOLDOWNS.getOrDefault(skillId, 2000L);
    }

    /** Get potion cooldown by potionId */
    public static long getPotionCooldown(int potionId) {
        return POTION_COOLDOWNS.getOrDefault(potionId, 2000L);
    }

    /** Expose all skill cooldowns (read-only) */
    public static Map<Integer, Long> getAllSkillCooldowns() {
        return SKILL_COOLDOWNS;
    }

    /** Expose all potion cooldowns (read-only) */
    public static Map<Integer, Long> getAllPotionCooldowns() {
        return POTION_COOLDOWNS;
    }
}
