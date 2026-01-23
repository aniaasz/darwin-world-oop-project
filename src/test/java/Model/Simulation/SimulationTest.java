package Model.Simulation;

import Model.Elements.Animal;
import Model.Elements.GoodAnimal;
import Model.Elements.Plant;
import Model.Genes.Genome;
import Model.Map.WorldMap;
import Model.Util.Vector2d;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void eatPlantTest() {
        WorldMap map=new WorldMap(3,3);
        Plant p1=new Plant(new Vector2d(0,0));
        Plant p2=new Plant(new Vector2d(1,0));
        map.addPlant(p1);
        map.addPlant(p2);

        GoodAnimal a1=new GoodAnimal(new Vector2d(0,0),new Genome(5),10);
        GoodAnimal a2=new GoodAnimal(new Vector2d(1,0),new Genome(5),5);
        map.addAnimal(a1);
        map.addAnimal(a2);

        Simulation simulation=new Simulation(3,3,0,20,0,0,0,0,0,
                0,0,0,5,0,0,0);
        simulation.getMap().addPlant(p1);
        simulation.getMap().addPlant(p2);

        simulation.getMap().addAnimal(a1);
        simulation.getMap().addAnimal(a2);

        //wywolanie private metody
        try {
            var method = Simulation.class.getDeclaredMethod("eatPlants");
            method.setAccessible(true);
            method.invoke(simulation);
        } catch (Exception e) {
            fail("Nie udało się wywołać eatPlants: " + e.getMessage());
        }
        assertEquals(30, a1.getEnergy());
        assertEquals(25,a2.getEnergy());
        List<Plant> remainingPlants=simulation.getMap().getAllPlants();
        assertFalse(remainingPlants.contains(p1));
        assertFalse(remainingPlants.contains(p2));
    }
}
