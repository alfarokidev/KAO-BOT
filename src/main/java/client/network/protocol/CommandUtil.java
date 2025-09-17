package client.network.protocol;

import java.util.HashMap;
import java.util.Map;

public class CommandUtil {

    private static final Map<Byte, String> byteToNameMap = new HashMap<>();

    static {
        // ================= Client to Server =================
        byteToNameMap.put(Command.LOGIN, "LOGIN");
        byteToNameMap.put(Command.OBJECT_MOVE, "OBJECT_MOVE");
        byteToNameMap.put(Command.CHAR_INFO, "CHAR_INFO");
        byteToNameMap.put(Command.FIRE_PK, "FIRE_PK");
        byteToNameMap.put(Command.MONSTER_INFO, "MONSTER_INFO");
        byteToNameMap.put(Command.FIRE_MONSTER, "FIRE_MONSTER");
        byteToNameMap.put(Command.USE_ITEM, "USE_ITEM");
        byteToNameMap.put(Command.OK_CHANGE_MAP, "OK_CHANGE_MAP");
        byteToNameMap.put(Command.SELECT_CHAR, "SELECT_CHAR");
        byteToNameMap.put(Command.CREATE_CHAR, "CREATE_CHAR");
        byteToNameMap.put(Command.DELETE_ITEM, "DELETE_ITEM");
        byteToNameMap.put(Command.GET_ITEM_MAP, "GET_ITEM_MAP");
        byteToNameMap.put(Command.ITEM_MORE_INFO, "ITEM_MORE_INFO");
        byteToNameMap.put(Command.ADD_BASE_SKILL_POINT, "ADD_BASE_SKILL_POINT");
        byteToNameMap.put(Command.NPC_INFO, "NPC_INFO");
        byteToNameMap.put(Command.BUY_ITEM, "BUY_ITEM");
        byteToNameMap.put(Command.CHAT_POPUP, "CHAT_POPUP");
        byteToNameMap.put(Command.GET_ITEM_TEMPLATE, "GET_ITEM_TEMPLATE");
        byteToNameMap.put(Command.GO_HOME, "GO_HOME");
        byteToNameMap.put(Command.USE_POTION, "USE_POTION");
        byteToNameMap.put(Command.CHAT_TAB, "CHAT_TAB");
        byteToNameMap.put(Command.FRIEND, "FRIEND");
        byteToNameMap.put(Command.BUY_SELL, "BUY_SELL");
        byteToNameMap.put(Command.REGISTER, "REGISTER");
        byteToNameMap.put(Command.BUFF, "BUFF");
        byteToNameMap.put(Command.PK, "PK");
        byteToNameMap.put(Command.UPDATE_PET_CONTAINER, "UPDATE_PET_CONTAINER");
        byteToNameMap.put(Command.PET_EAT, "PET_EAT");
        byteToNameMap.put(Command.PARTY, "PARTY");
        byteToNameMap.put(Command.OTHER_PLAYER_INFO, "OTHER_PLAYER_INFO");
        byteToNameMap.put(Command.CHANGE_AREA, "CHANGE_AREA");
        byteToNameMap.put(Command.QUEST, "QUEST");
        byteToNameMap.put(Command.REQUEST_AREA, "REQUEST_AREA");
        byteToNameMap.put(Command.SAVE_RMS_SERVER, "SAVE_RMS_SERVER");
        byteToNameMap.put(Command.SET_PAGE, "SET_PAGE");
        byteToNameMap.put(Command.CHAT_NPC, "CHAT_NPC");
        byteToNameMap.put(Command.UPDATE_CHAR_CHEST, "UPDATE_CHAR_CHEST");
        byteToNameMap.put(Command.REBUILD_ITEM, "REBUILD_ITEM");
        byteToNameMap.put(Command.THACH_DAU, "THACH_DAU");
        byteToNameMap.put(Command.CLAN, "CLAN");
        byteToNameMap.put(Command.CHAT_WORLD, "CHAT_WORLD");
        byteToNameMap.put(Command.REPLACE_ITEM, "REPLACE_ITEM");
        byteToNameMap.put(Command.REBUILD_WING, "REBUILD_WING");
        byteToNameMap.put(Command.ARENA, "ARENA");
        byteToNameMap.put(Command.SEND_CMD_SERVER_59, "SEND_CMD_SERVER_59");
        byteToNameMap.put(Command.SEND_CMD_SERVER_61, "SEND_CMD_SERVER_61");
        byteToNameMap.put(Command.SEND_CMD_SERVER_MINUS_56, "SEND_CMD_SERVER_MINUS_56");

        // ================= Server to Client =================
        byteToNameMap.put(Command.LOGIN_FAIL, "LOGIN_FAIL");
        byteToNameMap.put(Command.MAIN_CHAR_INFO, "MAIN_CHAR_INFO");
        byteToNameMap.put(Command.PLAYER_EXIT, "PLAYER_EXIT");
        byteToNameMap.put(Command.MONSTER_FIRE, "MONSTER_FIRE");
        byteToNameMap.put(Command.CHANGE_MAP, "CHANGE_MAP");
        byteToNameMap.put(Command.LIST_CHAR, "LIST_CHAR");
        byteToNameMap.put(Command.CHAR_WEARING, "CHAR_WEARING");
        byteToNameMap.put(Command.CHAR_INVENTORY, "CHAR_INVENTORY");
        byteToNameMap.put(Command.DIE_MONSTER, "DIE_MONSTER");
        byteToNameMap.put(Command.ITEM_DROP, "ITEM_DROP");
        byteToNameMap.put(Command.ITEM_TEMPLATE, "ITEM_TEMPLATE");
        byteToNameMap.put(Command.CATALOG_MONSTER, "CATALOG_MONSTER");
        byteToNameMap.put(Command.LIST_SKILL, "LIST_SKILL");
        byteToNameMap.put(Command.SET_EXP, "SET_EXP");
        byteToNameMap.put(Command.LEVEL_UP, "LEVEL_UP");
        byteToNameMap.put(Command.SKILL_COOLDOWN, "SKILL_COOLDOWN");
        byteToNameMap.put(Command.QUEST_LIST, "QUEST_LIST");
        byteToNameMap.put(Command.INFO_FROM_SERVER, "INFO_FROM_SERVER");
        byteToNameMap.put(Command.DIE_PLAYER, "DIE_PLAYER");
        byteToNameMap.put(Command.EFF_PLUS_TIME, "EFF_PLUS_TIME");
        byteToNameMap.put(Command.INFO_EASY_SERVER, "INFO_EASY_SERVER");
        byteToNameMap.put(Command.UPDATE_STATUS_AREA, "UPDATE_STATUS_AREA");
        byteToNameMap.put(Command.LIST_SERVER, "LIST_SERVER");
        byteToNameMap.put(Command.LIST_PLAYER_PK, "LIST_PLAYER_PK");
        byteToNameMap.put(Command.PLAYER_SUCKHOE, "PLAYER_SUCKHOE");
        byteToNameMap.put(Command.NAME_SERVER, "NAME_SERVER");
        byteToNameMap.put(Command.X2_XP, "X2_XP");
        byteToNameMap.put(Command.DELETE_RMS, "DELETE_RMS");
        byteToNameMap.put(Command.HELP_FROM_SERVER, "HELP_FROM_SERVER");
        byteToNameMap.put(Command.UPDATE_HP_NPC, "UPDATE_HP_NPC");
        byteToNameMap.put(Command.SHOW_NUM_EFF, "SHOW_NUM_EFF");
        byteToNameMap.put(Command.EFF_SERVER, "EFF_SERVER");
        byteToNameMap.put(Command.EFF_WEATHER, "EFF_WEATHER");
        byteToNameMap.put(Command.OPEN_BOX, "OPEN_BOX");
        byteToNameMap.put(Command.PET_ATTACK, "PET_ATTACK");
        byteToNameMap.put(Command.MONSTER_DETONATE, "MONSTER_DETONATE");
        byteToNameMap.put(Command.MONSTER_SKILL_INFO, "MONSTER_SKILL_INFO");
        byteToNameMap.put(Command.PET_GAIN_XP, "PET_GAIN_XP");
        byteToNameMap.put(Command.REMOVE_ACTOR, "REMOVE_ACTOR");

        // ================= Special Commands =================
        byteToNameMap.put(Command.MONSTER_CAPCHAR, "MONSTER_CAPCHAR");
        byteToNameMap.put(Command.DYNAMIC_MENU, "DYNAMIC_MENU");
        byteToNameMap.put(Command.DIALOG_MORE_OPTION_SERVER, "DIALOG_MORE_OPTION_SERVER");
        byteToNameMap.put(Command.DIALOG_SERVER, "DIALOG_SERVER");
        byteToNameMap.put(Command.NEW_NPC_INFO, "NEW_NPC_INFO");
        byteToNameMap.put(Command.LOAD_IMAGE_DATA_AUTO_EFF, "LOAD_IMAGE_DATA_AUTO_EFF");
        byteToNameMap.put(Command.NPC_BIG, "NPC_BIG");
        byteToNameMap.put(Command.LOAD_IMAGE, "LOAD_IMAGE");
        byteToNameMap.put(Command.LOAD_IMAGE_DATA_PART_CHAR, "LOAD_IMAGE_DATA_PART_CHAR");
        byteToNameMap.put(Command.NAP_TIEN, "NAP_TIEN");
        byteToNameMap.put(Command.CHECK_UPDATE_DATA, "CHECK_UPDATE_DATA");
        byteToNameMap.put(Command.NAP_DIAMOND, "NAP_DIAMOND");
        byteToNameMap.put(Command.UPDATE_DATA, "UPDATE_DATA");
        byteToNameMap.put(Command.GOOGLE_PURCHASE_MESSAGE, "GOOGLE_PURCHASE_MESSAGE");
        byteToNameMap.put(Command.NOKIA_PURCHASE_MESSAGE, "NOKIA_PURCHASE_MESSAGE");
        byteToNameMap.put(Command.MINI_GAME, "MINI_GAME");
        byteToNameMap.put(Command.IN_APP_PURCHASE, "IN_APP_PURCHASE");
        byteToNameMap.put(Command.STATUS_ARENA, "STATUS_ARENA");
        byteToNameMap.put(Command.MARKKILLER, "MARKKILLER");
        byteToNameMap.put(Command.SERVER_ADD_NPC, "SERVER_ADD_NPC");
        byteToNameMap.put(Command.USE_MOUNT, "USE_MOUNT");
        byteToNameMap.put(Command.USE_SHIP, "USE_SHIP");
        byteToNameMap.put(Command.LAST_LOGIN, "LAST_LOGIN");
        byteToNameMap.put(Command.KHAM_NGOC, "KHAM_NGOC");
        byteToNameMap.put(Command.COMPETITION, "COMPETITION");
        byteToNameMap.put(Command.MUA_BAN, "MUA_BAN");
        byteToNameMap.put(Command.INFO_MI_NUONG, "INFO_MI_NUONG");
        byteToNameMap.put(Command.UPDATE_INFO_CLAN_HOLD, "UPDATE_INFO_CLAN_HOLD");
        byteToNameMap.put(Command.HOP_RAC, "HOP_RAC");
        byteToNameMap.put(Command.GET_MATERIAL_TEMPLATE, "GET_MATERIAL_TEMPLATE");
        byteToNameMap.put(Command.USE_MATERIAL, "USE_MATERIAL");
        byteToNameMap.put(Command.FILL_REC_UPDATE_TIME, "FILL_REC_UPDATE_TIME");
        byteToNameMap.put(Command.GET_NAP_STORE_APPLE, "GET_NAP_STORE_APPLE");
    }

    public static String getCommandName(byte value) {
        return byteToNameMap.getOrDefault(value, "UNKNOWN_COMMAND: " + value);
    }
}