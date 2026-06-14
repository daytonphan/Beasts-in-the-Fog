package core;


import edu.princeton.cs.algs4.StdDraw;
import tileengine.TETile;
import tileengine.Tileset;

import java.awt.*;

import static core.Main.WORLD_HEIGHT;
import static core.Main.WORLD_WIDTH;

public class Avatar extends Entity {
    public int healthbar;
    public static boolean sight = false;
    private static boolean dead = false;
    //ts sets the avatar to have attributes of its coordinates, may implement
    //other attributes like health to be in here


    public boolean sightArea(Avatar avatar, int x, int y) {
        return false;
    }

    public Avatar(int x, int y) {
        super(x, y, Tileset.AVATAR);
        this.healthbar = 3;
    }
    //takes in world and where the world wants avatar to be spawned, then returns the avatar
    public static Avatar avatarSpawn(TETile[][] world, int x, int y) {
        world[x][y] = Tileset.AVATAR;
        return new Avatar(x, y);
    }
    public static void drawAvatar(int x, int y) {
        if (Main.customAvatar) {
            StdDraw.picture(x + 0.5, y + 0.5, "resources/lebron.png", 1.0, 1.0);
        } else {
            Tileset.AVATAR.draw(x, y);
        }
    }

    public void harmed() {
        this.healthbar -= 1;
        if (healthbar <= 0) {
            dead = true;
        }
    }


    // move commands self explanatory
    public static void moveRight(TETile[][] world, Avatar avatar) {
        avatar.move(world, 1, 0);
    }

    public static void moveLeft(TETile[][] world, Avatar avatar) {

        avatar.move(world, -1, 0);
    }

    public static void moveDown(TETile[][] world, Avatar avatar) {
        avatar.move(world, 0, -1);
    }

    public static void moveUp(TETile[][] world, Avatar avatar) {
        avatar.move(world, 0, 1);
    }
    public boolean isDead() {
        return dead;
    }

    public void revive() {
        dead = false;
        healthbar = 3;
    }
    public void endGame() {
        StdDraw.clear();
        StdDraw.setPenColor(Color.BLACK);
        int bruh = WORLD_HEIGHT / 2;
        StdDraw.text(WORLD_WIDTH / 2, bruh, "You died...");
        StdDraw.text(WORLD_WIDTH / 2, bruh - 5, "Press SPACEBAR to return to the Main Menu.");
        StdDraw.show();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == ' ') {
                    break;
                }
            }
            StdDraw.pause(50);
        }
    }
    public static void reviveStatic() {
        dead = false;
    }
}

