import Model.Elements.Animal;
import Model.Elements.GoodAnimal;
import Model.Genes.Genome;
import Model.Map.WorldMap;
import Model.Simulation.Simulation;
import Model.Util.Vector2d;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SimulationTest {

    @Test
    void reproduceTestTwoAnimals() {
        int minEnergyReproduce=20;
        int reproduceEnergy=10;
        int genomeLength=5;

        Simulation simulation = new Simulation(
                5,5,0,0,0,0,50,0,minEnergyReproduce,reproduceEnergy,0,0,genomeLength,0,0,0
        );
        WorldMap map=simulation.getMap();
        Vector2d pos=new Vector2d(2,2);

        GoodAnimal parent1= new GoodAnimal(pos, new Genome(genomeLength),50);
        GoodAnimal parent2= new GoodAnimal(pos, new Genome(genomeLength),50);

        map.addAnimal(parent1);
        map.addAnimal(parent2);

        int beforeSize=simulation.getAnimalsList().size();
        simulation.runOneDay();
        var animals=simulation.getAnimalsList();

        assertEquals(beforeSize+1,animals.size()); // czy dodalo sie dziecko

        Animal child=animals.stream().filter(animal -> animal!=parent1 && animal!=parent2).findFirst().orElseThrow();
        assertEquals(pos,child.getPosition());
        assertEquals(2*reproduceEnergy,child.getEnergy());

    }

    @Test
    void reproduceTestMoreThanTwoAnimalsFighting() {
        int minEnergyReproduce=20;
        int reproduceEnergy=10;
        int genomeLength=5;

        Simulation simulation = new Simulation(
                5,5,0,0,0,0,50,0,minEnergyReproduce,reproduceEnergy,0,0,genomeLength,0,0,0
        );
        WorldMap map=simulation.getMap();
        Vector2d pos=new Vector2d(2,2);

        GoodAnimal a1= new GoodAnimal(pos, new Genome(genomeLength),50);
        GoodAnimal a2= new GoodAnimal(pos, new Genome(genomeLength),40);
        GoodAnimal a3= new GoodAnimal(pos, new Genome(genomeLength),80);
        GoodAnimal a4= new GoodAnimal(pos, new Genome(genomeLength),120);

        map.addAnimal(a1);
        map.addAnimal(a2);
        map.addAnimal(a3);
        map.addAnimal(a4);

        int beforeSize=simulation.getAnimalsList().size();
        simulation.runOneDay();
        var animals=simulation.getAnimalsList();

        assertEquals(beforeSize+1,animals.size()); // czy dodalo sie dziecko

        Animal child=animals.stream().filter(animal -> animal!=a1 && animal!=a2 && animal!=a3 && animal!=a4).findFirst().orElseThrow();
        assertEquals(pos,child.getPosition());
        assertEquals(2*reproduceEnergy,child.getEnergy());
    }
}
