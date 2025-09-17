package client.network.handler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.entity.GameObject;
import client.entity.GameObjectType;
import client.entity.Item;
import client.entity.Monster;
import client.entity.NPC;
import client.entity.Player;
import client.network.Session;
import client.network.protocol.Command;
import client.network.protocol.Message;
import client.services.ClientService;
import client.utils.BotUtils;
import client.world.GameMap;
import client.world.WorldManager;

public class MessageHandler {

    private final Logger logger = LoggerFactory.getLogger(MessageHandler.class);

    public Session session;

    public MessageHandler(Session session) {
        this.session = session;
    }

    public void onMessage(Message m) {

        switch (m.cmd) {
            case Command.LOGIN:
                short size = m.readShort();
                byte[] tableMap = new byte[size];
                for (int i = 0; i < size; i++) {
                    tableMap[i] = m.readByte();
                }
                break;
            case Command.LOGIN_FAIL:
                logger.info(m.readUTF());
                break;
            case Command.LIST_CHAR:
                List<Player> chars = handleReadListCharacter(m);
                Player selectChar;
                if (chars.size() > 0) {
                    selectChar = chars.get(0);
                } else {
                    selectChar = null;
                    logger.info("No character found.");
                    return;
                }
                ClientService.getInstance().selectCharacter(session, selectChar.getId());
                break;
            case Command.MONSTER_INFO:
                handleMonsterInfo(m);
                break;
            case Command.CHAR_INFO:
                handleCharInfo(m);
                break;
            case Command.MAIN_CHAR_INFO:
                handleMainCharInfo(m);
                break;
            case Command.PLAYER_EXIT:
                handlePlayerExit(m);
                break;
            case Command.ITEM_DROP:
                handleItemDrop(m);
                break;
            case Command.DIE_MONSTER:
                handleMonsterDeath(m);
                break;
            case Command.SET_EXP:
                handleSetExp(m);
                break;
            case Command.LEVEL_UP:
                handleLevelUp(m);
                break;
            case Command.CHANGE_MAP:
                handleChangeMap(m);
                break;
            case Command.REMOVE_ACTOR:
                handleRemoveActor(m);
                break;
            case Command.NPC_INFO:
                handleNpcInfo(m);
                break;
            case Command.NEW_NPC_INFO:
                handleNewNpcInfo(m);
                break;
            case Command.OBJECT_MOVE:
                handleObjectMove(m);
                break;
            case Command.GET_ITEM_MAP:
                handleGetItemMap(m);
                break;
            case Command.FIRE_MONSTER:
                handleFireMonster(m);
                break;
            case Command.MONSTER_FIRE:
                handleMonsterFire(m);
                break;
            case Command.DYNAMIC_MENU:
                handleDynamicMenu(m);
                break;
            case Command.DIE_PLAYER:
                handleDiePlayer(m);
                break;
            case Command.UPDATE_CHAR_CHEST:
                handleCharInventory(m, 1);
                break;
            case Command.CHAR_INVENTORY:
                handleCharInventory(m, 2);
                break;
            case Command.USE_POTION:
                handleUsePotion(m);
                break;
            case Command.LOAD_IMAGE:
                handleLoadImage(m);
            default:
            // logger.info("Unhandled message command: {} ({})", m.cmd,
            // CommandUtil.getCommandName(m.cmd));
        }
    }

    private void handleLoadImage(Message m) {
        short num = m.readShort();
        String text = String.valueOf(num);
        byte[] array = new byte[m.readableBytes()];
        m.readBytes(array);

        if (num == 9999) {
            try {
                String capChar = BotUtils.getCapchar(array).trim();
                logger.info("CAPCHAR CODE: " + capChar);

                if (capChar != null && capChar.length() > 0) {

                    for (int i = 0; i < capChar.length(); i++) {
                        String val = String.valueOf(capChar.charAt(i));
                        Message msg = new Message(Command.MONSTER_CAPCHAR);
                        msg.writeByte(Byte.parseByte(val));
                        session.send(msg);
                    }

                } else {
                    GameObject target;
                    if ((target = session.getAutoCombat().getTarget()) != null) {
                        session.send(new Message(Command.MONSTER_INFO).writeShort(target.getId()));
                    }
                }
            } catch (Exception e) {
                logger.error(e.toString());
            }
        }

    }

    private void handleMonsterFire(Message m) {
        try {
            byte operation = m.readByte();
            short objectId = m.readShort();
            Monster monster = WorldManager.getInstance().getMonster(objectId);
            if (monster == null) {
                return;
            }

            if (operation == 1) {
                int hp = m.readInt();
                byte objectType = m.readByte();
                byte size = m.readByte();
                monster.setHp(hp);

                if (size > 0) {
                    for (int i = 0; i < size; i++) {
                        short id = m.readShort();
                        int hpShow = m.readInt();
                        int hpLast = m.readInt();
                        byte monsterSkill = m.readByte();

                        // Effect Skill
                        int effSize = m.readByte();
                        for (int j = 0; j < effSize; j++) {
                            int effTypePlus = m.readByte();
                            int effHpPlus = m.readInt();
                        }

                        Player locaPlayer = session.getPlayer();
                        Player player;
                        if ((player = WorldManager.getInstance().getPlayer(id)) != null
                                && player.getId() == locaPlayer.getId()) {
                            locaPlayer.takeDamage(hpShow);

                        }
                    }

                }
            }

        } catch (Exception e) {
            logger.error("Error handleMonsterFire", e);

        }
    }

    private void handleUsePotion(Message m) {
        try {
            byte objectType = m.readByte();
            short objectId = m.readShort();
            short itemId = m.readShort();

            Player locaPlayer = session.getPlayer();

            Player player;
            if ((player = WorldManager.getInstance().getPlayer(objectId)) != null
                    && player.getId() == locaPlayer.getId()) {
                if (player.getId() == session.getPlayer().getId()) {

                    Item potion = locaPlayer.getItem(itemId);
                    if (potion != null) {
                        potion.setQuantity(potion.getQuantity() - 1);
                        if (potion.getQuantity() <= 0) {
                            locaPlayer.deleteItem(potion.getId());
                        }
                    }

                    byte b2 = m.readByte();
                    switch (b2) {
                        case 0:

                            locaPlayer.setMaxHp(m.readInt());
                            locaPlayer.setHp(m.readInt());
                            m.reader().readInt();
                            break;
                        case 1:

                            locaPlayer.setMaxMp(m.readInt());
                            locaPlayer.setMp(m.readInt());
                            m.reader().readInt();
                            break;
                        case 2:

                    }

                }
            }
        } catch (Exception e) {
            logger.error("Error handleUsePotion", e);
        }
    }

    private void handleCharInventory(Message m, int type) {

        try {
            Player player = session.getPlayer();

            if (type == 1) {
                m.readByte();
            }

            byte operation = m.readByte();
            byte category = m.readByte();

            if (type == 2) {
                player.setGold(m.readLong());
                player.setGem(m.readInt());
            }

            switch (operation) {
                case 0:

                    if (category == 4) {
                        m.readByte();
                        byte size = m.readByte();
                        for (int i = 0; i < size; i++) {
                            short itemId = m.readShort();
                            short quantity = m.readShort();
                            m.readByte();
                            m.readByte();

                            player.addItem(new Item(itemId, "", quantity));
                        }

                    }
                    break;
                case 1:
                    if (category == 4) {
                        m.readByte();
                        short itemId = m.readShort();
                        short quantity = m.readShort();

                        Item item;
                        if ((item = player.getItem(itemId)) != null) {
                            item.setQuantity(quantity);
                        } else {
                            player.addItem(new Item(itemId, "Item_" + itemId, quantity));

                        }

                    }
                default:
                    break;
            }
        } catch (Exception e) {
            logger.error("Error handleCharInventory", e);
        }

    }

    private void handleDiePlayer(Message m) {
        short id = m.readShort();
        short id2 = m.readShort();
        short pointPk = m.readShort();
        byte objectType = m.readByte();

        Player locPlayer = session.getPlayer();
        if (locPlayer != null && locPlayer.getId() == id) {
            locPlayer.setAlive(false);
            logger.info("You are dead!");
        }
    }

    private void handleDynamicMenu(Message m) {
        try {
            short idNpc = m.readShort();
            byte index = m.readByte();
            byte size = m.readByte();

            for (int i = 0; i < size; i++) {
                String name = m.readUTF();
            }
            String tittle = m.readUTF();

        } catch (Exception e) {
            logger.error("Error handleDynamicMenu", e);
        }

    }

    private void handleFireMonster(Message m) {
        try {
            int objectId = m.readShort();
            Monster monster = WorldManager.getInstance().getMonster(objectId);
            if (monster != null) {
                m.readByte();
                int size = m.readByte();
                if (size > 0) {
                    for (int i = 0; i < size; i++) {
                        m.readShort();
                        m.readInt();
                        m.readInt();

                        int sizeA = m.readByte();
                        for (int j = 0; j < sizeA; j++) {
                            m.readByte();
                            m.readInt();
                        }

                    }
                }

                monster.setHp(m.readInt());
                monster.setMp(m.readInt());

                logger.info("Update Monster HP ID: {}, HP: {}", monster.getId(), monster.getHp());
            }

        } catch (Exception e) {
            logger.error("Error handleFireMonster", e);
        }

    }

    private void handleCharInfo(Message m) {

        short id = m.readShort();
        String name = m.readUTF();

        short toX = m.readShort();
        short toY = m.readShort();
        byte clazz = m.readByte();
        byte isBot = m.readByte();
        byte head = m.readByte();
        byte eye = m.readByte();
        byte hair = m.readByte();
        short level = m.readShort();
        int hp = m.readInt();
        int maxHp = m.readInt();
        byte typePk = m.readByte();
        short pointPk = m.readShort();

        Player charInfo = WorldManager.getInstance().getPlayer(id);
        if (charInfo != null) {

            charInfo.setId(id);
            charInfo.setName(name);
            charInfo.setClazz(clazz);
            charInfo.setX(toX);
            charInfo.setY(toY);
            charInfo.setInfo(head, hair, eye);
            charInfo.setLevel(level);
            charInfo.setHp(hp);
            charInfo.setMaxHp(maxHp);

        }
    }

    private List<Player> handleReadListCharacter(Message msg) {
        byte size = msg.readByte();
        List<Player> listChar = new ArrayList<Player>();

        for (int i = 0; i < size; i++) {

            int id = msg.readInt();
            String name = msg.readUTF();
            int head = msg.readByte();
            int hair = msg.readByte();
            int eye = msg.readByte();

            byte wearingSize = msg.readByte();
            byte[] wearing = new byte[12];
            Arrays.fill(wearing, (byte) -1);
            for (int k = 0; k < wearingSize; k++) {
                byte b6 = msg.readByte();
                byte b7 = msg.readByte();
                wearing[b6] = b7;
            }

            int level = msg.readShort();
            int clazz = msg.readByte();

            Player player = new Player(id, name, 0, 0);
            player.setInfo(head, hair, eye);
            player.setClazz(clazz);
            player.setLevel(level);

            listChar.add(player);

        }

        return listChar;
    }

    private void handleObjectMove(Message msg) {

        try {

            while (msg.readableBytes() > 0) {

                // Read object data from server
                byte typeObject = msg.readByte(); // Type: 0=Player, 1=Monster, 2=NPC
                short templateId = msg.readShort(); // Template/Catalogy ID
                short objectId = msg.readShort(); // Object ID
                short newX = msg.readShort(); // New X position
                short newY = msg.readShort(); // New Y position
                byte moveType = msg.readByte(); // Movement type

                if (moveType != 127) {
                    GameObject gameObject = WorldManager.getInstance().get(objectId,
                            GameObjectType.fromCode(typeObject));
                    if (gameObject == null) {
                        switch (typeObject) {
                            case 0:
                                gameObject = new Player(objectId, "player_" + objectId, newX, newY);
                                WorldManager.getInstance().addObject(gameObject);
                                session.send(new Message(Command.CHAR_INFO).writeShort(objectId));
                                break;
                            case 1:
                                gameObject = new Monster(objectId, "mob_" + objectId, newX, newY, templateId);
                                WorldManager.getInstance().addObject(gameObject);
                                session.send(new Message(Command.MONSTER_INFO).writeShort(objectId));

                                break;
                            case 2:
                                gameObject = new NPC(objectId, "npc_" + objectId, newX, newY);
                                WorldManager.getInstance().addObject(gameObject);
                                session.send(new Message(Command.NPC_INFO).writeShort(objectId));
                                break;
                            default:
                                break;
                        }
                    } else {

                        switch (typeObject) {
                            case 0:
                                Player player = session.getPlayer();
                                if (gameObject.getId() == player.getId()) {
                                    // Always update player position
                                    player.setX(newX);
                                    player.setY(newY);
                                } else {
                                    gameObject.setX(newX);
                                    gameObject.setY(newY);
                                }
                                break;
                            case 1:
                            case 2:
                                gameObject.setX(newX);
                                gameObject.setY(newY);
                                break;
                            default:

                        }
                    }
                } else if (moveType == 127) {
                    WorldManager.getInstance().removeObject(objectId);

                }

            }

        } catch (Exception e) {
            // Error handling OBJECT_MOVE message
        }
    }

    private void handleChangeMap(Message msg) {
        try {
            // Parse the CHANGE_MAP message similar to the C# client
            short mapId = msg.readShort();
            int x = (msg.readShort() * 24);
            int y = (msg.readShort() * 24);

            // Read map name
            short idMapMini = msg.readShort();
            String nameMap = msg.readUTF();

            // Read map data
            short mapDataLength = msg.readShort();
            byte[] mapData = null;
            if (mapDataLength > 0) {
                mapData = new byte[mapDataLength];
                msg.readBytes(mapData);
            }

            // Read background info
            byte backgroundType = msg.readByte();
            short backgroundId = -1;
            if (backgroundType >= 0) {
                backgroundId = msg.readShort();
            }

            // Read item map data
            short itemMapLength = msg.readShort();
            byte[] itemMapData = null;
            if (itemMapLength > 0) {
                itemMapData = new byte[itemMapLength];
                msg.readBytes(itemMapData);
            }

            // Read point change data
            byte pointChangeCount = msg.readByte();
            for (int i = 0; i < pointChangeCount; i++) {
                short pointX = msg.readShort();
                short pointY = msg.readShort();
                String pointName = msg.readUTF();
            }

            // Read teleport info
            byte teleportFlag = msg.readByte();

            // Read map Area
            byte mapArea = msg.readByte();

            // Read optional fields (isMapLang and isShowHoiSinh)
            byte isMapLang = 0;
            byte isShowHoiSinh = 0;

            isMapLang = msg.readByte();
            isShowHoiSinh = msg.readByte();

            Player player = session.getPlayer();
            player.setX(x);
            player.setY(y);

            player.setAlive(true);

            // Update map information in bot state
            GameMap mapInfo = new GameMap(mapId, nameMap, mapArea);
            mapInfo.loadMapData(mapData);
            WorldManager.getInstance().setMap(mapInfo);

            logger.info("MapName: {}, ID: {}, Area: {}, Width: {}, Height: {}, NPC: {}",
                    mapInfo.getName(),
                    mapInfo.getId(),
                    mapInfo.getArea(),
                    mapInfo.getWidth(),
                    mapInfo.getHeight(),
                    WorldManager.getInstance().getAllNPCs().size());

            session.send(new Message(Command.OK_CHANGE_MAP));

            if (session != null) {
                session.getAutoCombat().start();
            }

        } catch (Exception e) {
            // Error handling CHANGE_MAP message
        }
    }

    private void handleMonsterInfo(Message msg) {
        try {

            short monsterId = msg.readShort();
            short level = (short) msg.readUnsignedByte();
            short x = msg.readShort();
            short y = msg.readShort();
            int hp = msg.readInt();
            int maxHp = msg.readInt();
            byte skill = msg.readByte();
            int timeReveice = msg.readInt();

            Monster monster = WorldManager.getInstance().getMonster(monsterId);
            if (monster != null) {
                monster.setX(x);
                monster.setY(y);
                monster.setLevel(level);
                monster.setHp(hp);
                monster.setMaxHp(maxHp);
                // Only set monster as alive if it has HP
                monster.setAlive(hp > 0);
                // logger.info("MonsterInfo Update monster: {}", monster.getId());
                if (timeReveice == -3) {
                    String text = msg.readUTF();
                    logger.info("Boss Chapca: {}", text);
                }
            }

        } catch (Exception e) {
            // Error handling MONSTER_INFO message
        }
    }

    private void handleMainCharInfo(Message msg) {
        try {

            short charId = msg.readShort();
            String name = msg.readUTF();

            int hp = msg.readInt();
            int maxHp = msg.readInt();
            int mp = msg.readInt();
            int maxMp = msg.readInt();

            byte head = msg.readByte();
            byte clazz = msg.readByte();
            byte eye = msg.readByte();
            byte hair = msg.readByte();

            Player player = session.getPlayer();
            player.setId(charId);
            player.setName(name);
            player.setHp(hp);
            player.setInfo(head, eye, hair);
            player.setClazz(clazz);
            player.setHp(hp);
            player.setMaxHp(maxHp);
            player.setMp(mp);
            player.setMaxMp(maxMp);

            // MainInfoItem
            byte itemInfoSize = msg.readByte();
            for (int j = 0; j < itemInfoSize; j++) {

                msg.readUnsignedByte(); // id
                msg.readInt(); // value

            }

            player.setLevel(msg.readShort());
            int levelPercentage = msg.readShort();
            int potentialPoint = msg.readShort();
            int skillPoint = msg.readShort();

            // Potential
            short[][] potentialStat = new short[2][4];
            for (int i = 0; i < potentialStat[0].length; i++) {
                potentialStat[0][i] = msg.readShort();
            }

            for (int i = 0; i < potentialStat[0].length; i++) {
                potentialStat[1][i] = msg.readShort();
            }

            byte[] currentLvSkill = new byte[21];
            for (int i = 0; i < 21; i++) {
                currentLvSkill[i] = msg.readByte();

            }
            byte[] plusLvSkill = new byte[21];
            for (int i = 0; i < 21; i++) {
                plusLvSkill[i] = msg.readByte();

            }

            player.updateSkillLevels(currentLvSkill, plusLvSkill);
            int typePk = msg.readByte();
            int pointPk = msg.readShort();
            int maxInventory = msg.readByte();

            // Read clan info
            short iconClan = msg.readShort();
            if (iconClan > 0) {
                int clanId = msg.readInt();
                String clanName = msg.readUTF();
                int position = msg.readByte();
            }

            Message moveData = new Message(Command.OBJECT_MOVE).writeShort(50).writeShort(50);
            session.send(moveData);

            // Save RMS Server
            ClientService.getInstance().saveRmsServer(session, 1, 0, null);
            ClientService.getInstance().saveRmsServer(session, 1, 4, null);
            ClientService.getInstance().saveRmsServer(session, 1, 3, null);
            session.send(new Message(Command.SEND_CMD_SERVER_59));

            logger.info("PlayerInfo: ID: {}, Level: {}", player.getId(), player.getLevel());

        } catch (Exception e) {
            logger.error("Error handling MAIN_CHAR_INFO message", e);
        }
    }

    private void handlePlayerExit(Message msg) {

        short playerId = msg.readShort();

        WorldManager.getInstance().removeObject(playerId);

    }

    private void handleItemDrop(Message msg) {
        try {

            byte itemType = msg.readByte();
            short objectId = msg.readShort();
            msg.readShort();
            short itemID = msg.readShort();
            String itemName = msg.readUTF();

            byte color = 0;
            // Conditional read like in C# client
            if (itemType == 3 || itemType == 4 || itemType == 7) {
                color = msg.readByte();
            }

            short ownerId = msg.readShort();

            GameObject obj = WorldManager.getInstance().get(objectId);
            if (obj != null) {
                Item item = new Item(itemID, itemName, obj.getX(), obj.getY(), ownerId, itemType, color);
                WorldManager.getInstance().addObject(item);
            } else {
                if (ownerId == session.getPlayer().getId()) {
                    obj = session.getPlayer();
                    Item item = new Item(itemID, itemName, obj.getX(), obj.getY(), ownerId, itemType, color);
                    WorldManager.getInstance().addObject(item);
                } else {
                    obj = WorldManager.getInstance().get(ownerId);
                    if (obj != null) {
                        Item item = new Item(itemID, itemName, obj.getX(), obj.getY(), ownerId, itemType, color);
                        WorldManager.getInstance().addObject(item);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("Error handling ITEM_DROP message", e);
        }
    }

    private void handleMonsterDeath(Message msg) {

        short killerId = msg.readShort();
        short monsterId = msg.readShort();

        WorldManager.getInstance().removeObject(monsterId);
        // logger.info("MonsterDeath: Killer: {}, Monster: {}", killerId, monsterId);

    }

    private void handleSetExp(Message msg) {
        int exp = msg.readInt();

    }

    private void handleLevelUp(Message msg) {

    }

    private void handleNpcInfo(Message msg) {
        try {
            // Handle NPC info message
            String chatText = msg.readUTF();
            byte npcType = msg.readByte();

        } catch (Exception e) {
            logger.error("Error handling NPC_INFO message", e);
        }
    }

    private void handleNewNpcInfo(Message msg) {

        short npcId = msg.readShort();
        String name = msg.readUTF();
        int maxHp = msg.readInt();
        int hp = msg.readInt();
        short level = msg.readShort();
        short x = msg.readShort();
        short y = msg.readShort();
        byte head = msg.readByte();
        byte body = msg.readByte();
        String chatText = msg.readUTF();
        short imageId = msg.readShort();

        // Create or update NPC
        GameObject npc = WorldManager.getInstance().getNPC(npcId);
        if (npc != null) {
            npc.setName(name);
            npc.setLevel(level);
            npc.setHp(hp);
            npc.setMaxHp(maxHp);
            npc.setX(x);
            npc.setY(y);
        }

    }

    private void handleRemoveActor(Message msg) {

        byte objectType = msg.readByte();
        short objectId = msg.readShort();

        WorldManager.getInstance().removeObject(objectId);
    }

    private void handleGetItemMap(Message msg) {

        short itemType = msg.readByte();
        short itemId = msg.readShort();
        short playerId = msg.readShort();

        WorldManager.getInstance().removeObject(itemId);

    }

}
