package Model.Genes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GenomeTest {


    @Test
    public void testCrossing5050(){
        //given
        int genomeLength=10;
        int strongEnergy = 50;
        int weakenergy = 50;
        Genome strong=new Genome(new int[]{5,5,5,5,5,5,5,5,5,5});
        Genome weak = new Genome(new int[]{7,7,7,7,7,7,7,7,7,7});


        //when
        Genome child = Genome.crossGenes(0,0,genomeLength,strong,strongEnergy,weak,weakenergy);

        int cnt =0;
        for (int gene : child.getGenes()) {
            if (gene == 5) {
                cnt++;
            }
        }

        //then
        assertEquals(5,cnt);
        assertEquals(5,genomeLength-cnt);
    }

    @Test
    public void testCrossing2080(){
        //given
        int genomeLength=10;
        int strongEnergy = 80;
        int weakenergy = 20;
        Genome strong=new Genome(new int[]{5,5,5,5,5,5,5,5,5,5});
        Genome weak = new Genome(new int[]{7,7,7,7,7,7,7,7,7,7});


        //when
        Genome child = Genome.crossGenes(0,0,genomeLength,strong,strongEnergy,weak,weakenergy);

        int cnt =0;
        for (int gene : child.getGenes()) {
            if (gene == 5) {
                cnt++;
            }
        }

        //then
        assertEquals(8,cnt);
        assertEquals(2,genomeLength-cnt);
    }

    @Test
    public void testCrossing2575(){
        //given
        int genomeLength=10;
        int strongEnergy = 75;
        int weakenergy = 25;
        Genome strong=new Genome(new int[]{5,5,5,5,5,5,5,5,5,5});
        Genome weak = new Genome(new int[]{7,7,7,7,7,7,7,7,7,7});


        //when
        Genome child = Genome.crossGenes(0,0,genomeLength,strong,strongEnergy,weak,weakenergy);

        int cnt =0;
        for (int gene : child.getGenes()) {
            if (gene == 5) {
                cnt++;
            }
        }

        //then
        assertEquals(8,cnt);  // round zaokragle w gore
        assertEquals(2,genomeLength-cnt);
    }

}
