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

    public Vector2d add(Vector2d other) {
        return new Vector2d(x + other.getX(), y + other.getY());
    }

    public boolean equals(Object other) {
        if(this == other) return true;
        if(!(other instanceof Vector2d that)) return false;
        return this.x == that.x && this.y == that.y;
    }
    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

}
