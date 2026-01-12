package App;

import Model.Util.MapDirection;

public class App {

    public static void main() {

        System.out.println(MapDirection.NORTH.opposite());     // SOUTH
        System.out.println(MapDirection.NORTH_EAST.opposite()); // SOUTH_WEST

        System.out.println(MapDirection.EAST.rotate(1));
        System.out.println(MapDirection.EAST.rotate(2));
        System.out.println(MapDirection.EAST.rotate(3));
        System.out.println(MapDirection.EAST.rotate(4));

    }

}
