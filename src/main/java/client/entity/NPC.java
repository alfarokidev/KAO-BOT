package client.entity;

public class NPC extends GameObject {

    public NPC(int id, String name, int x, int y) {
        super(id, name, x, y, GameObjectType.NPC);
    }

    @Override
    public void update() {

    }

}
