package client.features.autocombat;

public class CombatConfig {

    private long movementTickMs = 50;
    private long maxTargetingTimeMs = 10_000;
    private long maxCombatTimeMs = 10_000;
    private double searchRadius = 500;
    private double attackRange = 24 * 3;
    private long attackCooldownMs = 250;

    private boolean pickupItems = true;
    private boolean pickupPotions = true;
    private boolean pickupQuestItems = true;
    private boolean pickupMaterials = true;
    private int pickupRange = 24 * 5;

    public boolean isPickupItems() {
        return pickupItems;
    }

    public boolean isPickupPotions() {
        return pickupPotions;
    }

    public boolean isPickupQuestItems() {
        return pickupQuestItems;
    }

    public boolean isPickupMaterials() {
        return pickupMaterials;
    }

    public int getPickupRange() {
        return pickupRange;
    }

    public long getMovementTickMs() {
        return movementTickMs;
    }

    public long getMaxTargetingTimeMs() {
        return maxTargetingTimeMs;
    }

    public long getMaxCombatTimeMs() {
        return maxCombatTimeMs;
    }

    public double getSearchRadius() {
        return searchRadius;
    }

    public double getAttackRange() {
        return attackRange;
    }

    public long getAttackCooldownMs() {
        return attackCooldownMs;
    }

    // setters if you want to configure programmatically
    public void setSearchRadius(double searchRadius) {
        this.searchRadius = searchRadius;
    }

    public void setAttackRange(double attackRange) {
        this.attackRange = attackRange;
    }

    public void setAttackCooldownMs(long attackCooldownMs) {
        this.attackCooldownMs = attackCooldownMs;
    }

}
