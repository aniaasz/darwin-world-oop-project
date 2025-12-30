package Model.Elements;

import Model.Genes.Genome;
import Model.Util.MapDirection;
import Model.Util.Vector2d;

public abstract class Animal implements WorldElement{
    private MapDirection mapDirection;
    private Vector2d position;
    private Genome genome;
    private int energy;
    private int age;
    private int offspringNumber;

    public Animal(Vector2d position,Genome genome) {
        this.mapDirection = MapDirection.getRandomDirection();
        this.position = position;
        this.genome = genome;
    }

    @Override
    public Vector2d getPosition() {return position;}
    public MapDirection getMapDirection() {return mapDirection;}

    public void move(int gene) {
        // rotation
        for (int i = 0; i < gene; i++) {
            mapDirection=mapDirection.next();
        }

        //move
        position=position.add(mapDirection.toUnitVector());
    }

    @Override
    public Boolean isAlive() {
        return energy>0;
    }

    public void reduceEnergy(int energyPoints) {
        energy-=energyPoints;
    }
    public void addEnergy(int energyPoints) {
        energy+=energyPoints;
    }

    public void consumePlant(Plant plant) {
        addEnergy(plant.getEnergy());
        plant.getEaten();
    }
    ///  ????
    public Boolean canReproduce(int minimalEnergyToReproduce){
        if(energy>=minimalEnergyToReproduce){
            return true;
        }
        return false;
    }


}
