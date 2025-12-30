package Model.Elements;

import Model.Util.Vector2d;

public interface WorldElement {
    Vector2d getPosition();
    Boolean isAlive();
}
