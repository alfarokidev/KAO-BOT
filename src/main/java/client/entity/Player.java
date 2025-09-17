package client.entity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import client.network.Session;

public class Player extends GameObject {

    protected int head;
    protected int hair;
    protected int eye;

    private long gold;
    private int gem;

    private byte[] currentLvSkill = new byte[21];

    private Session session;

    private final Map<Integer, Item> inventory = new ConcurrentHashMap<>();

    public Player(int id, String name, int x, int y) {
        super(id, name, x, y, GameObjectType.PLAYER);
    }

    public void setInfo(int head, int hair, int eye) {
        this.head = head;
        this.hair = hair;
        this.eye = eye;
    }

    public long getGold() {
        return gold;
    }

    public void setGold(long gold) {
        this.gold = gold;
    }

    public int getGem() {
        return gem;
    }

    public void setGem(int gem) {
        this.gem = gem;
    }

    @Override
    public void update() {

    }

    public void setSession(Session session) {
        this.session = session;
    }

    public Session getSession() {
        return session;
    }

    public void addItem(Item item) {
        inventory.putIfAbsent(item.getId(), item);
    }

    public Item getItem(int id) {
        return inventory.get(id);
    }

    public void deleteItem(int id) {
        for (Item item : inventory.values()) {
            if (item.getId() == id) {
                inventory.remove(item.getId());
            }
        }
    }

    public Item getHpPotion() {
        int[] hpArr = {2, 1, 0};
        for (int i = 0; i < hpArr.length; i++) {
            Item item;
            if ((item = getItem(hpArr[i])) != null) {
                return item;
            }
        }
        return null;
    }

    public Item getMpPotion() {
        int[] mpArr = {5, 4, 3};
        for (int i = 0; i < mpArr.length; i++) {
            Item item;
            if ((item = getItem(mpArr[i])) != null) {
                return item;
            }
        }
        return null;
    }

    public boolean shouldUseHpPotion() {
        return (getHp() * 100 / getMaxHp()) < 80;
    }

    public void updateSkillLevels(byte[] currentLevels, byte[] plusLevels) {
        this.currentLvSkill = currentLevels;
    }

    public void takeDamage(int damage) {
        if (damage < 0) {
            return;
        }
        hp -= damage;
        if (hp <= 0) {
            hp = 0;
            setAlive(false);
        }

    }

}
