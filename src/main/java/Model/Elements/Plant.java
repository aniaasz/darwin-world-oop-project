package Model.Elements;

import Model.Util.Vector2d;

public class Plant implements WorldElement {
    private final Vector2d position;
    private final Boolean eaten;

    public Plant(Vector2d position) {
        this.position = position;
        this.eaten = false;
    }

    @Override
    public Vector2d getPosition() {
        return position;
    }

    @Override
    public Boolean isAlive() {
        return !eaten;
    }

}
