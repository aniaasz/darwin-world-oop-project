package Model.Elements;

import Model.Genes.Genome;
import Model.Util.Vector2d;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class AnimalTest {

    @Test
    void reduceEnergyTest(){
        Animal animal=new GoodAnimal(new Vector2d(0,0),new Genome(8),100);
        animal.reduceEnergy(10);
        assertEquals(90,animal.getEnergy());
    }

    @Test
    void addEnergyTest(){
        Animal animal=new GoodAnimal(new Vector2d(0,0),new Genome(8),100);
        animal.addEnergy(600);
        assertEquals(700,animal.getEnergy());

    }

    @Test
    void isAliveTest(){
        Animal animal=new GoodAnimal(new Vector2d(0,0),new Genome(8),1);
        assertTrue(animal.isAlive());
        animal.reduceEnergy(1);
        assertFalse(animal.isAlive());


    }
    @Test
    void canReproduceTest(){
        assertTrue(Animal.canReproduce(50,10));
        assertFalse(Animal.canReproduce(10,50));
    }

}
