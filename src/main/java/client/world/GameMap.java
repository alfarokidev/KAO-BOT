package client.world;

import java.io.DataInputStream;
import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameMap {

    private final Logger logger = LoggerFactory.getLogger(GameMap.class);
    private int id;
    private int idTile;
    private String name;
    private byte area;
    private boolean isInCity;
    private int width;
    private int height;
    private int maxWidth;
    private int maxHeight;

    public int[] mapType; // Collision data: 0=normal, 1=blocked/stand, 2=slow

    public int fWater;
    public int fStand;
    public int fStartWater;
    public int fEndWater;

    public static final int T_MAP_NORMAL = 0;
    public static final int T_MAP_STAND = 1;
    public static final int T_MAP_SLOW = 2;

    public GameMap() {
        this.id = -1;
        this.idTile = -1;
        this.name = "";
        this.area = 0;
        this.isInCity = false;
        this.width = 0;
        this.height = 0;
        this.mapType = new int[0];
    }

    public GameMap(int id, String name, byte type) {
        this.id = id;
        this.name = name;
        this.area = type;
        this.isInCity = isCityMap(id);
        this.width = 0;
        this.height = 0;
        this.mapType = new int[0];
    }

    // Set map dimensions and collision data
    public void setMapData(int width, int height, int[] mapType) {
        this.width = width;
        this.height = height;
        this.mapType = mapType;
    }

    // Check if position is blocked
    public boolean isBlocked(int x, int y) {
        if (mapType == null || width <= 0 || height <= 0) {
            // logger.debug("Map data not available: mapType={}, width={}, height={}",
            // (mapType != null), width, height);
            return false; // If no map data, assume it's walkable
        }

        int tileX = x / 24; // Assuming 24px per tile
        int tileY = y / 24;

        if (tileX < 0 || tileX >= width || tileY < 0 || tileY >= height) {
            // logger.debug("Position ({}, {}) is out of bounds: tile ({}, {}), map size
            // ({}, {})",
            // x, y, tileX, tileY, width, height);
            return true; // Out of bounds is considered blocked
        }

        int index = tileY * width + tileX;
        if (index >= mapType.length) {
            // logger.debug("Position ({}, {}) index {} is out of mapType array
            // (length={})",
            // x, y, index, mapType.length);
            return true;
        }

        // 1 = blocked/stand, 0 = normal, 2 = slow
        boolean blocked = mapType[index] == T_MAP_STAND;
        // logger.debug("Position ({}, {}) tile ({}, {}) index {} type {} blocked: {}",
        // x, y, tileX, tileY, index, mapType[index], blocked);
        return blocked;
    }

    // Get tile type at position
    public int getTileType(int x, int y) {
        if (mapType == null || width <= 0 || height <= 0) {
            return T_MAP_NORMAL;
        }

        int tileX = x / 24; // Assuming 24px per tile
        int tileY = y / 24;

        if (tileX < 0 || tileX >= width || tileY < 0 || tileY >= height) {
            return T_MAP_STAND; // Out of bounds is considered blocked
        }

        int index = tileY * width + tileX;
        if (index >= mapType.length) {
            return T_MAP_STAND;
        }

        return mapType[index];
    }

    // Determine if map is a city based on map ID
    private boolean isCityMap(int mapId) {
        // Based on the C# client code analysis, certain maps are cities
        // You may need to adjust this based on your specific game maps
        switch (mapId) {
            case 0: // Main city
                return true;
            case 1:
                return true;
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
                return false;
            case 19: // Another city map (based on effect initialization in C# code)
                return true;
            default:
                return false;
        }
    }

    public void loadMapData(byte[] mapData) throws IOException {
        if (mapData == null || mapData.length == 0) {
            logger.warn("Empty or null map data received");
            return;
        }

        DataInputStream is = new DataInputStream(new java.io.ByteArrayInputStream(mapData));

        width = is.readByte();
        height = is.readByte();
        int id = is.readByte();

        logger.info("Map data loaded: width=" + width + ", height=" + height + ", id=" + id);
        if (idTile != id) {
            idTile = id;

            fWater = is.read();
            fStand = is.read();

            if (isNewTile()) {
                configureTile(idTile);
            }
        }

        logger.info("Expecting " + (width * height) + " tiles, data length=" + mapData.length + ", available="
                + is.available());

        this.maxWidth = this.width * 24;
        this.maxHeight = this.height * 24;
        this.mapType = new int[this.width * this.height];
        for (int i = 0; i < width * height; i++) {
            if (is.available() <= 0) {
                logger.error("Unexpected end of stream while reading tile data at index {}", i);
                break;
            }

            byte b = is.readByte();
            if (idTile <= 9) {
                if ((int) b >= this.fStand || (int) b == 0) {
                    this.mapType[i] = 1;
                } else if ((int) b >= this.fWater) {
                    this.mapType[i] = 2;
                } else {
                    this.mapType[i] = 0;
                }
            } else {

                if ((int) b >= this.fStand || (int) b == 0) {
                    this.mapType[i] = 1;
                } else {
                    this.mapType[i] = 0;
                }
            }
        }
    }

    private void configureTile(int idTile) {
        switch (idTile) {
            case 9 -> {
                fWater = 127;
                fStand = 19;
                fStartWater = 19;
                fEndWater = 26;
            }
            case 10 -> {
                fWater = 127;
                fStand = 5;
                fStartWater = 4;
                fEndWater = 25;
            }
            case 11 -> {
                fWater = 127;
                fStand = 21;
                fStartWater = 20;
                fEndWater = 37;
            }
            case 12 -> {
                fWater = 127;
                fStand = 34;
                fStartWater = 35;
                fEndWater = 44;
            }
            case 13 -> {
                fWater = 0;
                fStand = 47;
                fStartWater = 0;
                fEndWater = 0;
            }
            case 14 -> {
                fWater = 0;
                fStand = 26;
                fStartWater = 0;
                fEndWater = 0;
            }
            case 15 -> {
                fWater = 0;
                fStand = 9;
                fStartWater = 0;
                fEndWater = 0;
            }
            case 16 -> {
                fWater = 0;
                fStand = 42;
                fStartWater = 0;
                fEndWater = 0;
            }
        }
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public byte getArea() {
        return area;
    }

    public boolean isInCity() {
        return isInCity;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int[] getMapType() {
        return mapType;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setArea(byte area) {
        this.area = area;
    }

    public void setInCity(boolean inCity) {
        this.isInCity = inCity;
    }

    public boolean isNewTile() {
        return idTile >= 9;
    }

}
