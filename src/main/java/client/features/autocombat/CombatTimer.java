package client.features.autocombat;



public class CombatTimer {
    private long combatStart = 0;
    private long lastAttack = 0;
    private final long combatTimeout;
    private final long attackCooldown;

    public CombatTimer(long combatTimeout, long attackCooldown) {
        this.combatTimeout = combatTimeout;
        this.attackCooldown = attackCooldown;
    }

    public boolean isTimedOut() {
        if (combatStart == 0) combatStart = System.currentTimeMillis();
        return System.currentTimeMillis() - combatStart > combatTimeout;
    }

    public boolean isCooldownReady() {
        return (System.currentTimeMillis() - lastAttack) >= attackCooldown;
    }

    public void markAttack() { lastAttack = System.currentTimeMillis(); }
    public void reset() { combatStart = 0; lastAttack = 0; }
}
