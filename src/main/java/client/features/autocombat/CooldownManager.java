package client.features.autocombat;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class CooldownManager {
    private static final CooldownManager instance = new CooldownManager();

    // Maps to store cooldown end times for different types of actions
    private final Map<Integer, Long> skillCooldowns = new ConcurrentHashMap<>();
    private final Map<Integer, Long> potionCooldowns = new ConcurrentHashMap<>();
    private final Map<String, Long> actionCooldowns = new ConcurrentHashMap<>();

    // Default cooldown durations
    public static final long DEFAULT_POTION_COOLDOWN = 1000; // 2 seconds
    public static final long DEFAULT_SKILL_COOLDOWN = 1000; // 2 seconds for all skills

    /**
     * Checks if a skill is ready to be used (not on cooldown).
     * 
     * @param skillId The ID of the skill to check
     * @return true if the skill is ready, false if on cooldown
     */

    public static CooldownManager getInstance() {
        return instance;
    }

    public boolean isSkillReady(int skillId) {
        // Basic attack is always ready
        if (skillId == 0)
            return true;

        Long cooldownEnd = skillCooldowns.get(skillId);
        if (cooldownEnd == null)
            return true;
        return System.currentTimeMillis() > cooldownEnd;
    }

    /**
     * Checks if a potion is ready to be used (not on cooldown).
     * 
     * @param potionId The ID of the potion to check
     * @return true if the potion is ready, false if on cooldown
     */
    public boolean isPotionReady(int potionId) {
        Long cooldownEnd = potionCooldowns.get(potionId);
        if (cooldownEnd == null)
            return true;
        return System.currentTimeMillis() > cooldownEnd;
    }

    /**
     * Checks if a generic action is ready to be used (not on cooldown).
     * 
     * @param actionKey The key identifying the action
     * @return true if the action is ready, false if on cooldown
     */
    public boolean isActionReady(String actionKey) {
        Long cooldownEnd = actionCooldowns.get(actionKey);
        if (cooldownEnd == null)
            return true;
        return System.currentTimeMillis() > cooldownEnd;
    }

    /**
     * Sets a cooldown for a skill.
     * 
     * @param skillId  The ID of the skill
     * @param duration The cooldown duration in milliseconds
     */
    public void setSkillCooldown(int skillId, long duration) {
        // Don't set cooldown for basic attack
        if (skillId == 0)
            return;
        skillCooldowns.put(skillId, System.currentTimeMillis() + duration);
    }

    /**
     * Sets a cooldown for a potion.
     * 
     * @param potionId The ID of the potion
     * @param duration The cooldown duration in milliseconds
     */
    public void setPotionCooldown(int potionId, long duration) {
        potionCooldowns.put(potionId, System.currentTimeMillis() + duration);
    }

    /**
     * Sets a cooldown for a generic action.
     * 
     * @param actionKey The key identifying the action
     * @param duration  The cooldown duration in milliseconds
     */
    public void setActionCooldown(String actionKey, long duration) {
        actionCooldowns.put(actionKey, System.currentTimeMillis() + duration);
    }

    /**
     * Sets a cooldown for a skill using the default duration.
     * 
     * @param skillId The ID of the skill
     */
    public void setSkillCooldown(int skillId) {
        setSkillCooldown(skillId, DEFAULT_SKILL_COOLDOWN);
    }

    /**
     * Sets a cooldown for a potion using the default duration.
     * 
     * @param potionId The ID of the potion
     */
    public void setPotionCooldown(int potionId) {
        setPotionCooldown(potionId, DEFAULT_POTION_COOLDOWN);
    }

    /**
     * Gets the remaining cooldown time for a skill.
     * 
     * @param skillId The ID of the skill
     * @return The remaining cooldown time in milliseconds, or 0 if not on cooldown
     */
    public long getSkillCooldownRemaining(int skillId) {
        Long cooldownEnd = skillCooldowns.get(skillId);
        if (cooldownEnd == null)
            return 0;
        long remaining = cooldownEnd - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    /**
     * Clears cooldown for a specific skill.
     * 
     * @param skillId The ID of the skill
     */
    public void clearSkillCooldown(int skillId) {
        skillCooldowns.remove(skillId);
    }

    /**
     * Clears all cooldowns (for testing or reset purposes).
     */
    public void clearAllCooldowns() {
        skillCooldowns.clear();
        potionCooldowns.clear();
        actionCooldowns.clear();
    }
}