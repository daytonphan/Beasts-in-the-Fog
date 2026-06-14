package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import static core.Avatar.avatarSpawn;
import static core.Main.RANDOM;
import static utils.RandomUtils.bernoulli;
import static utils.RandomUtils.uniform;

public class World {
    private static final int minRoomSize = 5;
    private static final int maxRoomSize = 15; //min size of room's sizes, whether it is width or length

    public static List<Room> generate(TETile[][] world, Random random) {
        List<Room> rooms = new ArrayList<>();

        int numberofRooms = 20;
        int attempts = 0;

        while (rooms.size() < numberofRooms && attempts < 10000) {
            //fetches random room dimensions and coordinates
            int roomWidth = uniform(random, minRoomSize, maxRoomSize + 1);
            int roomHeight = uniform(random, minRoomSize, maxRoomSize + 1);
            int x = uniform(random, 1, world.length - roomWidth - 1);
            int y = uniform(random, 1, world[0].length - roomHeight - 1);
            //if area is clear for room
            if (areaClear(world, x, y, roomWidth, roomHeight)) {
                //make the room
                makeRoom(world, x, y, roomWidth, roomHeight);
                //make new room class
                Room newRoom = new Room(x, y, roomWidth, roomHeight);
                if (!rooms.isEmpty()) {
                    connectRooms(world, newRoom, rooms.get(rooms.size() - 1));
                }
                //add the newly created room to list of rooms
                rooms.add(newRoom);

            } else {
                attempts++;
            }
        }
        return rooms;
    }

    public static void checkAllEnts(TETile[][] world, Avatar avatar, List<Zombie> zombies, Key key) {
        Iterator<Zombie> zombiter = zombies.iterator();
        while (zombiter.hasNext()) {
            Zombie zomb = zombiter.next();
            zomb.moveToAv(world, avatar);
            if (zomb.range(avatar) < 1.5 && zomb.avInRange(avatar)) {
                avatar.harmed();
                zombiter.remove();
                world[zomb.x][zomb.y] = Tileset.FLOOR;
            }
        }
    }

    public static List<Zombie> spawnAllZombs(TETile[][] world, List<Room> rooms, int zombieAmtSpawn, Random random, int avatarRoom) {
        List<Zombie> zombs = new ArrayList<>();
        List<Integer> roomIndices = new ArrayList<>();
        for (int i = 0; i < rooms.size(); i++) {
            if (i != avatarRoom) {
                roomIndices.add(i);
            }
        }
        while (zombieAmtSpawn != 0 && !roomIndices.isEmpty()) {
            int d = random.nextInt(roomIndices.size());
            int in = roomIndices.get(d);

            zombs.add(zombieSpawn(world, rooms.get(in)));
            roomIndices.remove(d);
            zombieAmtSpawn -= 1;

        }
        return zombs;
    }
    public static Zombie zombieSpawn(TETile[][] world, Room room) {
        int x = room.centerX();
        int y = room.centerY();
        if (world[x][y] == Tileset.ZOMBIE) {
            x += 1;
        }
        world[x][y] = Tileset.ZOMBIE;
        return new Zombie(x, y);
    }

    private static void connectRooms(TETile[][] world, Room room1, Room room2) {

        int centerXofRoom1 = room1.centerX();
        int centerYofRoom1 = room1.centerY();
        int centerXofRoom2 = room2.centerX();
        int centerYofRoom2 = room2.centerY();
        if (RANDOM.nextBoolean()) {
            horizontalHallway(world, centerXofRoom1, centerXofRoom2, centerYofRoom1);
            verticalHallway(world, centerYofRoom1, centerYofRoom2, centerXofRoom2);
        } else {
            verticalHallway(world, centerYofRoom1, centerYofRoom2, centerXofRoom1);
            horizontalHallway(world, centerXofRoom1, centerXofRoom2, centerYofRoom2);
        }

    }

    private static void horizontalHallway(TETile[][] world, int x1, int x2, int y1) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            world[x][y1] = Tileset.FLOOR;
            if (world[x][y1 - 1] == Tileset.NOTHING) {
                world[x][y1 - 1] = Tileset.WALL;

            }
            if (world[x][y1 + 1] != Tileset.FLOOR) {
                world[x][y1 + 1] = Tileset.WALL;
            }
        }


    }

    private static void verticalHallway(TETile[][] world, int y1, int y2, int x1) {
        for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
            world[x1][y] = Tileset.FLOOR;
            if (world[x1 - 1][y] == Tileset.NOTHING) {
                world[x1 - 1][y] = Tileset.WALL;
            } // create top hallway wall
            if (world[x1 + 1][y] == Tileset.NOTHING || world[x1 + 1][y] == Tileset.WALL) {
                world[x1 + 1][y] = Tileset.WALL; // create bottom hallway wall
            }
        }
    }

    private static void makeRoom(TETile[][] world, int startX, int startY, int width, int height) {
        for (int i = startX; i < startX + width; i++) {
            for (int j = startY; j < startY + height; j++) {
                /*if the current tile is at edge of x-axis of room, make it a wall as well
                    cases: if tile is at edge left | if tile is at edge of world | if tile is at edge right*/
                if (i == startX || i == startX + width - 1 || j == startY || j == startY + height - 1) {
                    world[i][j] = Tileset.WALL;
                    /*if the current tile is at edge of y-axis of room, make it a wall as well
                    cases: if tile is at edge top | if tile is at edge of world | if tile is at edge bottom*/
                } else {
                    world[i][j] = Tileset.FLOOR;
                }
            }
        }
    }



    private static boolean areaClear(TETile[][] world, int x, int y, int width, int height) {
        for (int i = x - 1; i <= x + width; i++) {
            for (int j = y - 1; j <= y + height; j++) {
                if (i < 0 || i >= world.length || j < 0 || j >= world[0].length) {
                    return false;
                }
                if (world[i][j] != Tileset.NOTHING) {
                    return false;
                }
            }
        }
        return true;
    }
}
