package client.entity;

public class Item extends GameObject {
    private int ownerId;
    private int color;
    private int itemType;
    private int quantity;

    // Used when for drop item
    public Item(int id, String name, int x, int y, int ownerId, int itemType, int color) {
        super(id, name, x, y, GameObjectType.ITEM);
        this.ownerId = ownerId;
        this.itemType = itemType;
        this.color = color;
    }

    public Item(int id, String name, int quantity) {
        super(id, name, 0, 0, GameObjectType.ITEM);
        this.quantity = quantity;
        this.itemType = 4;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public int getColor() {
        return color;
    }

    public int getItemType() {
        return itemType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public void update() {

    }

}