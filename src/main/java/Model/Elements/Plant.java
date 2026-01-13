package Model.Elements;

import Model.Genes.Genome;
import Model.Util.Vector2d;

public class Plant implements WorldElement {
    private Vector2d position;
    private int energy;
    private Boolean eaten;
    public Plant(Vector2d position/*,int energy*/)
    {
        this.position = position;
//        this.energy = energy;
        this.eaten = false;
    }
    public int getEnergy()
    {
        return energy;
    }
    @Override
    public Vector2d getPosition() {
        return position;
    }

    @Override
    public Boolean isAlive() {
        return !eaten;
    }

    public void getEaten() {
        eaten = true;
    }
}
