package client.auto.hunting;

import client.entity.GameObject;
import client.entity.Player;
import client.utils.MathUtils;

public class AutoCombatService {
    private Player player;

    public GameObject findNearestMonster() {
        return null;
    }

    public boolean isInAttackRange(GameObject target) {
        return MathUtils.distance(player, target) <= getAttackRange();
    }

    public void moveTowards(GameObject target) {
        System.out.println("[Move] Moving closer to monster " + target.getId());
        // TODO: send move packet with Netty
    }

    public void attack(GameObject target) {

    }

    public void loot(GameObject target) {

    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    private int getAttackRange() {
        return 50;
    }
}
