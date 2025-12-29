package Model.Util;

import java.util.Objects;

public class Vector2d {
    private final int x;
    private final int y;

    public Vector2d(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
    public String toString() {
        return "(" + x + "," + y + ")";
    }
    public boolean precedes(Vector2d other) {
        return this.x <= other.getX() && this.getY() <= other.y;
    }
    public boolean follows(Vector2d other) {
        return this.x >= other.getX() && this.y >= other.getY();
    }
    public Vector2d add(Vector2d other) {
        return new Vector2d(x + other.getX(), y + other.getY());
    }
    public Vector2d subtract(Vector2d other) {
        return new Vector2d(x - other.getX(), y - other.getY());
    }
    public Vector2d upperRight(Vector2d other) {
        return new Vector2d(Math.max(x,other.x), Math.max(y,other.y));
    }
    public Vector2d lowerLeft(Vector2d other) {
        return new Vector2d(Math.min(x,other.x), Math.min(y,other.y));
    }
    public Vector2d opposite(){
        return new Vector2d(-1*this.x, -1*this.y);
    }
    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof Vector2d)) return false;
        Vector2d that = (Vector2d)other;
        return this.x == that.x && this.y == that.y;
    }
    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

}
