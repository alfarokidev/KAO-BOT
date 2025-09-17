package client.features.autocombat.movement;

import client.entity.Player;
import client.entity.GameObject;

public interface MovementStrategy {
    /**
     * Move player toward target. Return true if reached/in-range.
     */
    boolean move(Player player, GameObject target);
}
