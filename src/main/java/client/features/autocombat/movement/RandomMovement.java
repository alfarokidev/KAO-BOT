package client.features.autocombat.movement;

import client.entity.Player;
import client.entity.GameObject;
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

/**
 * Robust RandomMovement:
 * - Uses tile-based pathfinding (Pathfinder) and converts path tiles -> pixel
 * centers
 * - Picks a random reachable tile (tries multiple attempts)
 * - Moves toward tile centers step-by-step, updates local player position and
 * sends server updates
 *
 * Important: if your Pathfinder expects pixel coords (rare), adapt the
 * conversion functions.
 */
public class RandomMovement implements MovementStrategy {
    private static final Logger logger = LoggerFactory.getLogger(RandomMovement.class);

    // If your tiles are 24px, keep 24. Change if different.
    private static final int TILE_SIZE = 24;
    private static final int STEP_SIZE = 24; // how many pixels we move per tick (can be same as TILE_SIZE)
    private static final long MOVE_DELAY_MS = 200;
    private static final int MAX_RANDOM_ATTEMPTS = 100;
    private static final int CENTER_REACH_THRESHOLD_PIXELS = 4; // consider tile center reached

    private final Random random = new Random();

    // Path represented in tile coordinates (Pathfinder -> tiles)
    private List<Point> currentPathTiles = null;
    private int currentPathIndex = 0;

    private long lastMoveTime = 0;
    private int lastSentX = -1;
    private int lastSentY = -1;

    @Override
    public boolean move(Player player, GameObject ignoredTarget) {
        if (player == null)
            return true;

        GameMap map = WorldManager.getInstance().getMap();
        if (map == null) {
            logger.warn("Map null in RandomMovement.move()");
            return false;
        }

        Pathfinder pathfinder = new Pathfinder(map);

        // Convert player's pixel position -> tile coordinates for pathfinder start
        int playerTileX = pixelToTile(player.getX());
        int playerTileY = pixelToTile(player.getY());

        // If no path or finished path, pick a new random reachable tile (in tile
        // coords)
        if (currentPathTiles == null || currentPathTiles.isEmpty() || currentPathIndex >= currentPathTiles.size()) {
            Point targetTile = pickRandomReachableTile(playerTileX, playerTileY, map, pathfinder, MAX_RANDOM_ATTEMPTS);
            if (targetTile == null) {
                logger.info("pickRandomReachableTile returned null; skipping this tick");
                return false;
            }

            // if the chosen tile is the same tile we're on, just wait and pick next tick
            if (targetTile.x == playerTileX && targetTile.y == playerTileY) {
                logger.info("RandomMovement: already on chosen tile ({},{}).", playerTileX, playerTileY);
                currentPathTiles = null;
                return false;
            }

            currentPathTiles = pathfinder.findPath(playerTileX, playerTileY, targetTile.x, targetTile.y);
            currentPathIndex = 0;

            if (currentPathTiles == null || currentPathTiles.isEmpty()) {
                logger.info("RandomMovement: pathfinder returned empty path for target tile ({},{}).", targetTile.x,
                        targetTile.y);
                currentPathTiles = null;
                return false;
            }

            logger.info("RandomMovement: new path length={} from tile ({},{}) to ({},{}).",
                    currentPathTiles.size(), playerTileX, playerTileY, targetTile.x, targetTile.y);
        }

        // Follow the path (tile -> convert to pixel center)
        if (currentPathIndex < currentPathTiles.size()) {
            Point nextTile = currentPathTiles.get(currentPathIndex);
            int nextCenterX = tileToPixelCenter(nextTile.x);
            int nextCenterY = tileToPixelCenter(nextTile.y);

            int dx = nextCenterX - player.getX();
            int dy = nextCenterY - player.getY();
            double dist = Math.hypot(dx, dy);

            // If already at/very close to this tile center, advance to next
            if (dist <= CENTER_REACH_THRESHOLD_PIXELS) {
                currentPathIndex++;
                if (currentPathIndex >= currentPathTiles.size()) {
                    // Completed path. Clear so next tick we pick a new random tile.
                    currentPathTiles = null;
                    currentPathIndex = 0;
                    return false;
                }
                // recompute next tile after increment
                nextTile = currentPathTiles.get(currentPathIndex);
                nextCenterX = tileToPixelCenter(nextTile.x);
                nextCenterY = tileToPixelCenter(nextTile.y);
                dx = nextCenterX - player.getX();
                dy = nextCenterY - player.getY();
                dist = Math.hypot(dx, dy);
            }

            // avoid division by zero
            if (dist < 1e-6)
                dist = 1;

            // step size: don't overshoot final point
            double step = Math.min(STEP_SIZE, dist);
            int nx = player.getX() + (int) Math.round(dx / dist * step);
            int ny = player.getY() + (int) Math.round(dy / dist * step);

            // Update local player position (client simulation)
            player.setX(nx);
            player.setY(ny);

            // send update to server if necessary
            if (shouldSendPositionUpdate(player)) {
                sendPositionUpdateToServer(player);
            }

            return false; // still moving / patrolling
        }

        return false;
    }

    /**
     * Try random tiles until a reachable one is found.
     * Uses pathfinder.findPath(startTileX, startTileY, tx, ty) to test
     * reachability.
     */
    private Point pickRandomReachableTile(int startTileX, int startTileY, GameMap map, Pathfinder pathfinder,
            int maxAttempts) {
        int width = map.getWidth();
        int height = map.getHeight();

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int tx = random.nextInt(width);
            int ty = random.nextInt(height);

            // quick skip if same tile
            if (tx == startTileX && ty == startTileY)
                continue;

            List<Point> attemptPath = pathfinder.findPath(startTileX, startTileY, tx, ty);
            if (attemptPath != null && !attemptPath.isEmpty()) {
                return new Point(tx, ty);
            }
        }

        // fallback: return the current tile (no reachable tile found)
        return null;
    }

    /*
     * ============================
     * Helpers: tile <-> pixel conversions
     * ============================
     */

    private int pixelToTile(int pixel) {
        return pixel / TILE_SIZE;
    }

    private int tileToPixelCenter(int tile) {
        return tile * TILE_SIZE + (TILE_SIZE / 2);
    }

    /*
     * ============================
     * Networking helpers
     * ============================
     */

    private boolean shouldSendPositionUpdate(Player player) {
        long now = System.currentTimeMillis();

        if (lastMoveTime == 0) {
            return true;
        }

        if (now - lastMoveTime > MOVE_DELAY_MS) {
            return true;
        }

        if (lastSentX != -1 && lastSentY != -1) {
            int dx = player.getX() - lastSentX;
            int dy = player.getY() - lastSentY;
            double distance = Math.hypot(dx, dy);
            if (distance >= STEP_SIZE) {
                return true;
            }
        }

        return false;
    }

    private void sendPositionUpdateToServer(Player player) {
        Message msg = new Message(Command.OBJECT_MOVE);
        msg.writeShort((short) player.getX());
        msg.writeShort((short) player.getY());

        if (player.getSession() != null) {
            player.getSession().send(msg);
            lastMoveTime = System.currentTimeMillis();
            lastSentX = player.getX();
            lastSentY = player.getY();
            logger.info("Sent OBJECT_MOVE to server x={}, y={}", player.getX(), player.getY());
        } else {
            logger.warn("Cannot send position update: session is null");
        }
    }

    public void reset() {
        currentPathTiles = null;
        currentPathIndex = 0;
        lastMoveTime = 0;
        lastSentX = -1;
        lastSentY = -1;
    }
}
