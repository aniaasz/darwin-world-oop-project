package App;

import Model.Util.MapDirection;

public class App {

    public static void main() {

        System.out.println(MapDirection.NORTH.opposite());     // SOUTH
        System.out.println(MapDirection.NORTH_EAST.opposite()); // SOUTH_WEST

    }

}
