package Model.Elements;

import Model.Genes.Genome;
import Model.Map.WorldMap;
import Model.Util.DirectedPosition;
import Model.Util.MapDirection;
import Model.Util.Vector2d;

public abstract class Animal implements WorldElement{
    private MapDirection mapDirection;
    private Vector2d position;
    private final Genome genome;
    private int energy;
    private int age;
    private int offspringNumber;

    public Animal(Vector2d position,Genome genome, int initialEnergy) {
        this.mapDirection = MapDirection.getRandomDirection();
        this.position = position;
        this.genome = genome;
        this.energy = initialEnergy;
    }

    public void setMapDirection(MapDirection mapDirection) {
        this.mapDirection = mapDirection;
    }

    public int getEnergy() {
        return energy;
    }

    public Genome getGenome() {
        return genome;
    }
    public int getAge() {
        return age;
    }

    public int getOffspringNumber() {
        return offspringNumber;
    }

    public void increaseAge(){
        ++this.age;
    }
    public void increaseOffspringNumber(){
        ++this.offspringNumber;
    }

    @Override
    public Vector2d getPosition() {return position;}
    public MapDirection getMapDirection() {return mapDirection;}

    public void move(WorldMap worldMap) {
        int gene = genome.getActiveGene();
        // rotation
        MapDirection newDir= mapDirection.rotate(gene);

        //move
        // narzucenie reguł ruchów na granicach mapy
        Vector2d newPos=position.add(newDir.toUnitVector());
        DirectedPosition dirPos = worldMap.resolvePosition(newPos, newDir);

        position = dirPos.position();
        mapDirection = dirPos.direction();

        genome.activateNextGene();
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

    public static Boolean canReproduce(int energy, int minimalEnergyToReproduce){
        return energy >= minimalEnergyToReproduce;
    }
    public void setPosition(Vector2d newPos) {
        position = newPos;
    }


}
