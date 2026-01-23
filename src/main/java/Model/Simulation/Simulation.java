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

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class Simulation implements Runnable{

    // Konfiguracja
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
    private final int genomeLength; // długość genomu zwierzaków
    private final int parasiteNum; // startowa liczba pasożytów
    private final int parasiteEnergyGain; // energia tracona przez żywiciela na jednego pasożyta (czyli energia którą pasożyt zyskuje od żywiciela)
    private final int parasiteEnergyLoss; // energia tracona przez pasożyta, który stracił żywiciela


    private boolean running = false;
    private boolean paused = false;
    private int day=1;
    private int sleepTime=500;
    public int allAnimalsCnt;
    public int ageCnt=0;

    private final List<Animal> animals = new ArrayList<>();
    private final WorldMap map;
    private SimulationPresenter presenter;

    public Simulation(int mapHeight, int mapWidth, int grassNum, int grassEnergy,
                      int grassGrowthPerDay, int animalNum, int animalEnergy,
                      int animalEnergyLossPerDay, int minimalEnergyToReproduce, int reproduceEnergy,
                      int minMutationNum, int maxMutationNum, int genomeLength,
                      int parasiteNum, int parasiteEnergyGain, int parasiteEnergyLoss) {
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
        this.genomeLength = genomeLength;
        this.parasiteNum = parasiteNum;
        this.parasiteEnergyGain = parasiteEnergyGain;
        this.parasiteEnergyLoss = parasiteEnergyLoss;

        this.map=new WorldMap(mapWidth, mapHeight);
        this.allAnimalsCnt = animalNum;

        initializeMap();

        System.out.println("Łącznie zwierząt: " + animals.size());
    }

    private void initializeMap(){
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

        if (parasiteNum>0){
            randomPositions= new RandomPositionGenerator(mapWidth,mapHeight,parasiteNum);
            for(Vector2d position: randomPositions){
                try {
                    Parasite animal = new Parasite(position, new Genome(genomeLength),animalEnergy,parasiteEnergyLoss,parasiteEnergyGain);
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
    }


    @Override
    public void run() {
        running=true;
        day=1;
        while(running && shouldContinue()){
            if (!isPaused()) {
                runOneDay();
                day++;
            }
            try{
                Thread.sleep(sleepTime);
            }catch (InterruptedException e){
                System.out.println(e.getMessage());
                running=false;
                break;
            }
        }
    }

    public void runOneDay(){
        synchronized (animals){
            // 1. Obniżenie energii i usunięcie martwych zwierzaków z mapy.

            removeAllDeadAnimals();

            assignParasiteHosts();
            // 2. Skręt i przemieszczenie każdego zwierzaka.
            for (Animal animal : animals) {
                animal.increaseAge();
                if (animal instanceof Parasite parasite) {
                    map.parasiteMove(parasite);
                } else {
                    map.moveAnimal(animal);
                }
            }

            drainEnergy();

            // 3. Konsumpcja roślin, na których pola weszły zwierzaki.
            eatPlants();

            System.out.println("Po jedzeniu:");
            for (Animal animal : animals) {
                System.out.println("  Pozycja: " + animal.getPosition() +
                        ": energia: " + animal.getEnergy());
            }

            // 4. Rozmnażanie się najedzonych zwierzaków znajdujących się na tym samym polu.

            reproduce();

            // 5. Wzrastanie nowych roślin na wybranych polach mapy.
            for (int i = 0; i < grassGrowthPerDay; i++) {
                map.addRandomPlant();
            }

            saveToCSV();

        }

        if (presenter != null) {
            Platform.runLater(() -> presenter.updateStatistics(this));
        }
    }

    //Przypisanie hostów do pasożytów
    private void assignParasiteHosts(){
        for (Animal animal : animals) {
            if(animal instanceof Parasite parasite && parasite.getHost()==null){
                List<Animal> animalsAtPos=map.getAnimalsAt(parasite.getPosition());
                for(Animal possibleHost: animalsAtPos){
                    if(possibleHost instanceof GoodAnimal host && host.isAlive()){
                        parasite.addHost(host);
                        host.setParasite(parasite);
                        parasite.setInPanic(false);
                        System.out.println("przypisano pasożyta -> host na " + host.getPosition());
                        break;
                    }
                }
            }
        }
    }


    //zabieranie energii od hostow przez pasozyty
    private void drainEnergy(){
        for(Animal animal : animals){
            if (animal instanceof Parasite parasite) {
                GoodAnimal host=parasite.getHost();
                if(host!=null && host.isAlive()){ // ma hosta
                    int gained=Math.min(host.getEnergy(),parasite.getEnergyTaken());
                    parasite.addEnergy(gained);
                    host.reduceEnergy(gained);
                }
            }
        }
    }

    private void removeAllDeadAnimals(){
        List<Animal> animalsToRemove = new ArrayList<>();

        for (Animal animal: animals){
            animal.reduceEnergy(animalEnergyLossPerDay);
            if (!animal.isAlive()){
                animalsToRemove.add(animal);
                map.removeAnimal(animal);
                ageCnt += animal.getAge();
                if(animal instanceof GoodAnimal goodAnimal){
                    if (goodAnimal.getParasite() != null) {
                        goodAnimal.getParasite().setInPanic(true);
                    }
                }
            }
        }
        animals.removeAll(animalsToRemove);
    }


    private void eatPlants(){
        Random random = new Random();
        List<Plant> plantsToRemove = new ArrayList<>();
        for (Plant plant: map.getAllPlants()){
            List<Animal> animalsAtPos = map.getAnimalsAt(plant.getPosition());
            if (animalsAtPos != null){
                List<GoodAnimal> goodAnimals=animalsAtPos.stream().filter(a->a instanceof GoodAnimal).map(a->(GoodAnimal) a).toList();
                if(!goodAnimals.isEmpty()) {
                    GoodAnimal strongestAnimal = goodAnimals.stream()
                            .sorted(Comparator.comparingInt(Animal::getEnergy).reversed() // najwięcej energii
                                    .thenComparing(Animal::getAge).reversed() // najstarsze
                                    .thenComparing(Animal::getOffspringNumber).reversed() // najwięcej dzieci
                                    .thenComparing(a -> random.nextInt()) // losowe
                            )
                            .findAny().orElse(null);

                    strongestAnimal.addEnergy(grassEnergy);
                    plantsToRemove.add(plant);
                }
            }
        }
        for (Plant plant: plantsToRemove){
            map.removePlant(plant);
        }
    }

    private void reproduce(){
        Random random = new Random();
        Set<Vector2d> positions = map.getAllAnimalPositions();
        List<Animal> newAnimals = new ArrayList<>();

        for (Vector2d position: positions){
            List<Animal> animalsAtPos = map.getAnimalsAt(position);

            // Rozmnazanie zwyklych zwierzat
            List<GoodAnimal> goodAnimals=animalsAtPos.stream().filter(a->a instanceof GoodAnimal).map(a->(GoodAnimal) a)
                    .filter(a->Animal.canReproduce(a.getEnergy(),minimalEnergyToReproduce)).toList();

            List<GoodAnimal> twoStrongestAnimals = goodAnimals.stream()
                    .sorted(Comparator.comparingInt(Animal::getEnergy).reversed() // najwięcej energii
                            .thenComparing(Animal::getAge).reversed() // najstarsze
                            .thenComparing(Animal::getOffspringNumber).reversed() // najwięcej dzieci
                            .thenComparing(a -> random.nextInt()) // losowe
                    )
                    .limit(2)
                    .toList();

            if(twoStrongestAnimals.size() == 2){
                GoodAnimal a1 = twoStrongestAnimals.get(0);
                GoodAnimal a2 = twoStrongestAnimals.get(1);
                a1.increaseOffspringNumber();
                a2.increaseOffspringNumber();
                Genome strongGenes = a1.getGenome();
                Genome weakGenes = a2.getGenome();
                Genome genes = Genome.crossGenes(
                        minMutationNum,maxMutationNum,
                        genomeLength,
                        strongGenes, a1.getEnergy(),
                        weakGenes,a2.getEnergy()
                );
                twoStrongestAnimals.forEach(a -> a.reduceEnergy(reproduceEnergy));
                GoodAnimal newAnimal = new GoodAnimal(position,genes,2*reproduceEnergy);
                newAnimals.add(newAnimal);
                map.addAnimal(newAnimal);
                System.out.println("  Stworzono dziecko: " + newAnimal.getPosition() +
                        ": energia: " + newAnimal.getEnergy());
                allAnimalsCnt++;
            }

            // Rozmnazanie pasozytow
            List<Parasite> parasites=animalsAtPos.stream().filter(a->a instanceof Parasite).map(a->(Parasite) a)
                    .filter(a->Animal.canReproduce(a.getEnergy(),minimalEnergyToReproduce)).toList();

            List<Parasite> twoStrongestParasites = parasites.stream()
                    .sorted(Comparator.comparingInt(Animal::getEnergy).reversed() // najwięcej energii
                            .thenComparing(Animal::getAge).reversed() // najstarsze
                            .thenComparing(Animal::getOffspringNumber).reversed() // najwięcej dzieci
                            .thenComparing(a -> random.nextInt()) // losowe
                    )
                    .limit(2)
                    .toList();

            if(twoStrongestParasites.size() == 2){
                Parasite a1 = twoStrongestParasites.get(0);
                Parasite a2 = twoStrongestParasites.get(1);
                a1.increaseOffspringNumber();
                a2.increaseOffspringNumber();
                Genome strongGenes = a1.getGenome();
                Genome weakGenes = a2.getGenome();
                Genome genes = Genome.crossGenes(
                        minMutationNum,maxMutationNum,
                        genomeLength,
                        strongGenes, a1.getEnergy(),
                        weakGenes,a2.getEnergy()
                );
                twoStrongestParasites.forEach(a -> a.reduceEnergy(reproduceEnergy));
                Parasite newParasite = new Parasite(position,genes,2*reproduceEnergy,parasiteEnergyLoss,parasiteEnergyGain);
                newAnimals.add(newParasite);
                map.addAnimal(newParasite);
                System.out.println("  Stworzono dziecko pasożytnicze: " + newParasite.getPosition() +
                        ": energia: " + newParasite.getEnergy());
                allAnimalsCnt++;
            }
        }
        animals.addAll(newAnimals);
    }

    public int averageEnergy() {
        if (animals.isEmpty()) return 0;
        int animalsCnt = animals.size();
        int sumEnergy = 0;
        for (Animal animal: animals){
            sumEnergy += animal.getEnergy();
        }
        return sumEnergy / animalsCnt;
    }

    public int averageLifespan() {
        if (allAnimalsCnt ==0) return 0;
        return ageCnt / allAnimalsCnt;
    }

    public int averageChildCount() {
        if (animals.isEmpty()) return 0;
        int animalsCnt = animals.size();
        int sumOffspring = 0;
        for (Animal animal: animals){
            sumOffspring += animal.getOffspringNumber();
        }
        return sumOffspring / animalsCnt;
    }


    public String mostPopularGenome(){
        if (animals.isEmpty()) return "BRAK";
        Map<String, Integer> genomes = new HashMap<>();
        for (Animal animal: animals){
            String genomeString = animal.getGenome().toString();
            genomes.put(genomeString, genomes.getOrDefault(genomeString, 0) + 1);
        }

        return genomes.keySet().stream().max(Comparator.comparingInt(genomes::get))
                .orElse("");
    }

    private void saveToCSV(){
        String dirName="stats";
        File dir = new File(dirName);
        if(!dir.exists()){
            dir.mkdirs();
        }

        String fileName = dirName+"/simulation_stats_" +this.hashCode()+ ".csv";
        File file  = new File(fileName);
        boolean exists = file.exists();

        try(PrintWriter writer = new PrintWriter(new FileWriter(file, true))){

            if (!exists) {
                writer.println("Dzien;Zwierzeta;Rosliny;WolnePola;SredniaEnergia;SredniaDlugoscZycia;NajpopularniejszyGenotyp");
            }

            int day = getDay();
            int animals = getAnimalCount();
            int plants = getPlantCount();
            int freeSpaces = getFreeSpaces();
            int avgEnergy = averageEnergy();
            int avgLifespan = averageLifespan();
            String popularGenome = mostPopularGenome();

            writer.printf("%d;%d;%d;%d;%d;%d;%s%n",
                    day, animals, plants, freeSpaces, avgEnergy, avgLifespan, popularGenome);

        }
        catch (IOException e){
            System.err.println(e.getMessage());
        }
    }

    public void togglePause() {
        this.paused = !this.paused;
    }

    public void setSleepTime(int sleepTime) {
        this.sleepTime = sleepTime;
    }

    public void setPresenter(SimulationPresenter presenter) {
        this.presenter = presenter;
    }
    public boolean isPaused() {
        return paused;
    }
    private boolean shouldContinue() {
        // Warunki stopu symulacji
        return !animals.isEmpty();
    }

    public void stop() {
        this.running = false;
    }

    // GETTERS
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
    public List<Animal> getAnimalsList(){
        return List.copyOf(animals);
    }
    public int getAnimalEnergy() {
        return animalEnergy;
    }

}
