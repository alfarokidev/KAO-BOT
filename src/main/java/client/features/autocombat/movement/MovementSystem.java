package client.features.autocombat.movement;

import client.entity.GameObject;
import client.entity.Monster;
import client.entity.Player;
import client.features.autocombat.CombatConfig;
import client.network.Session;
import client.utils.MathUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Movement orchestrator for AutoCombat: tries Pathfinding then Direct fallback.
 * Now also includes CsStyleMovement for C# client behavior matching.
 */
public class MovementSystem {
    private static final Logger logger = LoggerFactory.getLogger(MovementSystem.class);

    private final Session session;
    private final CombatConfig config;
    private final PathfindingMovement pathfindingMovement; // Pathfinding strategy
    private final DirectMovement directMovement; // Direct movement fallback

    public MovementSystem(Session session, CombatConfig config) {
        this.session = session;
        this.config = config;
        this.pathfindingMovement = new PathfindingMovement(); // Initialize pathfinding movement
        this.directMovement = new DirectMovement(); // Initialize direct movement
        logger.debug("MovementSystem initialized with all movement strategies");
    }

    /**
     * Move to target using pathfinding first, then direct movement as fallback
     * 
     * @param target The target to move to
     * @return true if reached target, false if still moving
     */
    public boolean moveToTarget(GameObject target) {
        Player player = session.getPlayer();
        if (player == null || target == null) {
            logger.debug("Player or target is null");
            return true;
        }

        // Try pathfinding movement first
        boolean result = pathfindingMovement.move(player, target);

        // If pathfinding failed (returned false but didn't move), try direct movement
        if (!result) {
            // Pathfinding is still in progress, continue with it
            return false;
        }

        // If pathfinding completed successfully, we've reached the target
        return true;
    }

    /**
     * Move to target using direct movement (C# client behavior matching)
     * 
     * @param target The target to move to
     * @return true if reached target, false if still moving
     */
    public boolean moveToTargetDirect(GameObject target) {
        Player player = session.getPlayer();
        if (player == null || target == null) {
            logger.debug("Player or target is null");
            return true;
        }

        boolean result = directMovement.move(player, target);
        return result;
    }

    public boolean isTargetInRange(Monster target) {
        Player player = session.getPlayer();
        if (player == null || target == null) {
            logger.debug("Player or target is null in isTargetInRange");
            return false;
        }

        double distance = MathUtils.distance(player, target);
        boolean inRange = distance <= config.getAttackRange();
        return inRange;
    }

    /**
     * Reset movement system state
     */
    public void reset() {
        pathfindingMovement.reset();
    }
}