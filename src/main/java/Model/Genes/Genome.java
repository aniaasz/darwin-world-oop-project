package Model.Genes;

import java.util.Random;

public class Genome {
    private final int[] genes;
    private int activeGeneIndex;


    public Genome(int[] genes) {
        this.genes = genes;
        this.activeGeneIndex = 0;
    }
    public Genome(int genesNum){
        this.genes=generateRandomGenes(genesNum);
    }

    private int[] generateRandomGenes(int genesNum){
        int[] genesArr = new int[genesNum];
        for (int i = 0; i < genesNum; i++) {
            genesArr[i] = new Random().nextInt(8);
        }
        return genesArr;
    }
}
