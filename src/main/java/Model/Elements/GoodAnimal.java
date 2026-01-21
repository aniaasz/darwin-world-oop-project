package Model.Elements;

import Model.Genes.Genome;
import Model.Util.Vector2d;

public class GoodAnimal extends Animal {
    private Parasite parasite=null;
    public GoodAnimal(Vector2d position, Genome genome,int initialEnergy) {
        super(position, genome,initialEnergy);
    }

    public Parasite getParasite() {
        return parasite;
    }

    public void setParasite(Parasite parasite) {
        this.parasite=parasite;
    }
    public void removeParasite(Parasite parasite) {
        if (parasite!=null){
            this.parasite=null;
        }
    }
    public void reduceParasiteEnergy(){
        if (parasite!=null){
            super.reduceEnergy(parasite.getEnergyTaken());
        }
    }

}
