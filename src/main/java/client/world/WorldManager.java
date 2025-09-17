package client.world;

import java.util.Map;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

import client.entity.GameObject;
import client.entity.GameObjectType;
import client.entity.Item;
import client.entity.Monster;
import client.entity.NPC;
import client.entity.Player;

// Singleton WorldManager
public class WorldManager {

    private static final WorldManager INSTANCE = new WorldManager();

    private final Map<Integer, GameObject> objects = new ConcurrentHashMap<>();

    private final Map<Integer, Player> players = new ConcurrentHashMap<>();
    private final Map<Integer, Monster> monsters = new ConcurrentHashMap<>();
    private final Map<Integer, NPC> npcs = new ConcurrentHashMap<>();
    private final Map<Integer, Item> items = new ConcurrentHashMap<>();
    private final Object lock = new Object();
    private GameMap map;

    public GameMap getMap() {
        return map;
    }

    public void setMap(GameMap map) {
        this.map = map;
    }

    private WorldManager() {
    }

    public static WorldManager getInstance() {
        return INSTANCE;
    }

    public GameObject get(int id) {
        return objects.get(id);
    }

    public GameObject getByName(String name) {
        for (GameObject obj : objects.values()) {
            if (obj.getName().equals(name)) {
                return obj;
            }
        }
        return null;
    }

    public GameObject get(int id, GameObjectType type) {
        return switch (type) {
            case PLAYER -> players.get(id);
            case MONSTER -> monsters.get(id);
            case NPC -> npcs.get(id);
            case ITEM -> items.get(id);
        };
    }

    public void addObject(GameObject obj) {
        synchronized (lock) {
            objects.put(obj.getId(), obj);

            // also add to correct sub-map
            switch (obj.getType()) {
                case PLAYER -> players.put(obj.getId(), (Player) obj);
                case MONSTER -> monsters.put(obj.getId(), (Monster) obj);
                case NPC -> npcs.put(obj.getId(), (NPC) obj);
                case ITEM -> items.put(obj.getId(), (Item) obj);
                default -> throw new IllegalArgumentException("Unexpected value: " + obj.getType());
            }
        }
    }

    public void removeObject(int id) {
        synchronized (lock) {
            GameObject obj = objects.remove(id);
            if (obj != null) {
                switch (obj.getType()) {
                    case PLAYER -> players.remove(id);
                    case MONSTER -> monsters.remove(id);
                    case NPC -> npcs.remove(id);
                    case ITEM -> items.remove(id);
                    default -> throw new IllegalArgumentException("Unexpected value: " + obj.getType());
                }
            }
        }
    }

    public void removeObject(GameObject obj) {
        if (obj != null) {
            removeObject(obj.getId());
        }
    }

    // ===== Players =====
    public void addPlayer(Player player) {
        players.putIfAbsent(player.getId(), player);
    }

    public Player getPlayer(int id) {
        return players.get(id);
    }

    public void removePlayer(int id) {
        players.remove(id);
    }

    public Collection<Player> getAllPlayers() {
        return players.values();
    }

    // ===== Monsters =====
    public void addMonster(Monster monster) {
        monsters.putIfAbsent(monster.getId(), monster);
    }

    public Monster getMonster(int id) {
        return monsters.get(id);
    }

    public void removeMonster(int id) {
        monsters.remove(id);
    }

    public Collection<Monster> getAllMonsters() {
        return monsters.values();
    }

    // ===== NPCs =====
    public void addNPC(NPC npc) {
        npcs.putIfAbsent(npc.getId(), npc);
    }

    public NPC getNPC(int id) {
        return npcs.get(id);
    }

    public void removeNPC(int id) {
        npcs.remove(id);
    }

    public Collection<NPC> getAllNPCs() {
        return npcs.values();
    }

    // ===== Items =====
    public void addItem(Item item) {
        items.putIfAbsent(item.getId(), item);
    }

    public Item getItem(int id) {
        return items.get(id);
    }

    public void removeItem(int id) {
        items.remove(id);
    }

    public Collection<Item> getAllItems() {
        return items.values();
    }

    public Collection<GameObject> getAllIObject() {
        return objects.values();
    }

    // ===== Utilities =====
    public void clearWorld() {
        System.out.println("Clearing world objects...");
        int totalObjects = objects.size();
        objects.clear();
        players.clear();
        monsters.clear();
        npcs.clear();
        items.clear();
        System.out.println("Cleared " + totalObjects + " world objects");
    }

}