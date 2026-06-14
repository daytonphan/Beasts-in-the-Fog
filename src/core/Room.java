package core;

public class Room {
    public int x; //left most x-axis
    public int y; //top left y-axis
    public int width;
    public int length;

    public Room(int x, int y, int width, int length) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.length = length;
    }
    public int centerX() {
        return x + width / 2;
    }
    public int centerY() {
        return y + length / 2;
    }
}

