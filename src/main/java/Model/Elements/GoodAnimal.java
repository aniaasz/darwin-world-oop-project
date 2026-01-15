package Model.Elements;

import Model.Genes.Genome;
import Model.Util.Vector2d;

public class GoodAnimal extends Animal {
    public GoodAnimal(Vector2d position, Genome genome,int initialEnergy) {
        super(position, genome,initialEnergy);
    }

    public void addParasite(Parasite parasite) {

    }
    public void removeParasite(Parasite parasite) {
    }
}
