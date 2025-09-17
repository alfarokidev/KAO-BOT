package client.features.autocombat.action;



import client.entity.Monster;
import client.entity.Player;

import client.network.Session;
import client.network.protocol.Command;
import client.network.protocol.Message;

/**
 * MoveAction that simply sends a move to a position (used rarely—movement system should handle pathing).
 */
public class MoveAction implements GameAction {
    private final Player player;
    private final Monster target;

    public MoveAction(Player player, Monster target) {
        this.player = player;
        this.target = target;
    }

    @Override
    public boolean execute(Session session) {
        if (player == null || target == null) return false;
        Message m = new Message(Command.OBJECT_MOVE);
        m.writeShort((short) target.getX()).writeShort((short) target.getY());
        if (session != null) session.send(m);
        player.setX(target.getX());
        player.setY(target.getY());
        return true;
    }
}
