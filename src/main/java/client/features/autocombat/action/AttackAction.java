package client.features.autocombat.action;



import client.entity.Monster;
import client.entity.Player;
import client.network.Session;
import client.network.protocol.Command;
import client.network.protocol.Message;

import client.world.WorldManager;

/**
 * Sends attack packet for the current target (idempotent safe).
 */
public class AttackAction implements GameAction {
    private final Monster target;
    private final Player player;

    public AttackAction(Player player, Monster target) {
        this.player = player;
        this.target = target;
    }

    @Override
    public boolean execute(Session session) {
        if (player == null || target == null) return false;
        Monster worldTarget = WorldManager.getInstance().getMonster(target.getId());
        if (worldTarget == null || !worldTarget.isAlive()) return false;

        double dx = worldTarget.getX() - player.getX();
        double dy = worldTarget.getY() - player.getY();
        double dist = Math.sqrt(dx*dx + dy*dy);

        // NOTE: we don't have config here, outer system should check range
        Message m = new Message(Command.FIRE_MONSTER);
        m.writeByte((byte)0).writeByte((byte)1).writeShort((short)worldTarget.getId());
        if (session != null) session.send(m);
        return true;
    }
}
