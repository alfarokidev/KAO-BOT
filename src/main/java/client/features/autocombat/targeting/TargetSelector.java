package client.features.autocombat.targeting;

import client.entity.GameObject;
import client.entity.Monster;

/**
 * Responsible for selecting the next valid target from a queue.
 */
public record TargetSelector(TargetValidator validator) {

    public GameObject selectNextTarget(TargetQueue queue) {
        while (!queue.isEmpty()) {
            Monster m = queue.poll();
            if (m != null && validator.isTargetValid(m))
                return m;
        }
        return null;
    }
}
