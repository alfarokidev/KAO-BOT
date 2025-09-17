package client.utils;

import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.world.GameMap;

public class Pathfinder {
    private static final Logger logger = LoggerFactory.getLogger(Pathfinder.class);
    private GameMap mapInfo;
    private static final int TILE_SIZE = 24; // Assuming 24px per tile

    public Pathfinder(GameMap mapInfo) {
        this.mapInfo = mapInfo;
    }

    /**
     * Find a path from start to end position avoiding blocked tiles
     * 
     * @param startX Start X position in pixels
     * @param startY Start Y position in pixels
     * @param endX   End X position in pixels
     * @param endY   End Y position in pixels
     * @return List of points representing the path, or null if no path found
     */
    public List<Point> findPath(int startX, int startY, int endX, int endY) {
        if (mapInfo == null) {
            logger.warn("Pathfinder: Map info is null");
            return null;
        }

        // Convert pixel positions to tile positions
        int startTileX = startX / TILE_SIZE;
        int startTileY = startY / TILE_SIZE;
        int endTileX = endX / TILE_SIZE;
        int endTileY = endY / TILE_SIZE;

        // Log positions for debugging

        // Check bounds
        if (startTileX < 0 || startTileY < 0 || startTileX >= mapInfo.getWidth() || startTileY >= mapInfo.getHeight()) {

            return null;
        }

        if (endTileX < 0 || endTileY < 0 || endTileX >= mapInfo.getWidth() || endTileY >= mapInfo.getHeight()) {

            return null;
        }

        // Check if start or end positions are blocked
        boolean startBlocked = mapInfo.isBlocked(startX, startY);
        boolean endBlocked = mapInfo.isBlocked(endX, endY);

        if (startBlocked) {

            Point walkableStart = findNearestWalkablePosition(startX, startY);
            if (walkableStart != null) {
                startTileX = walkableStart.x / TILE_SIZE;
                startTileY = walkableStart.y / TILE_SIZE;
            } else {

                return null;
            }
        }

        if (endBlocked) {

            Point walkableEnd = findNearestWalkablePosition(endX, endY);
            if (walkableEnd != null) {
                endTileX = walkableEnd.x / TILE_SIZE;
                endTileY = walkableEnd.y / TILE_SIZE;
            } else {

                return createDirectPath(startX, startY, endX, endY);
            }
        }

        // A* pathfinding algorithm
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.fCost));
        Set<String> closedSet = new HashSet<>();

        Node startNode = new Node(startTileX, startTileY, 0,
                heuristic(startTileX, startTileY, endTileX, endTileY), null);
        openSet.add(startNode);

        int[][] directions = { { 0, 1 }, { 1, 0 }, { 0, -1 }, { -1, 0 }, // 4-directional movement
                { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } }; // Diagonal movement

        int iterations = 0;
        while (!openSet.isEmpty() && iterations < 1000) { // Limit iterations to prevent infinite loops
            iterations++;
            Node current = openSet.poll();

            // Check if we reached the target
            if (current.x == endTileX && current.y == endTileY) {
                return reconstructPath(current);
            }

            closedSet.add(current.x + "," + current.y);

            // Check neighbors
            for (int[] dir : directions) {
                int newX = current.x + dir[0];
                int newY = current.y + dir[1];

                // Skip if out of bounds
                if (newX < 0 || newX >= mapInfo.getWidth() || newY < 0 || newY >= mapInfo.getHeight()) {
                    continue;
                }

                // Skip if blocked
                int pixelX = newX * TILE_SIZE;
                int pixelY = newY * TILE_SIZE;
                if (mapInfo.isBlocked(pixelX, pixelY)) {
                    continue;
                }

                String key = newX + "," + newY;
                if (closedSet.contains(key)) {
                    continue;
                }

                // Calculate movement cost (diagonal moves cost more)
                int moveCost = (Math.abs(dir[0]) + Math.abs(dir[1]) == 2) ? 14 : 10; // Approximate sqrt(2)
                int gCost = current.gCost + moveCost;
                int hCost = heuristic(newX, newY, endTileX, endTileY);
                Node neighbor = new Node(newX, newY, gCost, hCost, current);

                // Check if this node is already in open set with a better path
                boolean inOpenSet = false;
                for (Node node : openSet) {
                    if (node.x == newX && node.y == newY && node.gCost <= gCost) {
                        inOpenSet = true;
                        break;
                    }
                }

                if (!inOpenSet) {
                    openSet.add(neighbor);
                }
            }
        }

        return createDirectPath(startX, startY, endX, endY);
    }

    /**
     * Create a direct path from start to end position
     * 
     * @param startX Start X position in pixels
     * @param startY Start Y position in pixels
     * @param endX   End X position in pixels
     * @param endY   End Y position in pixels
     * @return List of points representing the direct path
     */
    private List<Point> createDirectPath(int startX, int startY, int endX, int endY) {
        List<Point> path = new ArrayList<>();

        // Calculate direction vector
        int dx = endX - startX;
        int dy = endY - startY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance == 0) {
            return path;
        }

        // Normalize and create path points
        double stepX = (dx / distance) * TILE_SIZE;
        double stepY = (dy / distance) * TILE_SIZE;

        int currentX = startX;
        int currentY = startY;
        double accumulatedDistance = 0;

        // Generate path points
        while (accumulatedDistance < distance && path.size() < 20) { // Limit path length
            currentX += (int) stepX;
            currentY += (int) stepY;
            accumulatedDistance += TILE_SIZE;

            // Check if we're close enough to target
            int distToTarget = (int) Math.sqrt(Math.pow(currentX - endX, 2) + Math.pow(currentY - endY, 2));
            if (distToTarget <= TILE_SIZE) {
                path.add(new Point(endX, endY));
                break;
            }

            path.add(new Point(currentX, currentY));
        }

        return path;
    }

    /**
     * Find a nearby walkable position if the target is blocked
     * 
     * @param targetX Target X position in pixels
     * @param targetY Target Y position in pixels
     * @return Point representing a nearby walkable position, or null if none found
     */
    public Point findNearestWalkablePosition(int targetX, int targetY) {
        if (mapInfo == null) {
            return null;
        }

        int tileX = targetX / TILE_SIZE;
        int tileY = targetY / TILE_SIZE;

        // If the target position is already walkable, return it
        if (!mapInfo.isBlocked(targetX, targetY)) {
            return new Point(targetX, targetY);
        }

        // Search in expanding squares around the target position
        for (int radius = 1; radius <= 10; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    // Only check the perimeter of the square
                    if (Math.abs(dx) != radius && Math.abs(dy) != radius) {
                        continue;
                    }

                    int newX = (tileX + dx) * TILE_SIZE + TILE_SIZE / 2; // Center of tile
                    int newY = (tileY + dy) * TILE_SIZE + TILE_SIZE / 2; // Center of tile

                    // Check if this position is within map bounds
                    if (newX >= 0 && newY >= 0 &&
                            newX < mapInfo.getWidth() * TILE_SIZE &&
                            newY < mapInfo.getHeight() * TILE_SIZE) {

                        // Check if this position is walkable
                        if (!mapInfo.isBlocked(newX, newY)) {
                            return new Point(newX, newY);
                        }
                    }
                }
            }
        }

        // No walkable position found
        return null;
    }

    private int heuristic(int x1, int y1, int x2, int y2) {
        // Manhattan distance
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    private List<Point> reconstructPath(Node node) {
        List<Point> path = new ArrayList<>();
        Node current = node;

        while (current != null) {
            // Convert tile position back to pixel position (center of tile)
            path.add(0, new Point(current.x * TILE_SIZE + TILE_SIZE / 2, current.y * TILE_SIZE + TILE_SIZE / 2));
            current = current.parent;
        }

        // Remove the starting position from the path (we're already there)
        if (path.size() > 1) {
            path.remove(0);
        }

        return path;
    }

    // Getter for mapInfo
    public GameMap getMapInfo() {
        return mapInfo;
    }

    // Inner class for A* algorithm
    private static class Node {
        int x, y;
        int gCost; // Cost from start to this node
        int hCost; // Heuristic cost from this node to end
        int fCost; // Total cost (gCost + hCost)
        Node parent;

        Node(int x, int y, int gCost, int hCost, Node parent) {
            this.x = x;
            this.y = y;
            this.gCost = gCost;
            this.hCost = hCost;
            this.fCost = gCost + hCost;
            this.parent = parent;
        }
    }

    // Simple point class
    public static class Point {
        public int x, y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }
}