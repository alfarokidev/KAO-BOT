package client.features.autocombat.targeting;

import client.entity.Monster;
import client.entity.Player;

import client.features.autocombat.CombatConfig;
import client.network.Session;
import client.utils.MathUtils;
import client.world.WorldManager;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class TargetQueue {
    private final Session session;
    private final CombatConfig config;
    private final TargetValidator validator;
    private final Queue<Monster> queue = new LinkedList<>();

    public TargetQueue(Session session, CombatConfig config, TargetValidator validator) {
        this.session = session;
        this.config = config;
        this.validator = validator;
    }

    public void update() {
        Player player = session.getPlayer();
        if (player == null) {
            queue.clear();
            return;
        }

        List<Monster> sorted = WorldManager.getInstance().getAllMonsters().stream()
                .filter(validator::isTargetViable)
                .filter(validator::isTargetValid)
                .sorted(Comparator.comparingDouble(m -> MathUtils.distance(player, m)))
                .toList();

        queue.clear();
        queue.addAll(sorted);
    }

    public Monster poll() {
        return queue.poll();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
