package client.entity;

public enum GameObjectType {
    PLAYER(0),
    MONSTER(1),
    NPC(2),
    ITEM(3);

    private final int code;

    GameObjectType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static GameObjectType fromCode(int code) {
        return switch (code) {
            case 0 -> PLAYER;
            case 1 -> MONSTER;
            case 2 -> NPC;
            case 3 -> ITEM;
            default -> throw new IllegalArgumentException("Unknown object type: " + code);
        };
    }
}