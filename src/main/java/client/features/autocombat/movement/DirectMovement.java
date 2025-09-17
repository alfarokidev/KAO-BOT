package client.features.autocombat.movement;

import client.entity.Player;
import client.entity.GameObject;
import client.network.protocol.Command;
import client.network.protocol.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Movement strategy that matches C# client behavior:
 * 1. Sends the player's current position rather than path points
 * 2. Uses timing (250ms interval) and distance thresholds to determine when to
 * send position updates
 * 3. Sends pixel coordinates as short values using command ID 4 (OBJECT_MOVE)
 * 4. Tracks when the last movement update was sent to maintain proper timing
 * 5. Updates player position locally before sending to server (like C# client)
 */
public class DirectMovement implements MovementStrategy {
    private static final Logger logger = LoggerFactory.getLogger(DirectMovement.class);

    private long lastMoveTime = 0;
    private static final long MOVE_DELAY_MS = 200; // 250ms as in C#
    private int lastSentX = -1;
    private int lastSentY = -1;
    private static final int STEP_SIZE = 24; // Match C# step size

    @Override
    public boolean move(Player player, GameObject target) {

        if (player == null || target == null) {
            logger.debug("Player or target is null, cannot move");
            return true;
        }

        // Calculate distance to target
        int dx = target.getX() - player.getX();
        int dy = target.getY() - player.getY();
        double dist = Math.sqrt(dx * dx + dy * dy);

        // If we're close enough to the target, we're done
        if (dist <= STEP_SIZE) {
            logger.debug("Reached target at distance: {}", dist);
            return true; // Reached target
        }

        // Calculate next position based on direction to target
        int nx = player.getX() + (int) (dx / dist * STEP_SIZE);
        int ny = player.getY() + (int) (dy / dist * STEP_SIZE);

        // Update player position locally (matching C# client behavior)
        player.setX(nx);
        player.setY(ny);

        // Always send first move command, then use timing/distance logic
        if (lastMoveTime == 0) {
            sendPositionUpdateToServer(player);
            return false; // Still moving
        }

        // Check if we should send a position update
        if (shouldSendPositionUpdate(player)) {
            sendPositionUpdateToServer(player);
            return false; // Still moving
        }

        return false; // Still moving
    }

    public boolean shouldSendPositionUpdate(Player player) {
        long currentTime = System.currentTimeMillis();

        // Check if enough time has passed since last update
        if (currentTime - lastMoveTime > MOVE_DELAY_MS) {
            logger.debug("Time threshold exceeded: {}ms since last update", currentTime - lastMoveTime);
            return true;
        }

        // Check if player has moved significantly since last update
        if (lastSentX != -1 && lastSentY != -1) {
            int dx = player.getX() - lastSentX;
            int dy = player.getY() - lastSentY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance >= STEP_SIZE) {
                logger.debug("Distance threshold exceeded ({}), should send update", distance);
                return true;
            }
        }

        return false;
    }

    public void sendPositionUpdateToServer(Player player) {
        // Send player's current position as short values
        Message moveMsg = new Message(Command.OBJECT_MOVE); // Command ID 4
        moveMsg.writeShort((short) player.getX());
        moveMsg.writeShort((short) player.getY());

        if (player.getSession() != null) {
            player.getSession().send(moveMsg);
            logger.info("Sent position update: x={}, y={}", player.getX(), player.getY());

            // Update tracking variables
            lastMoveTime = System.currentTimeMillis();
            lastSentX = player.getX();
            lastSentY = player.getY();
        } else {
            logger.warn("Player session is null, cannot send position update");
        }
    }

    /**
     * Reset movement state
     */
    public void reset() {
        lastMoveTime = 0;
        lastSentX = -1;
        lastSentY = -1;
    }
}