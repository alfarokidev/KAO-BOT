package client.features.autocombat;

import client.entity.GameObject;
import client.entity.Monster;
import client.entity.Player;

import client.utils.MathUtils;
import client.world.WorldManager;

/**
 * Validates combat conditions (alive, in-range, etc.).
 */
public class CombatValidator {

    private final CombatConfig config;

    public CombatValidator(CombatConfig config) {
        this.config = config;
    }

    public boolean isValidForAttack(GameObject monster) {

        // Null check
        if (monster == null) {
            return false;
        }

        // Check if monster exists in world
        GameObject worldMonster = WorldManager.getInstance().getMonster(monster.getId());
        if (worldMonster == null) {
            return false;
        }

        // Check alive status and HP
        if (!worldMonster.isAlive() || worldMonster.getHp() <= 0) {
            return false;
        }

        return true;

    }

    public boolean isWithinAttackRange(Player p, GameObject m) {
        if (p == null || m == null)
            return false;

        return MathUtils.distance(p, m) <= config.getAttackRange();
    }
}
