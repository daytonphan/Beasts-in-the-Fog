package core;

import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Out;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.*;
import java.io.File;

import static core.Avatar.*;
import static core.World.*;
import static edu.princeton.cs.algs4.StdDraw.*;

public class Main {
    public static final int WORLD_HEIGHT = 38;
    public static final int WORLD_WIDTH = 70;
    private static final long SEED = 5071832409517141899L;
    public static final Random RANDOM = new Random(SEED);
    private static final String SAVE_FILE = "savefile.txt";
    private static final String HEALTH_FILE = "health.txt";
    private static final String AVATAR_FILE = "avatarRoom.txt";
    private static final String AVATAR_IMAGE_FILE = "avatarImage.txt";
    public static boolean customAvatar = false;


    private static int zombsAmt = 5;
    private static boolean sightEnabled = true;

    public static void main(String[] args) {
        int w_height = WORLD_HEIGHT;
        int w_width = WORLD_WIDTH;

        Random rand;
        List<Room> rooms;
        int avatarRoom;
        Avatar avatar = null;
        List<Zombie> zombies = List.of();
        Key key = null;

        TERenderer ter = new TERenderer();
        ter.initialize(70, 40);
        TETile[][] world = new TETile[w_width][w_height];
        fillWithNothing(world);

        //generate() returns Avatar class so we can make this avatar class and pass it into Avatar variable
        //then we use this Avatar variable and pass it into our Move commands

        StringBuilder keyHistory = new StringBuilder();
        StringBuilder seedNumber = new StringBuilder();
        int text = 0;
        int state = 0; // 0: main menu, 1: seed screen, 2: 2D world
        int avatarRoomSaved = 0;

        //handles cases
        char c;

        //string d is only used so we know what character is being pressed
        String d = "";
        boolean colon = false;

        while (true) {
            if (state == 0) {
                mainMenu();
                if (StdDraw.hasNextKeyTyped()) {
                    c = StdDraw.nextKeyTyped();
                    c = Character.toLowerCase(c);
                    if (c == 'n') {
                        keyHistory = new StringBuilder();
                        keyHistory.append('n');
                        state = 1;
                    } else if (c == 'l') {
                        keyHistory = new StringBuilder(loadKeyHistory());
                        int savedHealth = loadHealth();
                        int[] avatarLocation = loadAvatarLocation(); // load avatar (x, y)
                        TETile[][] loadedWorld = loadWorld(); // load world

                        for (int x = 0; x < loadedWorld.length; x++) {
                            for (int y = 0; y < loadedWorld[0].length; y++) {
                                world[x][y] = loadedWorld[x][y];
                            }
                        }

                        avatar = new Avatar(avatarLocation[0], avatarLocation[1]);
                        avatar.healthbar = savedHealth;


                        world[avatar.x][avatar.y] = Tileset.AVATAR;

                        List<Zombie> loadedZombies = new ArrayList<>();
                        for (int x = 0; x < world.length; x++) {
                            for (int y = 0; y < world[0].length; y++) {
                                if (world[x][y] != null && world[x][y].description().equals("zombie")) {
                                    loadedZombies.add(new Zombie(x, y));
                                }
                            }
                        }
                        zombies = loadedZombies;
                        loadCustomAvatar();

                        state = 2;
                        StdDraw.clear();
                        if (sightEnabled) {
                            renderFog(world, avatar);
                        } else {
                            renderCustomFrame(world, avatar);
                        }
                        StdDraw.setPenColor(StdDraw.WHITE);
                        drawHUD(d, avatar, world);
                        StdDraw.show();


                    } else if (c == 'q') {
                        System.exit(0);
                    } else if (c == 'c') {
                        customizeAvatar();
                    }
                }
            } else if (state == 1) {
                genSeed(keyHistory.substring(1));
                if (StdDraw.hasNextKeyTyped()) {
                    c = StdDraw.nextKeyTyped();
                    c = Character.toLowerCase(c);
                    if (Character.isDigit(c)) {
                        seedNumber.append(c);
                        keyHistory.append(c);
                    } else if (c == 's') {
                        long longSeed = Long.parseLong(seedNumber.toString());
                        fillWithNothing(world);
                        rand = new Random(longSeed);

                        rooms = generate(world, rand);
                        //keeps track of the room index the avatar is spawned in
                        avatarRoomSaved = rand.nextInt(1, rooms.size());
                        avatar = avatarSpawn(world, rooms.get(avatarRoomSaved).centerX(), rooms.get(avatarRoomSaved).centerY());
                        zombies = spawnAllZombs(world, rooms, zombsAmt, rand, avatarRoomSaved);

                        state = 2;
                        StdDraw.clear();
                        if (sightEnabled) {
                            renderFog(world, avatar);
                            StdDraw.setPenColor(StdDraw.WHITE);
                            drawHUD(d, avatar, world);
                            StdDraw.show();
                        } else {
                            renderCustomFrame(world, avatar);
                            StdDraw.setPenColor(StdDraw.WHITE);
                            drawHUD(d, avatar, world);
                            StdDraw.show();
                        }
                    }
                }
            } else if (state == 2) {
                if (StdDraw.hasNextKeyTyped()) {
                    c = StdDraw.nextKeyTyped();
                    c = Character.toLowerCase(c);
                    StdDraw.pause(2);
                    switch (c) {
                        case 'w':
                            d = "w";
                            moveUp(world, avatar);
                            checkAllEnts(world, avatar, zombies, key);

                            keyHistory.append(d);

                            break;
                        case 'a':
                            d = "a";
                            moveLeft(world, avatar);
                            checkAllEnts(world, avatar, zombies, key);

                            keyHistory.append(d);
                            break;
                        case 's':
                            d = "s";
                            moveDown(world, avatar);
                            checkAllEnts(world, avatar, zombies, key);

                            keyHistory.append(d);
                            break;
                        case 'd':
                            d = "d";
                            moveRight(world, avatar);
                            checkAllEnts(world, avatar, zombies, key);
                            keyHistory.append(d);
                            break;
                        case 'f':
                            sightEnabled = !sightEnabled;
                            break;
                        case ':':
                            colon = true;
                            break;
                        default:
                            if (colon && c == 'q' || c == 'Q') {
                                saveState(keyHistory.toString(), avatar.healthbar, avatarRoomSaved, world, avatar);
                                System.exit(0);
                            }
                            colon = false;
                            break;
                    }
                }
            }
            if (state == 2 && avatar != null && avatar.isDead()) {
                avatar.endGame();
                state = 0;
                avatar = null;
                zombies = List.of();
                keyHistory = new StringBuilder();
                seedNumber = new StringBuilder();
                fillWithNothing(world);
                Avatar.reviveStatic();

                continue;
            }

            if (state == 2) {
                StdDraw.clear();
                if (sightEnabled) {
                    renderFog(world, avatar);
                } else {
                    renderCustomFrame(world, avatar);

                }
                StdDraw.setPenColor(StdDraw.WHITE);
                drawHUD(d, avatar, world);
                StdDraw.show();
            }
            StdDraw.pause(100);

        }
    }
    //Hovering mouse HUD to call on

    private static void drawHUD(String d, Avatar avatar, TETile[][] world) {
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.textLeft(1, WORLD_HEIGHT + 1, "You are pressing: " + d);
        StdDraw.text((double) WORLD_WIDTH / 2, WORLD_HEIGHT + 1, "Health: " + avatar.healthbar);
        StdDraw.textRight(WORLD_WIDTH - 1, WORLD_HEIGHT + 1, mouseTile(world));
    }

    public static String mouseTile(TETile[][] world) {
        int x = (int) mouseX();
        int y = (int) mouseY();
        String desc = "";
        if (x >= 0 && x < world.length && y >= 0 && y < world[0].length) {
            desc = world[x][y].description();
            return desc;
        }
        return desc;
    }

    private static String loadKeyHistory() {
        File file = new File(SAVE_FILE);
        if (file.exists()) {
            In in = new In(file);
            String line = in.readLine();
            if (line != null) {
                return line.trim();
            }
        }
        return "";
    }

    private static int loadHealth() {
        File file = new File(HEALTH_FILE);
        if (file.exists()) {
            In in = new In(file);
            return Integer.parseInt(in.readLine().trim());
        }
        return 3;
    }

    private static int[] loadAvatarLocation() {
        File file = new File("avatar_location.txt");
        if (file.exists()) {
            In in = new In(file);
            String[] parts = in.readLine().split(" ");
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            return new int[]{x, y};
        }
        return new int[]{0, 0};
    }


    private static int loadAvatarRoom() {
        File file = new File(AVATAR_FILE);
        if (file.exists()) {
            In in = new In(file);
            return Integer.parseInt(in.readLine().trim());
        }
        return 0;
    }



    private static void saveState(String keyHistory, int health, int avatarRoom, TETile[][] world, Avatar avatar) {
        Out out = new Out(SAVE_FILE);
        out.println(keyHistory);
        out.close();

        Out healthOut = new Out(HEALTH_FILE);
        healthOut.println(health);
        healthOut.close();

        Out avatarOut = new Out(AVATAR_FILE);
        avatarOut.println(avatarRoom);
        avatarOut.close();

        Out avatarImageOut = new Out(AVATAR_IMAGE_FILE);
        if (customAvatar) {
            avatarImageOut.println("custom");
        } else {
            avatarImageOut.println("default");
        }
        avatarImageOut.close();

        saveWorld(world);

        Out avatarLocationOut = new Out("avatar_location.txt");
        avatarLocationOut.println(avatar.x + " " + avatar.y);
        avatarLocationOut.close();

    }



    private static Game old(TETile[][] world, String history, int avatarRoomSaved) {
        if (history == null || history.length() <= 1 || history.charAt(0) != 'n') {
            return null;
        }

        int index = 1;
        StringBuilder seedBuilder = new StringBuilder();
        while (index < history.length() && Character.isDigit(history.charAt(index))) {
            seedBuilder.append(history.charAt(index));
            index++;
        }
        if (seedBuilder.length() == 0) {
            return null;
        }


        long seed = Long.parseLong(seedBuilder.toString());
        Random random = new Random(seed);
        fillWithNothing(world);
        List<Room> rooms = generate(world, random);
        //keeps track of the room index the avatar is spawned in
        Avatar avatar = avatarSpawn(world, rooms.get(avatarRoomSaved).centerX(), rooms.get(avatarRoomSaved).centerY());

        List<Zombie> zombies = spawnAllZombs(world, rooms, zombsAmt, random, avatarRoomSaved);


        if (index < history.length() && history.charAt(index) == 's') {
            index++;
        }

        for (; index < history.length(); index++) {
            char ch = history.charAt(index);
            switch (ch) {
                case 'w':
                    moveUp(world, avatar);
                    break;
                case 'a':
                    moveLeft(world, avatar);
                    break;
                case 's':
                    moveDown(world, avatar);
                    break;
                case 'd':
                    moveRight(world, avatar);
                    break;
            }
        }

        return new Game(avatar, zombies);
    }

    private static void saveWorld(TETile[][] world) {
        Out out = new Out("world.txt");
        int width = world.length;
        int height = world[0].length;
        out.println(width + " " + height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                out.print(world[x][y].description() + ",");
            }
            out.println();
        }
        out.close();
    }


    private static TETile[][] loadWorld() {
        File file = new File("world.txt");
        if (!file.exists()) {
            return null;
        }
        In in = new In(file);
        String[] dims = in.readLine().split(" ");
        int width = Integer.parseInt(dims[0]);
        int height = Integer.parseInt(dims[1]);
        TETile[][] world = new TETile[width][height];
        for (int y = 0; y < height; y++) {
            String[] tiles = in.readLine().split(",");
            for (int x = 0; x < width; x++) {
                world[x][y] = descriptionToTile(tiles[x]);
            }
        }
        return world;
    }

    private static TETile descriptionToTile(String desc) {
        switch (desc) {
            case "floor": return Tileset.FLOOR;
            case "wall": return Tileset.WALL;
            case "avatar": return Tileset.AVATAR;
            case "nothing": return Tileset.NOTHING;
            case "zombie": return Tileset.ZOMBIE;
            default: return Tileset.NOTHING;
        }
    }




    private static void loadCustomAvatar() {
        File file = new File(AVATAR_IMAGE_FILE);
        if (file.exists()) {
            In in = new In(file);
            String line = in.readLine();
            if (line != null && line.trim().equals("custom")) {
                customAvatar = true;
            } else {
                customAvatar = false;
            }
        } else {
            customAvatar = false;
        }
    }


    private static void customizeAvatar() {
        StdDraw.clear();
        if (customAvatar) {
            customAvatar = false;
            StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0, "Avatar reverted to default!");
        } else {
            customAvatar = true;
            StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0, "Custom avatar: LeBron James selected!");
        }
        StdDraw.show();
        StdDraw.pause(1000);
    }

    public static void renderCustomFrame(TETile[][] world, Avatar avatar) {
        for (int x = 0; x < world.length; x++) {
            for (int y = 0; y < 40; y++) {
                if (y >= WORLD_HEIGHT) {
                    Tileset.NOTHING.draw(x, y);
                } else {

                    if (world[x][y] == Tileset.AVATAR) {
                        Avatar.drawAvatar(x, y);
                    } else {
                        world[x][y].draw(x, y);
                    }
                }
            }
        }
    }

    public static void renderFog(TETile[][] world, Avatar avatar) {
        boolean[][] vis = bfsvis(world, avatar.x, avatar.y, 7);
        int radius = 7;

        for (int x = 0; x < world.length; x++) {
            for (int y = 0; y < WORLD_HEIGHT; y++) {
                if (sightArea(world, avatar, x, y, radius) && vis[x][y] == true) {
                    if (x == avatar.x && y == avatar.y) {
                        Avatar.drawAvatar(x, y);
                    } else {
                        world[x][y].draw(x, y);
                    }
                } else {
                    Tileset.NOTHING.draw(x, y);
                }
            }
        }
    }

    public static boolean[][] bfsvis(TETile[][] world, int startX, int startY, int radius) {
        Queue<int[]> queue = new LinkedList<>();
        boolean[][] visited = new boolean[WORLD_WIDTH][WORLD_HEIGHT];
        queue.offer(tileDeets(startX, startY, 0));
        boolean[][] canSee = new boolean[WORLD_WIDTH][WORLD_HEIGHT];

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int x = curr[0];
            int y = curr[1];
            int distance = curr[2];
            if (x >= 0 && x < WORLD_WIDTH && y >= 0 && y < WORLD_HEIGHT) {
                if (visited[x][y] == false) {
                    visited[x][y] = true;
                    if (distance <= radius) {
                        canSee[x][y] = true;
                        if (world[x][y] != Tileset.WALL) {
                            queue.offer(tileDeets(x + 1, y, distance + 1));
                            queue.offer(tileDeets(x - 1, y, distance + 1));
                            queue.offer(tileDeets(x, y + 1, distance + 1));
                            queue.offer(tileDeets(x, y - 1, distance + 1));



                        }
                    }
                }
            }
        }
        return canSee;
    }

    public static int[] tileDeets(int x, int y, int distance) {
        int[] deets = new int[3];
        deets[0] = x;
        deets[1] = y;
        deets[2] = distance;
        return deets;

    }


    public static boolean sightArea(TETile[][] world, Avatar avatar, int x, int y, int radius) {
        int dx = Math.abs(avatar.x - x);
        int dy = Math.abs(avatar.y - y);
        return !(Math.pow(dx, 2) + Math.pow(dy, 2) >= Math.pow(radius, 2));
    }

    public static void mainMenu() {
        StdDraw.clear();
        StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0 + 5, "Beasts in the Fog");
        StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0, "(N) New Game");
        StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0 - 2, "(L) Load Game");
        String avatarLabel = customAvatar ? "(C) Revert Avatar" : "(C) Customize Avatar";
        StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0 - 4, avatarLabel);
        StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0 - 6, "(Q) Quit Game");
        StdDraw.show();
    }

    private static void genSeed(String seed) {
        StdDraw.clear();
        StdDraw.setPenColor(StdDraw.BLACK);
        StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0 + 5, "Enter seed followed by S");
        StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0 - 5, seed);
        StdDraw.text(WORLD_WIDTH / 2.0, WORLD_HEIGHT / 2.0 - 2, "Press 'S' to start the treacherous journey...");
        StdDraw.show();
    }

    public static void fillWithNothing(TETile[][] world) {
        int width = world.length;
        int height = world[0].length;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                world[x][y] = Tileset.NOTHING;
            }
        }
    }

}
