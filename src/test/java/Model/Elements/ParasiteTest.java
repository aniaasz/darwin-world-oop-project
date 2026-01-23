package Model.Elements;

import Model.Genes.Genome;
import Model.Util.Vector2d;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class ParasiteTest {
    @Test
     void checkIfShouldPanicTest(){
        GoodAnimal animal=new GoodAnimal(new Vector2d(0,0),new Genome(8),50);
        Parasite parasite=new Parasite(new Vector2d(0,0),new Genome(10),40,10,10);
        assertFalse(parasite.isInPanic());
        parasite.addHost(animal);
        animal.setParasite(parasite);

        assertEquals(animal.getParasite(),parasite);
        assertEquals(parasite.getHost(),animal);
        // host zyje - brak paniki
        parasite.checkIfShouldPanic();
        assertFalse(parasite.isInPanic());
        // host umiera
        animal.reduceEnergy(50);
        // pasozyt panikuje
        parasite.checkIfShouldPanic();
        assertTrue(parasite.isInPanic());
        assertNull(parasite.getHost());
        assertNull(animal.getParasite());

    }
}
