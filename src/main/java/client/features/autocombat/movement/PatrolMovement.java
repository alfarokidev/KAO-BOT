package client.features.autocombat.movement;

import client.entity.Player;
import client.network.protocol.Command;
import client.network.protocol.Message;
import client.utils.Pathfinder;
import client.utils.Pathfinder.Point;
import client.world.GameMap;
import client.world.WorldManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

public class PatrolMovement implements MovementStrategy {
    private static final Logger logger = LoggerFactory.getLogger(PatrolMovement.class);

    private static final long MOVE_DELAY_MS = 200;
    private static final int STEP_SIZE = 24;
    private static final int TILE_SIZE = 24;
    private static final int MAX_PATHFINDING_ATTEMPTS = 20;
    private static final int PATROL_RADIUS_TILES = 10; // Patrol within 10 tiles radius

    private final Random random = new Random();

    private List<Point> currentPath = null;
    private int currentPathIndex = 0;

    private long lastMoveTime = 0;
    private int lastSentX = -1;
    private int lastSentY = -1;
    private Point currentDestination = null;

    @Override
    public boolean move(Player player, client.entity.GameObject ignored) {
        if (player == null) {
            logger.warn("Player is null, cannot patrol");
            return true;
        }

        GameMap map = WorldManager.getInstance().getMap();
        if (map == null) {
            logger.warn("Map not available, cannot patrol");
            return true;
        }

        Pathfinder pathfinder = new Pathfinder(map);

        // If we don't have a path or we've reached the end, pick a new random
        // destination
        if (currentPath == null || currentPath.isEmpty() || currentPathIndex >= currentPath.size()) {
            Point start = new Point(player.getX(), player.getY());
            Point dest = pickRandomReachableTile(pathfinder, player, map);

            if (dest == null) {
                logger.info("No reachable tile found, will idle this tick");
                return false;
            }

            currentPath = pathfinder.findPath(start.x, start.y, dest.x, dest.y);
            currentPathIndex = 0;
            currentDestination = dest;

            if (currentPath == null || currentPath.isEmpty()) {
                logger.info("Pathfinder returned no path for patrol");
                return false;
            }

            logger.info("Patrolling to new random destination: ({}, {}), path length={}",
                    dest.x, dest.y, currentPath.size());
        }

        // Follow the path
        if (currentPathIndex < currentPath.size()) {
            Point nextPoint = currentPath.get(currentPathIndex);

            int dx = nextPoint.x - player.getX();
            int dy = nextPoint.y - player.getY();
            double dist = Math.sqrt(dx * dx + dy * dy);

            // If we're close enough to the next point, move to the next point in the path
            if (dist <= STEP_SIZE) {
                currentPathIndex++;
                // Continue to next tick
                return false;
            }

            // Move towards the next point
            int nx = player.getX() + (int) (dx / dist * STEP_SIZE);
            int ny = player.getY() + (int) (dy / dist * STEP_SIZE);

            player.setX(nx);
            player.setY(ny);

            if (shouldSendPositionUpdate(player)) {
                sendPositionUpdateToServer(player);
            }
        }

        return false;
    }

    /**
     * Picks a random reachable tile within a reasonable distance from the player
     */
    private Point pickRandomReachableTile(Pathfinder pathfinder, Player player, GameMap map) {
        int playerTileX = player.getX() / TILE_SIZE;
        int playerTileY = player.getY() / TILE_SIZE;
        int mapWidth = map.getWidth();
        int mapHeight = map.getHeight();

        // INCREASE the number of attempts to find a valid tile
        int maxAttempts = 50; // Increase from 20 to 50

        // Try to find a reachable tile within patrol radius
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            // EXPAND patrol radius to ensure we find valid tiles
            int patrolRadius = Math.min(15, Math.max(mapWidth, mapHeight) / 4); // Dynamic radius
            int tileX = playerTileX + random.nextInt(patrolRadius * 2) - patrolRadius;
            int tileY = playerTileY + random.nextInt(patrolRadius * 2) - patrolRadius;

            // Ensure the tile is within map bounds with padding
            if (tileX < 1 || tileX >= mapWidth - 1 || tileY < 1 || tileY >= mapHeight - 1) {
                continue;
            }

            // Convert tile to pixel center
            int targetX = tileX * TILE_SIZE + TILE_SIZE / 2;
            int targetY = tileY * TILE_SIZE + TILE_SIZE / 2;

            // Skip if it's the same tile as player
            if (Math.abs(targetX - player.getX()) < TILE_SIZE && Math.abs(targetY - player.getY()) < TILE_SIZE) {
                continue;
            }

            // Check if the target tile is walkable
            if (map.isBlocked(targetX, targetY)) {
                continue;
            }

            // Try to find a path to this target
            List<Point> path = pathfinder.findPath(
                    player.getX(), player.getY(),
                    targetX, targetY);

            if (path != null && !path.isEmpty() && path.size() > 1) { // Ensure path has actual movement
                logger.debug("Found reachable tile at ({}, {}) after {} attempts", targetX, targetY, attempt + 1);
                return new Point(targetX, targetY);
            }
        }

        // IMPROVED fallback - search in expanding circles around player
        logger.debug("Trying fallback method for finding patrol target");
        for (int radius = 2; radius <= 8; radius++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    // Only check perimeter
                    if (Math.abs(dx) != radius && Math.abs(dy) != radius) {
                        continue;
                    }

                    int tileX = playerTileX + dx;
                    int tileY = playerTileY + dy;

                    if (tileX >= 1 && tileX < mapWidth - 1 && tileY >= 1 && tileY < mapHeight - 1) {
                        int targetX = tileX * TILE_SIZE + TILE_SIZE / 2;
                        int targetY = tileY * TILE_SIZE + TILE_SIZE / 2;

                        if (!map.isBlocked(targetX, targetY)) {
                            List<Point> path = pathfinder.findPath(
                                    player.getX(), player.getY(),
                                    targetX, targetY);

                            if (path != null && !path.isEmpty() && path.size() > 1) {
                                logger.debug("Found nearby walkable tile at ({}, {}) as fallback", targetX, targetY);
                                return new Point(targetX, targetY);
                            }
                        }
                    }
                }
            }
        }

        // LAST RESORT - just move a small distance in any direction
        logger.warn("Using emergency fallback for patrol movement");
        int direction = random.nextInt(4);
        int distance = TILE_SIZE * 3; // Move 3 tiles

        int targetX = player.getX();
        int targetY = player.getY();

        switch (direction) {
            case 0:
                targetX += distance;
                break; // Right
            case 1:
                targetX -= distance;
                break; // Left
            case 2:
                targetY += distance;
                break; // Down
            case 3:
                targetY -= distance;
                break; // Up
        }

        // Ensure within bounds
        targetX = Math.max(TILE_SIZE, Math.min(targetX, (mapWidth - 1) * TILE_SIZE));
        targetY = Math.max(TILE_SIZE, Math.min(targetY, (mapHeight - 1) * TILE_SIZE));

        // If the position is walkable, use it
        if (!map.isBlocked(targetX, targetY)) {
            return new Point(targetX, targetY);
        }

        return null;
    }

    /**
     * Determines if we should send a position update to the server
     */
    private boolean shouldSendPositionUpdate(Player player) {
        long currentTime = System.currentTimeMillis();
        if (lastMoveTime == 0)
            return true;

        if (currentTime - lastMoveTime > MOVE_DELAY_MS)
            return true;

        if (lastSentX != -1 && lastSentY != -1) {
            int dx = player.getX() - lastSentX;
            int dy = player.getY() - lastSentY;
            if (Math.sqrt(dx * dx + dy * dy) >= STEP_SIZE)
                return true;
        }
        return false;
    }

    /**
     * Sends position update to the server
     */
    private void sendPositionUpdateToServer(Player player) {
        Message moveMsg = new Message(Command.OBJECT_MOVE);
        moveMsg.writeShort((short) player.getX());
        moveMsg.writeShort((short) player.getY());

        if (player.getSession() != null) {
            player.getSession().send(moveMsg);
            logger.info("Sent patrol position update: x={}, y={}", player.getX(), player.getY());
            lastMoveTime = System.currentTimeMillis();
            lastSentX = player.getX();
            lastSentY = player.getY();
        }
    }

    /**
     * Reset patrol movement state
     */
    public void reset() {
        currentPath = null;
        currentPathIndex = 0;
        currentDestination = null;
        lastMoveTime = 0;
        lastSentX = -1;
        lastSentY = -1;
        logger.debug("PatrolMovement state reset");
    }
}