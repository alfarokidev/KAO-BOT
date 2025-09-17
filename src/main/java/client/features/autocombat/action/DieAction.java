package client.features.autocombat.action;


import client.entity.Player;
import client.network.Session;


/**
 * Local die action (useful for simulation/testing).
 */
public class DieAction implements GameAction {
    private final Player player;

    public DieAction(Player player) { this.player = player; }

    @Override
    public boolean execute(Session session) {
        if (player == null) return false;
        player.setHp(0);
        return true;
    }
}
