package client.entity;

public class Monster extends GameObject {

    protected int typeMonster;

    public Monster(int id, String name, int x, int y, int typeMonster) {
        super(id, name, x, y, GameObjectType.MONSTER);
        this.typeMonster = typeMonster;
    }

    public int getTypeMonster() {
        return typeMonster;
    }

    @Override
    public void update() {

    }

}
