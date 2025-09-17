package client.features.autocombat;

import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.entity.Item;
import client.entity.Player;
import client.network.Session;
import client.network.protocol.Command;
import client.network.protocol.Message;
import client.utils.MathUtils;
import client.world.WorldManager;

public class AutoLootSystem {

    private static final Logger logger = LoggerFactory.getLogger(AutoLootSystem.class);

    private final Session session;
    private final CombatConfig config;
    private long lastLootTime = 0;
    private static final long LOOT_COOLDOWN_MS = 150; // 500ms between loot attempts
    private int pickUpCount = 0;
    private int lastPickUpId = -1;

    public AutoLootSystem(Session session, CombatConfig config) {
        this.session = session;
        this.config = config;
    }

    /**
     * Process auto-loot logic - check for nearby items and pick them up
     */
    public void processAutoLoot() {
        // Check cooldown to prevent spamming loot requests
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastLootTime < LOOT_COOLDOWN_MS) {
            return;
        }

        Player player = session.getPlayer();
        if (player == null) {
            return;
        }

        // Get all items in the world
        Collection<Item> items = WorldManager.getInstance().getAllItems();

        for (Item item : items) {

            // Check if item is within pickup range
            if (isItemInRange(player, item)) {
                // Check if item should be picked up based on config
                if (shouldPickupItem(item)) {
                    // Send pickup request
                    pickupItem(item);
                    lastLootTime = currentTime;

                    pickUpCount++;
                    lastPickUpId = item.getId();

                    if (lastPickUpId == item.getId() && pickUpCount > 5) {
                        pickUpCount = 0;
                        WorldManager.getInstance().removeItem(item.getId());
                    }
                    logger.info("Picked up item: {}", item.getName());
                    // Only pick up one item per cycle to avoid spam

                }
            }
        }
    }

    /**
     * Check if item is within pickup range
     */
    private boolean isItemInRange(Player player, Item item) {

        return MathUtils.distance(player, item) <= config.getPickupRange();
    }

    /**
     * Determine if an item should be picked up based on configuration
     */
    private boolean shouldPickupItem(Item item) {

        switch (item.getItemType()) {
            case 3: // Regular items
                return config.isPickupItems() && item.getColor() > 1;
            case 4: // Potions
                return config.isPickupPotions();
            case 5: // Quest items
                return config.isPickupQuestItems();
            case 7: // Materials
                return config.isPickupMaterials();
            default:
                return false;
        }
    }

    /**
     * Send pickup request for an item
     */
    private void pickupItem(Item item) {

        session.send(new Message(Command.GET_ITEM_MAP)
                .writeShort((short) item.getId())
                .writeByte((byte) item.getItemType()));
    }
}
