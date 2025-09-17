package client.auto.hunting;

import client.auto.hunting.states.AutoCombatState;
import client.auto.hunting.states.IdleState;
import client.entity.GameObject;

public class AutoCombatController {
    private AutoCombatState state;
    private GameObject target;
    private final AutoCombatService service;

    public AutoCombatController(AutoCombatService service) {
        this.service = service;
        this.state = new IdleState();
    }

    public void update() {
        state.update(this);
    }

    public void setState(AutoCombatState state) {
        this.state = state;
    }

    public void setTarget(GameObject target) {
        this.target = target;
    }

    public GameObject getTarget() {
        return target;
    }

    public AutoCombatService getService() {
        return service;
    }
}
