package core;

import tileengine.TETile;
import tileengine.Tileset;

public class Entity {
    public int x;
    public int y;
    public TETile tile;

    public Entity(int x, int y, TETile tile) {
        this.x = x;
        this.y = y;
        this.tile = tile;
    }

    public boolean moveable(TETile[][] world, int x, int y) {
        return world[x][y] == Tileset.FLOOR;
    }

    public int range(Avatar avatar) {
        int dx = avatar.x - this.x;
        int dy = avatar.y - this.y;
        return (int) (Math.pow(dx, 2) + Math.pow(dy, 2));
    }

    public void move(TETile[][] world, int nx, int ny) {
        int newX = x + nx;
        int newY = y + ny;

        if (moveable(world, newX, newY)) {
            world[x][y] = Tileset.FLOOR;
            world[newX][newY] = tile;
            x = newX;
            y = newY;
        }
    }
}
