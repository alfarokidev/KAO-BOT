package client.features.autocombat.targeting;

import client.entity.GameObject;
import client.entity.Monster;
import client.entity.Player;
import client.features.autocombat.CombatConfig;
import client.network.Session;
import client.utils.MathUtils;
import client.world.WorldManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * High-level targeting system for AutoCombat.
 * - Maintains a current target.
 * - Can use TargetQueue + validators to pick next target.
 */
public class TargetingSystem {
    private static final Logger logger = LoggerFactory.getLogger(TargetingSystem.class);

    private final Session session;
    private final CombatConfig config;
    private final TargetValidator validator;
    private final TargetQueue queue;
    private final TargetSelector selector;

    private GameObject currentTarget = null;
    private long startTime = 0;

    public TargetingSystem(Session session, CombatConfig config) {
        this.session = session;
        this.config = config;
        this.validator = new TargetValidator(session, config);
        this.queue = new TargetQueue(session, config, validator);
        this.selector = new TargetSelector(validator);
    }

    /**
     * Acquire a target and set currentTarget if found.
     * Returns the acquired Monster or null.
     */
    public GameObject acquireTarget() {
        // timeout check
        if (startTime > 0 && System.currentTimeMillis() - startTime > config.getMaxTargetingTimeMs()) {
            startTime = 0;
            return null;
        }
        if (startTime == 0)
            startTime = System.currentTimeMillis();

        // keep current if still valid
        if (currentTarget != null && validator.isTargetValid(currentTarget)) {
            startTime = 0;
            return currentTarget;
        }

        // try queue-based selection
        queue.update();
        GameObject picked = selector.selectNextTarget(queue);
        if (picked != null) {
            currentTarget = picked;
            startTime = 0;
            logger.debug("Target acquired: id={} name={}", picked.getId(), picked.getName());
            return currentTarget;
        }

        // fallback: try simple nearest from WorldManager
        Player player = session.getPlayer();
        if (player != null) {
            Monster nearest = WorldManager.getInstance().getAllMonsters().stream()
                    .filter(Objects::nonNull)
                    .filter(validator::isTargetValid)
                    .min((a, b) -> Double.compare(MathUtils.distance(player, a), MathUtils.distance(player, b)))
                    .orElse(null);
            if (nearest != null) {
                currentTarget = nearest;
                startTime = 0;
                logger.debug("Target acquired (nearest fallback): {}", nearest.getId());
                return currentTarget;
            }
        }

        return null;
    }

    public GameObject getCurrentTarget() {
        return currentTarget;
    }

    public void clearTarget() {
        currentTarget = null;
        startTime = 0;
    }

    public void refresh() {
        queue.update();
    }

}
