package Model.Simulation;

import Model.Elements.Animal;
import Model.Elements.GoodAnimal;
import Model.Genes.Genome;
import Model.Map.WorldMap;
import Model.Util.RandomPositionGenerator;
import Model.Util.Vector2d;
import javafx.application.Platform;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Simulation implements Runnable{

    private final int mapHeight; // wysokość mapy
    private final int mapWidth; // szerokość mapy,
    private final int grassNum; // startowa liczba roślin,
    private final int grassEnergy; // energia zapewniana przez zjedzenie jednej rośliny,
    private final int grassGrowthPerDay; // liczba roślin wyrastająca każdego dnia,
    private final int animalNum; // startowa liczba zwierzaków,
    private final int animalEnergy; // startowa energia zwierzaków,
    private final int animalEnergyLossPerDay; // energia tracona przez zwierzaka na koniec dnia,
    private final int minimalEnergyToReproduce; // energia konieczna, by uznać zwierzaka za najedzonego (i gotowego do rozmnażania),
    private final int reproduceEnergy; // energia rodziców zużywana by stworzyć potomka,
    private final int minMutationNum; // minimalna liczba mutacji u potomków (może być równa 0),
    private final int maxMutationNum; // maksymalna liczba mutacji u potomków (może być równa 0),
    private final int genomeLenth; // długość genomu zwierzaków
    private final int parasiteEnergy; // startowa liczba pasożytów
    private final int parasiteEnergyGain; // energia tracona przez żywiciela na jednego pasożyta (czyli energia którą pasożyt zyskuje od żywiciela)
    private final int parasiteEnergyLoss; // energia tracona przez pasożyta, który stracił żywiciela

    private WorldMap map;
    private List<GoodAnimal> animals;

    public Simulation(int mapHeight, int mapWidth, int grassNum, int grassEnergy,
                      int grassGrowthPerDay, int animalNum, int animalEnergy,
                      int animalEnergyLossPerDay, int minimalEnergyToReproduce, int reproduceEnergy,
                      int minMutationNum, int maxMutationNum, int genomeLength,
                      int parasiteEnergy, int parasiteEnergyGain, int parasiteEnergyLoss) {
        this.mapHeight = mapHeight;
        this.mapWidth = mapWidth;
        this.grassNum = grassNum;
        this.grassEnergy = grassEnergy;
        this.grassGrowthPerDay = grassGrowthPerDay;
        this.animalNum = animalNum;
        this.animalEnergy = animalEnergy;
        this.animalEnergyLossPerDay = animalEnergyLossPerDay;
        this.minimalEnergyToReproduce = minimalEnergyToReproduce;
        this.reproduceEnergy = reproduceEnergy;
        this.minMutationNum = minMutationNum;
        this.maxMutationNum = maxMutationNum;
        this.genomeLenth = genomeLength;
        this.parasiteEnergy = parasiteEnergy;
        this.parasiteEnergyGain = parasiteEnergyGain;
        this.parasiteEnergyLoss = parasiteEnergyLoss;

        this.map=new WorldMap(mapWidth, mapHeight);
        animals=new ArrayList<>();
        RandomPositionGenerator randomPositions= new RandomPositionGenerator(mapWidth,mapHeight,animalNum);
        for(Vector2d position: randomPositions){
            try {
                GoodAnimal animal = new GoodAnimal(position, new Genome(genomeLength));
                map.addAnimal(animal);
                animals.add(animal);
            }catch (Exception e){
                System.out.println(e.getMessage());
            }
        }

    }

    @Override
    public void run() {
        int day=0;
        while(true){
            final int currentDay=day;
            // 1. Usunięcie martwych zwierzaków z mapy.

            // 2. Skręt i przemieszczenie każdego zwierzaka.

            // 3. Konsumpcja roślin, na których pola weszły zwierzaki.

            // 4. Rozmnażanie się najedzonych zwierzaków znajdujących się na tym samym polu.

            // 5. Wzrastanie nowych roślin na wybranych polach mapy.

            day++;
            try{
                Thread.sleep(1000);
            }catch (InterruptedException e){
                System.out.println(e.getMessage());
            }
        }


    }

}
