package Model.Simulation;

import Model.Elements.Animal;
import Model.Elements.GoodAnimal;
import Model.Elements.Parasite;
import Model.Elements.Plant;
import Model.Genes.Genome;
import Model.Map.WorldMap;
import Model.Util.RandomPositionGenerator;
import Model.Util.Vector2d;
import Presenter.SimulationPresenter;
import javafx.application.Platform;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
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
    private boolean running = false;
    private WorldMap map;
    private List<Animal> animals;
    private int day=0;

    private SimulationPresenter presenter;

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
                GoodAnimal animal = new GoodAnimal(position, new Genome(genomeLength),animalEnergy);
                map.addAnimal(animal);
                animals.add(animal);
                System.out.println("Stworzono zwierzę na pozycji: " + position + " z energią: " + animalEnergy);
            }catch (Exception e){
                System.out.println(e.getMessage());
            }
        }

        if (parasiteEnergy>0){
            randomPositions= new RandomPositionGenerator(mapWidth,mapHeight,parasiteEnergy);
            for(Vector2d position: randomPositions){
                try {
                    Parasite animal = new Parasite(position, new Genome(genomeLength),animalEnergy);
                    map.addAnimal(animal);
                    animals.add(animal);
                    System.out.println("Stworzono pasożyta na pozycji: " + position + " z energią: " + animalEnergy);
                }catch (Exception e){
                    System.out.println(e.getMessage());

                }
            }
        }

        for(int i = 0; i < grassNum; i++) {
            map.addRandomPlant();
        }

        System.out.println("Łącznie zwierząt: " + animals.size());
    }

    public void setPresenter(SimulationPresenter presenter) {
        this.presenter = presenter;
    }

    public WorldMap getMap() {
        return map;
    }

    public int getDay() {
        return day;
    }
    public int getAnimalCount() {
        return animals.size();
    }
    public int getPlantCount() {
        return map.plantCount();
    }
    public int getFreeSpaces() {
        return map.freeSpaces();
    }


    private boolean shouldContinue() {
        // todo:: warunki stopu symulacji
        // Warunki stopu symulacji
        return !animals.isEmpty() && day < 1000; // na razie losowa liczba aby nie szlo w nieskonczonosc
    }


    @Override
    public void run() {
        day=0;
        running=true;
        while(running && shouldContinue()){
            runOneDay();
            day++;


            try{
                Thread.sleep(1000);
            }catch (InterruptedException e){
                System.out.println(e.getMessage());
                running=false;
                break;
            }
        }

//        if (presenter != null) {
//            Platform.runLater(() -> {
//                if (animals.isEmpty()) {
//                    presenter.log("KONIEC SYMULACJI: Wszystkie zwierzęta wyginęły!");
//                } else {
//                    presenter.log("KONIEC SYMULACJI");
//                }
//            });
//        }

    }
    private void runOneDay(){
        synchronized (animals){
            // 1. Obniżenie energii i usunięcie martwych zwierzaków z mapy.

            removeAllDeadAnimals();

            // 2. Skręt i przemieszczenie każdego zwierzaka.

            for (Animal animal : animals) {
                map.moveAnimal(animal);
            }

            // 3. Konsumpcja roślin, na których pola weszły zwierzaki.

            eatPlants();

            System.out.println("Po jedzeniu:");
            for (Animal animal : animals) {
                System.out.println("  Pozycja: " + animal.getPosition() +
                        ": energia: " + animal.getEnergy());
            }

            // 4. Rozmnażanie się najedzonych zwierzaków znajdujących się na tym samym polu.

            // todo:: rozmnażanie

            // 5. Wzrastanie nowych roślin na wybranych polach mapy.
            for (int i = 0; i < grassGrowthPerDay; i++) {
                map.addRandomPlant();
            }


        }

        if (presenter != null) {
            presenter.updateStatistics(this);
        }


    }

    private void removeAllDeadAnimals(){
        List<Animal> animalsToRemove = new ArrayList<>();

        for (Animal animal: animals){
            animal.reduceEnergy(animalEnergyLossPerDay);
            if (!animal.isAlive()){
                animalsToRemove.add(animal);
                map.removeAnimal(animal);
            }
        }
        animals.removeAll(animalsToRemove);
    }

    private void eatPlants(){
        for (Animal animal: animals){
            Vector2d pos = animal.getPosition();
            Plant plant = map.getPlantAt(pos);
            if (plant != null){
//                List<Animal> animalsAtPos = map.getAnimalsAt(pos);
//                Animal strongestAnimal = animalsAtPos.stream()
//                        .max(Comparator.comparingInt(Animal::getEnergy))
//                        .orElse(null);
//
//                if (strongestAnimal == animal){
//                    animal.addEnergy(grassEnergy);
//                    map.removePlant(plant);
//                }
                animal.addEnergy(grassEnergy);
                map.removePlant(plant);
            }
        }
    }

}
