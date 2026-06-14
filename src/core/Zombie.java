package core;

import edu.princeton.cs.algs4.Queue;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class Zombie extends Entity {

    public Zombie(int x, int y) {
        super(x, y, Tileset.ZOMBIE);
    }


    public boolean avInRange(Avatar avatar) {
        int radius = 10;
        int dx = avatar.x - x;
        int dy = avatar.y - y;
        return Math.pow(dx, 2) + Math.pow(dy, 2) <= Math.pow(radius, 2);
    }

    public void moveToAv(TETile[][] world, Avatar avatar) {
        int ax = avatar.x;
        int ay = avatar.y;
        int zx = this.x;
        int zy = this.y;
        if (!avInRange(avatar)) {
            return;
        }
        if (avInRange(avatar)) {
            if (ay > zy) {
                moveUp(world, this);
            } else if (ay < zy) {
                moveDown(world, this);
            }
            if (ax > zx) {
                moveRight(world, this);
            } else if (ax < zx) {
                moveLeft(world, this);
            }

        }
    }
    public static void moveRight(TETile[][] world, Zombie zombie) {
        zombie.move(world, 1, 0);
    }

    public static void moveLeft(TETile[][] world, Zombie zombie) {
        zombie.move(world, -1, 0);
    }

    public static void moveDown(TETile[][] world, Zombie zombie) {
        zombie.move(world, 0, -1);
    }

    public static void moveUp(TETile[][] world, Zombie zombie) {
        zombie.move(world, 0, 1);
    }
}
