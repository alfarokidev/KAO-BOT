package client.entity;


// Base class for all game objects
public abstract class GameObject {
    protected int id;
    protected String name;
    protected int x;
    protected int y;
    protected GameObjectType type;
    protected int clazz;
    protected int level;
    protected int hp;
    protected int mp;
    protected int maxHp;
    protected int maxMp;
    protected boolean isAlive;



    public GameObject(int id, String name, int x, int y, GameObjectType type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.x = x;
        this.y = y;
        this.hp = maxHp;
        this.mp = maxMp;


    }



    public void setAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setType(GameObjectType type) {
        this.type = type;
    }

    public void setClazz(int clazz) {
        this.clazz = clazz;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public void setMp(int mp) {
        this.mp = mp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public void setMaxMp(int maxMp) {
        this.maxMp = maxMp;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public GameObjectType getType() {
        return type;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getClazz() {
        return clazz;
    }

    public int getLevel() {
        return level;
    }

    public int getHp() {
        return hp;
    }

    public int getMp() {
        return mp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getMaxMp() {
        return maxMp;
    }



    public abstract void update();
}