package client.features.autocombat.movement;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.entity.GameObject;
import client.entity.Player;
import client.network.protocol.Command;
import client.network.protocol.Message;
import client.utils.Pathfinder;
import client.utils.Pathfinder.Point;
import client.world.GameMap;
import client.world.WorldManager;

/**
 * Pathfinding movement strategy that uses A* algorithm to find optimal paths
 * around obstacles, matching the C# client's pathfinding behavior.
 */
public class PathfindingMovement implements MovementStrategy {

    private static final Logger logger = LoggerFactory.getLogger(PathfindingMovement.class);

    private long lastMoveTime = 0;
    private static final long MOVE_DELAY_MS = 50;
    private int lastSentX = -1;
    private int lastSentY = -1;
    private static final int STEP_SIZE = 24;

    // Pathfinding state
    private List<Point> currentPath = null;
    private int currentPathIndex = 0;

    @Override
    public boolean move(Player player, GameObject target) {
        if (player == null || target == null) {
            logger.debug("Player or target is null, cannot move");
            return true;
        }

        GameMap map = WorldManager.getInstance().getMap();
        if (map == null) {
            logger.warn("Game map is not available, falling back to direct movement");
            return false; // Let DirectMovement handle this
        }

        Pathfinder pathfinder = new Pathfinder(map);

        // Only recalc if no path, or target moved significantly
        if (currentPath == null || currentPath.isEmpty()
                || hasTargetMovedSignificantly(target)) {

            currentPath = pathfinder.findPath(
                    player.getX(), player.getY(),
                    target.getX(), target.getY());

            currentPathIndex = 0;

            if (currentPath == null || currentPath.isEmpty()) {
                logger.debug("No path found to target, will use direct movement");
                return false; // Let DirectMovement handle this
            }

            logger.debug("Found path with {} points", currentPath.size());
        }

        // Follow the path
        if (currentPathIndex < currentPath.size()) {
            Point nextPoint = currentPath.get(currentPathIndex);

            int dx = nextPoint.x - player.getX();
            int dy = nextPoint.y - player.getY();
            double dist = Math.sqrt(dx * dx + dy * dy);

            // If we're close enough to this path point, move to the next one
            if (dist <= STEP_SIZE / 2) {
                currentPathIndex++;
                if (currentPathIndex >= currentPath.size()) {
                    return approachTarget(player, target);
                }
                nextPoint = currentPath.get(currentPathIndex);
                dx = nextPoint.x - player.getX();
                dy = nextPoint.y - player.getY();
                dist = Math.sqrt(dx * dx + dy * dy);
            }

            // Clamp step size so we never overshoot
            int step = (int) Math.min(STEP_SIZE, dist);
            int nx = player.getX() + (int) (dx / dist * step);
            int ny = player.getY() + (int) (dy / dist * step);

            player.setX(nx);
            player.setY(ny);

            if (shouldSendPositionUpdate(player)) {
                sendPositionUpdateToServer(player);
            }

            return false; // still moving
        }

        // If path is done, approach directly
        return approachTarget(player, target);
    }

    /**
     * Direct approach to target for final positioning
     */
    private boolean approachTarget(Player player, GameObject target) {
        int dx = target.getX() - player.getX();
        int dy = target.getY() - player.getY();
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist <= STEP_SIZE) {
            logger.debug("Reached target at distance: {}", dist);
            return true; // reached target
        }

        int step = (int) Math.min(STEP_SIZE, dist);
        int nx = player.getX() + (int) (dx / dist * step);
        int ny = player.getY() + (int) (dy / dist * step);

        player.setX(nx);
        player.setY(ny);

        if (shouldSendPositionUpdate(player)) {
            sendPositionUpdateToServer(player);
        }

        return false; // still moving
    }

    public boolean shouldSendPositionUpdate(Player player) {
        long currentTime = System.currentTimeMillis();

        if (lastMoveTime == 0) {
            return true;
        }

        if (currentTime - lastMoveTime > MOVE_DELAY_MS) {
            return true;
        }

        if (lastSentX != -1 && lastSentY != -1) {
            int dx = player.getX() - lastSentX;
            int dy = player.getY() - lastSentY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance >= STEP_SIZE) {
                return true;
            }
        }

        return false;
    }

    public void sendPositionUpdateToServer(Player player) {
        Message moveMsg = new Message(Command.OBJECT_MOVE);
        moveMsg.writeShort((short) player.getX());
        moveMsg.writeShort((short) player.getY());

        if (player.getSession() != null) {
            player.getSession().send(moveMsg);
            logger.info("Sent position update: x={}, y={}", player.getX(), player.getY());

            lastMoveTime = System.currentTimeMillis();
            lastSentX = player.getX();
            lastSentY = player.getY();
        } else {
            logger.warn("Player session is null, cannot send position update");
        }
    }

    private boolean hasTargetMovedSignificantly(GameObject target) {
        // TODO: track last target position
        return false;
    }

    public void reset() {
        currentPath = null;
        currentPathIndex = 0;
        lastMoveTime = 0;
        lastSentX = -1;
        lastSentY = -1;
    }
}
