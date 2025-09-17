package client.utils;



import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.world.GameMap;

public class PathfinderNew {

    private final Logger logger = LoggerFactory.getLogger(Pathfinder.class);
    private final GameMap gameMap;

    // Direction vectors for 8-directional movement
    private static final int[][] DIRECTIONS = {
            { -1, -1 }, { -1, 0 }, { -1, 1 },
            { 0, -1 }, { 0, 1 },
            { 1, -1 }, { 1, 0 }, { 1, 1 }
    };

    // Straight movement directions (4-directional)
    private static final int[][] STRAIGHT_DIRECTIONS = {
            { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 }
    };

    public PathfinderNew(GameMap gameMap) {
        this.gameMap = gameMap;
    }

    /**
     * Find path from start to goal using A* algorithm
     */
    public List<Point> findPath(int startX, int startY, int goalX, int goalY) {
        return findPath(startX, startY, goalX, goalY, true, 10000);
    }

    /**
     * Find path with custom options
     */
    public List<Point> findPath(int startX, int startY, int goalX, int goalY,
            boolean allowDiagonal, int maxIterations) {

        Point start = new Point(startX, startY);
        Point goal = new Point(goalX, goalY);

        // Validate input
        if (!isValidPosition(start) || !isValidPosition(goal)) {
            logger.warn("Invalid start or goal position: start({}, {}), goal({}, {})",
                    startX, startY, goalX, goalY);
            return new ArrayList<>();
        }

        if (!isWalkable(start) || !isWalkable(goal)) {
            logger.warn("Start or goal position is blocked: start({}, {}), goal({}, {})",
                    startX, startY, goalX, goalY);
            return new ArrayList<>();
        }

        // Initialize A* algorithm
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> n.fCost));
        Map<String, Node> allNodes = new HashMap<>();
        Set<String> closedSet = new HashSet<>();

        Node startNode = new Node(start, 0, heuristic(start, goal), null);
        openSet.add(startNode);
        allNodes.put(start.getKey(), startNode);

        int iterations = 0;

        while (!openSet.isEmpty() && iterations < maxIterations) {
            iterations++;

            Node current = openSet.poll();
            String currentKey = current.position.getKey();

            if (closedSet.contains(currentKey)) {
                continue;
            }

            closedSet.add(currentKey);

            // Check if we reached the goal
            if (current.position.equals(goal)) {
                logger.debug("Path found after {} iterations", iterations);
                return reconstructPath(current);
            }

            // Check neighbors
            int[][] directions = allowDiagonal ? DIRECTIONS : STRAIGHT_DIRECTIONS;

            for (int[] dir : directions) {
                int newX = current.position.x + dir[0] * 24; // 24px per tile
                int newY = current.position.y + dir[1] * 24;
                Point neighbor = new Point(newX, newY);
                String neighborKey = neighbor.getKey();

                if (closedSet.contains(neighborKey) || !isWalkable(neighbor)) {
                    continue;
                }

                // Calculate movement cost
                double movementCost = getMovementCost(current.position, neighbor);
                boolean isDiagonal = Math.abs(dir[0]) + Math.abs(dir[1]) == 2;
                double cost = isDiagonal ? 1.414 : 1.0; // sqrt(2) for diagonal

                double tentativeGCost = current.gCost + cost * movementCost;

                Node existingNode = allNodes.get(neighborKey);

                if (existingNode == null) {
                    // Add new node
                    Node newNode = new Node(neighbor, tentativeGCost,
                            heuristic(neighbor, goal), current);
                    openSet.add(newNode);
                    allNodes.put(neighborKey, newNode);
                } else if (tentativeGCost < existingNode.gCost) {
                    // Update existing node with better path
                    openSet.remove(existingNode);
                    existingNode.gCost = tentativeGCost;
                    existingNode.fCost = tentativeGCost + existingNode.hCost;
                    existingNode.parent = current;
                    openSet.add(existingNode);
                }
            }
        }

        logger.warn("No path found after {} iterations", iterations);
        return new ArrayList<>();
    }

    /**
     * Check if position is walkable
     */
    public boolean isWalkable(Point position) {
        return isValidPosition(position) && !gameMap.isBlocked(position.x, position.y);
    }

    /**
     * Check if position is within map bounds
     */
    public boolean isValidPosition(Point position) {
        int tileX = position.x / 24;
        int tileY = position.y / 24;
        return tileX >= 0 && tileX < gameMap.getWidth() &&
                tileY >= 0 && tileY < gameMap.getHeight();
    }

    /**
     * Get movement cost between two positions
     */
    private double getMovementCost(Point from, Point to) {
        int fromType = gameMap.getTileType(from.x, from.y);
        int toType = gameMap.getTileType(to.x, to.y);

        double cost = 1.0;

        // Apply slow tile penalty
        if (fromType == GameMap.T_MAP_SLOW)
            cost += 0.5;
        if (toType == GameMap.T_MAP_SLOW)
            cost += 0.5;

        return cost;
    }

    /**
     * Heuristic function (Euclidean distance)
     */
    private double heuristic(Point a, Point b) {
        double dx = a.x - b.x;
        double dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Reconstruct path from goal node back to start
     */
    private List<Point> reconstructPath(Node goalNode) {
        List<Point> path = new ArrayList<>();
        Node current = goalNode;

        while (current != null) {
            path.add(current.position);
            current = current.parent;
        }

        Collections.reverse(path);
        return path;
    }

    /**
     * Smooth path by removing unnecessary waypoints
     */
    public List<Point> smoothPath(List<Point> path) {
        if (path.size() <= 2)
            return path;

        List<Point> smoothed = new ArrayList<>();
        smoothed.add(path.get(0));

        int current = 0;
        while (current < path.size() - 1) {
            int next = current + 1;

            // Find the furthest point we can reach in a straight line
            while (next < path.size() - 1) {
                if (hasLineOfSight(path.get(current), path.get(next + 1))) {
                    next++;
                } else {
                    break;
                }
            }

            smoothed.add(path.get(next));
            current = next;
        }

        return smoothed;
    }

    /**
     * Check if there's a clear line of sight between two points
     */
    private boolean hasLineOfSight(Point start, Point end) {
        int x0 = start.x / 24;
        int y0 = start.y / 24;
        int x1 = end.x / 24;
        int y1 = end.y / 24;

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int x = x0;
        int y = y0;
        int n = 1 + dx + dy;
        int x_inc = (x1 > x0) ? 1 : -1;
        int y_inc = (y1 > y0) ? 1 : -1;
        int error = dx - dy;

        dx *= 2;
        dy *= 2;

        for (; n > 0; --n) {
            if (gameMap.isBlocked(x * 24, y * 24)) {
                return false;
            }

            if (error > 0) {
                x += x_inc;
                error -= dy;
            } else {
                y += y_inc;
                error += dx;
            }
        }

        return true;
    }

    /**
     * Point class for representing coordinates
     */
    public static class Point {
        public final int x, y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public String getKey() {
            return x + "," + y;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (obj == null || getClass() != obj.getClass())
                return false;
            Point point = (Point) obj;
            return x == point.x && y == point.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "Point(" + x + ", " + y + ")";
        }
    }

    /**
     * Node class for A* algorithm
     */
    private static class Node {
        public Point position;
        public double gCost; // Distance from start
        public double hCost; // Heuristic distance to goal
        public double fCost; // Total cost
        public Node parent;

        public Node(Point position, double gCost, double hCost, Node parent) {
            this.position = position;
            this.gCost = gCost;
            this.hCost = hCost;
            this.fCost = gCost + hCost;
            this.parent = parent;
        }
    }
}