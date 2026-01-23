package Model.Genes;

import java.util.Arrays;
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
        if (startFromLeft){
            System.arraycopy(strongGenes.genes, 0, childGenes, 0, split);
            System.arraycopy(weakGenes.genes, split, childGenes, split, len - split);
        }
        else {
            System.arraycopy(strongGenes.genes, len - split, childGenes, len-split, split);
            System.arraycopy(weakGenes.genes, 0, childGenes, 0, len - split);
        }

        int mutationsCount = random.nextInt(minMutation,maxMutation+1);
        //unikalne losowanie genów
        boolean[] mutated=new boolean[len];
        int mutationsDone=0;
        while(mutationsDone<mutationsCount) {
            int randomIndex = random.nextInt(len);
            if(!mutated[randomIndex]){
                mutated[randomIndex]=true;
                childGenes[randomIndex] = random.nextInt(8);
                mutationsDone++;
            }
        }
        return new Genome(childGenes);
    }

    @Override
    public String toString() {
        return Arrays.toString(genes);
    }

    public int[] getGenes() {
        return genes;
    }
}
