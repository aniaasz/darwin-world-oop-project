package Model.Elements;

import Model.Genes.Genome;
import Model.Util.Vector2d;

public class Parasite extends Animal {
    private GoodAnimal host;
    private boolean inPanic;
    private int energyTaken;

    public Parasite(Vector2d position, Genome genome) {
        super(position, genome);
    }

    public void followHost(){}
}
