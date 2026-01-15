package Model.Genes;

import java.util.Random;

public class Genome {
    private final int[] genes;
    private int activeGeneIndex;
    private static final Random random = new Random();


    public Genome(int[] genes) {
        this.genes = genes;
        this.activeGeneIndex = 0;
    }
    public Genome(int genesNum){
        this.genes=generateRandomGenes(genesNum);
        this.activeGeneIndex = 0;
    }

    public int getActiveGene() {
        return genes[activeGeneIndex];
    }
    public void activateNextGene() {
        activeGeneIndex = (activeGeneIndex + 1) % genes.length;
    }

    private int[] generateRandomGenes(int genesNum){
        int[] genesArr = new int[genesNum];
        for (int i = 0; i < genesNum; i++) {
            genesArr[i] = random.nextInt(8);
        }
        return genesArr;
    }
}
