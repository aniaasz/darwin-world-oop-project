package Model.Elements;

import Model.Genes.Genome;
import Model.Util.MapDirection;
import Model.Util.Vector2d;

public class Parasite extends Animal {
    private GoodAnimal host=null;
    private boolean inPanic=false;
    private int energyLoss;
    private int energyTaken;

    public Parasite(Vector2d position, Genome genome, int initialEnergy,int energyLoss,int energyTaken) {
        super(position, genome,initialEnergy);
        this.energyLoss=energyLoss;
        this.energyTaken=energyTaken;
    }

    public void setInPanic(boolean inPanic) {
        this.inPanic = inPanic;
    }

    public void addHost(GoodAnimal host){
        this.host=host;
    }
    public void removeHost(){
        if(host!=null){
            this.host=null;
        }
    }
    public void checkIfShouldPanic(){
        if (host!=null){
            if (!host.isAlive()){// jesli host umarl
                inPanic=true; // pasozyt panikuje
                host.removeParasite(this);
                removeHost();
            }
        }
    }
    public GoodAnimal getHost(){
        return host;
    }
    public int getEnergyTaken(){
        return energyTaken;
    }
    public boolean isInPanic(){
        return inPanic;
    }

    public void loseEnergyFromPanic(){
        super.reduceEnergy(energyLoss);
    }
}
