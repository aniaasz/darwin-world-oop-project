package Model.Map;

import Model.Elements.Animal;
import Model.Elements.GoodAnimal;
import Model.Genes.Genome;
import Model.Util.MapDirection;
import Model.Util.Vector2d;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WorldMapTest {

    @Test
    public void wrappingTest(){
        //given
        WorldMap map = new WorldMap(10,10);
        Animal animal = new GoodAnimal(new Vector2d(9, 9),new Genome(new int[]{0}),10);
        animal.setMapDirection(MapDirection.EAST);
        Animal animal2 = new GoodAnimal(new Vector2d(0, 9),new Genome(new int[]{0}),10);
        animal2.setMapDirection(MapDirection.WEST);
        map.addAnimal(animal);
        map.addAnimal(animal2);

        //when
        map.moveAnimal(animal);
        map.moveAnimal(animal2);

        //then
        assertEquals(new Vector2d(0,9),animal.getPosition());
        assertEquals(new Vector2d(9,9),animal2.getPosition());

    }

    @Nested
    class mirrorTest{
        @Test
        public void middlePartOrthogonalTest(){
            //given
            WorldMap map = new WorldMap(10,10);
            Animal animal = new GoodAnimal(new Vector2d(5, 9),new Genome(new int[]{0}),10);
            animal.setMapDirection(MapDirection.NORTH);
            Animal animal2 = new GoodAnimal(new Vector2d(5, 0),new Genome(new int[]{0}),10);
            animal2.setMapDirection(MapDirection.SOUTH);
            map.addAnimal(animal);
            map.addAnimal(animal2);

            //when
            map.moveAnimal(animal);
            map.moveAnimal(animal2);

            //then
            assertEquals(new Vector2d(5,8),animal.getPosition());
            assertEquals(new Vector2d(5,1),animal2.getPosition());

        }
        @Test
        public void middlePartDiagonalTest(){
            //given
            WorldMap map = new WorldMap(10,10);
            Animal animal = new GoodAnimal(new Vector2d(4, 9),new Genome(new int[]{0}),10);
            animal.setMapDirection(MapDirection.NORTH_WEST);
            Animal animal2 = new GoodAnimal(new Vector2d(8, 9),new Genome(new int[]{0}),10);
            animal2.setMapDirection(MapDirection.NORTH_EAST);
            map.addAnimal(animal);
            map.addAnimal(animal2);

            //when
            map.moveAnimal(animal);
            map.moveAnimal(animal2);

            //then
            assertEquals(new Vector2d(3,8),animal.getPosition());
            assertEquals(MapDirection.SOUTH_EAST,animal.getMapDirection());
            assertEquals(new Vector2d(9,8),animal2.getPosition());
            assertEquals(MapDirection.SOUTH_WEST,animal2.getMapDirection());

        }
        @Test
        public void cornersTest(){
            //given
            WorldMap map = new WorldMap(10,10);
            Animal animal = new GoodAnimal(new Vector2d(9, 9),new Genome(new int[]{0}),10);
            animal.setMapDirection(MapDirection.NORTH_EAST);
            Animal animal2 = new GoodAnimal(new Vector2d(0, 0),new Genome(new int[]{0}),10);
            animal2.setMapDirection(MapDirection.SOUTH_WEST);
            Animal animal3 = new GoodAnimal(new Vector2d(0, 9),new Genome(new int[]{0}),10);
            animal3.setMapDirection(MapDirection.NORTH_WEST);
            Animal animal4 = new GoodAnimal(new Vector2d(9, 0),new Genome(new int[]{0}),10);
            animal4.setMapDirection(MapDirection.SOUTH_EAST);
            map.addAnimal(animal);
            map.addAnimal(animal2);
            map.addAnimal(animal3);
            map.addAnimal(animal4);

            //when
            map.moveAnimal(animal);
            map.moveAnimal(animal2);
            map.moveAnimal(animal3);
            map.moveAnimal(animal4);

            //then
            assertEquals(new Vector2d(0,8),animal.getPosition());
            assertEquals(MapDirection.SOUTH_WEST,animal.getMapDirection());

            assertEquals(new Vector2d(9,1),animal2.getPosition());
            assertEquals(MapDirection.NORTH_EAST,animal2.getMapDirection());

            assertEquals(new Vector2d(9,8),animal3.getPosition());
            assertEquals(MapDirection.SOUTH_EAST,animal3.getMapDirection());

            assertEquals(new Vector2d(0,1),animal4.getPosition());
            assertEquals(MapDirection.NORTH_WEST,animal4.getMapDirection());
        }

    }

}
