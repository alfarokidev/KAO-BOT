package client.features.autocombat.targeting;

import client.entity.GameObject;
import client.entity.Player;
import client.features.autocombat.CombatConfig;
import client.network.Session;
import client.utils.MathUtils;
import client.world.WorldManager;

/**
 * Encapsulates all rules for whether a monster is viable or valid as a target.
 */
public class TargetValidator {

    private final Session session;
    private final CombatConfig config;

    public TargetValidator(Session session, CombatConfig config) {
        this.session = session;
        this.config = config;
    }

    public boolean isTargetViable(GameObject monster) {
        if (monster == null) {
            return false;
        }
        if (!monster.isAlive()) {
            return false;
        }

        return true;
    }

    public boolean isTargetValid(GameObject monster) {
        if (monster == null) {
            return false;
        }
        GameObject current = WorldManager.getInstance().getMonster(monster.getId());
        if (current == null || !current.isAlive() || current.getHp() <= 0) {
            return false;
        }
        if (current.getId() > 1000) {
            return false;
        }
        Player p = session.getPlayer();
        if (p == null) {
            return false;
        }

        return MathUtils.distance(p.getX(), p.getY(), current.getX(), current.getY()) <= config.getSearchRadius();
    }
}
