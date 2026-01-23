package Model.Util;

import java.util.Random;

public enum MapDirection {
    NORTH,
    NORTH_EAST,
    EAST,
    SOUTH_EAST,
    SOUTH,
    SOUTH_WEST,
    WEST,
    NORTH_WEST;

    public String toString() {
        return switch (this) {
            case NORTH-> "Polnoc";
            case SOUTH-> "Poludnie";
            case WEST-> "Zachod";
            case EAST-> "Wschod";
            case NORTH_EAST-> "Polnocny wschod";
            case SOUTH_EAST-> "Poludniowy wschod";
            case NORTH_WEST-> "Polnocny zachod";
            case SOUTH_WEST-> "Poludniowy zachod";
        };
    }


    public MapDirection rotate(int gene){
        return values()[(ordinal() + gene) % 8];
    }


    public MapDirection opposite() {
        return values()[(ordinal() + 4) % 8];
    }

    public Vector2d toUnitVector() {
        return switch (this) {
            case NORTH -> new Vector2d(0, 1);
            case SOUTH -> new Vector2d(0, -1);
            case WEST -> new Vector2d(-1, 0);
            case EAST -> new Vector2d(1, 0);
            case NORTH_EAST -> new Vector2d(1, 1);
            case NORTH_WEST -> new Vector2d(-1, 1);
            case SOUTH_EAST -> new Vector2d(1, -1);
            case SOUTH_WEST -> new Vector2d(-1, -1);
        };
    }
    public static MapDirection getRandomDirection() {
        MapDirection[] values = MapDirection.values();
        return values[new Random().nextInt(values.length)];
    }
}
