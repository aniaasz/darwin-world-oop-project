package Model.Genes;

import java.util.Arrays;
import java.util.List;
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

    public static Genome crossGenes(int minMutation, int maxMutation, int len,Genome strongGenes, int strongEnergy,Genome weakGenes, int weakEnergy){
        int totalEnergy = strongEnergy + weakEnergy;
        int split = Math.round((float) strongEnergy / totalEnergy * len);
        int[] childGenes = new int[len];

        boolean startFromLeft = random.nextBoolean();
        // todo:: sprawdzenie czy na pewno dobrze się kopiują geny
        if (startFromLeft){
            System.arraycopy(strongGenes.genes, 0, childGenes, 0, split);
            System.arraycopy(weakGenes.genes, split, childGenes, split, len - split);
        }
        else {
            System.arraycopy(strongGenes.genes, len - split, childGenes, len-split, split);
            System.arraycopy(weakGenes.genes, 0, childGenes, 0, len - split);
        }

        int mutationsCount = random.nextInt(minMutation,maxMutation+1);
        // todo:: powtarzanie się losowanych indeksów do mutacji?
        for (int i = 0; i < mutationsCount; i++) {
            int randomIndex = random.nextInt(len);
            childGenes[randomIndex] = random.nextInt(8);
        }

        return new Genome(childGenes);
    }

    @Override
    public String toString() {
        return Arrays.toString(genes);
    }
}
