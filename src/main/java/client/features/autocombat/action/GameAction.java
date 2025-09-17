package client.features.autocombat.action;


import client.network.Session;

;

/**
 * Lightweight action interface: actions get access to Session and return success boolean.
 */
public interface GameAction {
    boolean execute(Session session);
}
