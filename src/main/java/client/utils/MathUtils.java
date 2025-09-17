package client.utils;

import client.entity.GameObject;

public class MathUtils {

    public static double distance(GameObject obj1, GameObject obj2) {
        double dx = obj1.getX() - obj2.getX();
        double dy = obj1.getY() - obj2.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    public static double distance(int x1, int y1, int x2, int y2) {
        int dx = x1 - x2;
        int dy = y1 - y2;
        return Math.sqrt(dx * dx + dy * dy);
    }
}
