package client.features.autocombat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.entity.GameObject;
import client.entity.Player;
import client.network.Session;

/**
 * Lightweight CombatSystem for AutoCombat feature. Provides
 * attackTarget(Monster) which returns true when combat finished (target dead /
 * out of range).
 */
public class CombatSystem {

    private static final Logger logger = LoggerFactory.getLogger(CombatSystem.class);

    private final Session session;
    private final CombatConfig config;
    private final CombatValidator validator;
    private final CombatExecutor executor;
    private final CombatTimer timer;

    public CombatSystem(Session session, CombatConfig config) {
        this.session = session;
        this.config = config;
        this.validator = new CombatValidator(config);
        this.executor = new CombatExecutor(session);
        this.timer = new CombatTimer(config.getMaxCombatTimeMs(), config.getAttackCooldownMs());
    }

    public boolean attackTarget(GameObject target) {
        if (target == null) {
            timer.reset();
            return true;
        }

        Player player = session.getPlayer();
        if (player.getId() == -1) {
            timer.reset();
            return true;
        }

        if (!validator.isValidForAttack(target)) {
            timer.reset();
            return true;
        }

        if (!validator.isWithinAttackRange(player, target)) {
            timer.reset();
            return true; // need to move
        }

        if (timer.isTimedOut()) {
            logger.warn("Combat timed out for target {}", target.getId());
            timer.reset();
            return true;
        }

        if (!timer.isCooldownReady()) {
            return false; // waiting for cooldown
        }

        // send attack
        executor.sendAttack(target);
        timer.markAttack();
        return false;
    }
}
