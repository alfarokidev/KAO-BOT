package client.features.autocombat;

import java.util.HashMap;
import java.util.Map;

public class SkillConfig {
    // skillId -> cooldown duration in ms
    public static final Map<Integer, Long> SKILL_COOLDOWNS = new HashMap<>();

    static {
        SKILL_COOLDOWNS.put(2, 1000L); // Skill 2 cooldown = 1.5s
        SKILL_COOLDOWNS.put(4, 3000L); // Skill 4 cooldown = 3s
        SKILL_COOLDOWNS.put(6, 5000L); // Skill 6 cooldown = 5s
        // add more as needed
    }

    /** Returns cooldown duration (ms) for the given skillId, default = 2000ms */
    public static long getCooldown(int skillId) {
        return SKILL_COOLDOWNS.getOrDefault(skillId, 2000L);
    }
}