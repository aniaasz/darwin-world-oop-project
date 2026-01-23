package Model.Map;

import Model.Elements.*;
import Model.Util.Boundary;
import Model.Util.DirectedPosition;
import Model.Util.MapDirection;
import Model.Util.Vector2d;

import java.util.*;
import java.util.stream.Collectors;

public class WorldMap {

    private final Vector2d lowerLeft;
    private final Vector2d upperRight;

    private final Map<Vector2d, List<Animal>> animals = new HashMap<>();
    private final Map<Vector2d, Plant> plants = new HashMap<>();
    private final List<MapChangeListener> observers = new ArrayList<>();
    private final List<Vector2d> freeJungleFields = new ArrayList<>();
    private final List<Vector2d> freeSteppeFields = new ArrayList<>();

    // DŻUNGLA
    private final int jungleHeight;
    private final int jungleWidth;
    private final int jungleXStart;
    private final int jungleXEnd;
    private final int jungleYStart;
    private final int jungleYEnd;

    public WorldMap(int width, int height) {
        this.lowerLeft = new Vector2d(0,0);
        this.upperRight = new Vector2d(width-1,height-1);

        this.jungleHeight = (int) (height * 0.2);
        this.jungleWidth = width-1;
        this.jungleXStart = 0;
        this.jungleXEnd = jungleXStart+jungleWidth;
        this.jungleYStart = (height - jungleHeight) / 2;
        this.jungleYEnd = jungleYStart + jungleHeight;


        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Vector2d pos = new Vector2d(x, y);
                if (isJungle(pos)) {
                    freeJungleFields.add(pos);
                } else {
                    freeSteppeFields.add(pos);
                }
            }
        }

    }

    public Boundary getCurrentBounds() {
        return new Boundary(lowerLeft, upperRight);
    }

    // wszystkie zwierzęta na danej pozycji - do późniejszego rozmnażania
    public List<Animal> getAnimalsAt(Vector2d position) {
        return animals.getOrDefault(position, List.of());
    }

    public boolean isJungle(Vector2d position) {
        return position.getX() >= jungleXStart && position.getX() <= jungleXEnd &&
                position.getY() >= jungleYStart && position.getY() <= jungleYEnd;
    }


    // Zwierzęta
    public void addAnimal(Animal animal){
        Vector2d position = animal.getPosition();
        List<Animal> animalsAtPos = animals.computeIfAbsent(position, pos -> new ArrayList<>());
        animalsAtPos.add(animal);
        mapChanged("Animal placed at: " + position);
    }

    public void removeAnimal(Animal animal) {
        Vector2d pos = animal.getPosition();
        List<Animal> animalList = animals.get(pos);
        if (animalList != null) {
            animalList.remove(animal);
            if (animalList.isEmpty()) {
                animals.remove(pos);
            }
            mapChanged("Animal removed from: " + pos);
        }
    }

    private List<Animal> getAllAnimals() {
        List<Animal> allAnimals = new ArrayList<>();
        for (List<Animal> animalsAtPos : animals.values()) {
            allAnimals.addAll(animalsAtPos);
        }
        return allAnimals;
    }


    public void moveAnimal(Animal animal){
        Vector2d oldPos = animal.getPosition();
        removeAnimal(animal);
        animal.move(this);
        addAnimal(animal);
        mapChanged("Animal was moved from position " +oldPos+ "to position " + animal.getPosition());
    }
    
    public void parasiteMove(Parasite parasite){
        GoodAnimal host=parasite.getHost();
        if(host==null){ // jesli nie ma hosta
            moveAnimal(parasite); // ruch wg genotypu
            return;
        }
        parasite.checkIfShouldPanic();
        if(parasite.isInPanic()){
            moveAnimal(parasite); // ruch wg genotypu
            parasite.loseEnergyFromPanic();
            return;

        }
        // sledzi hosta
        Vector2d hostPosition = host.getPosition();
        for (MapDirection dir:MapDirection.values()){
            Vector2d newPos = hostPosition.add(dir.toUnitVector());
            if (!isOccupiedByAnimal(newPos)){
               forceMove(parasite, newPos);
               return;
            }
        }
        //jesli nie ma wolnych miejsc idzie na zajete (losujemy jakies miejsce w sasiedztwie hosta)
        MapDirection randomDir=MapDirection.getRandomDirection();
        Vector2d newPos = hostPosition.add(randomDir.toUnitVector());
        forceMove(parasite, newPos);
    }
    
    private void forceMove(Animal animal,Vector2d targetPos){
        DirectedPosition resolved=resolvePosition(targetPos,animal.getMapDirection());
        removeAnimal(animal);
        animal.setPosition(resolved.position());
        addAnimal(animal);
    }

    public Set<Vector2d> getAllAnimalPositions() {
        return getAllAnimals().stream()
                .map(Animal::getPosition)
                .collect(Collectors.toSet());
    }

    // Rośliny
    public void addPlant(Plant plant) {
        plants.put(plant.getPosition(), plant);
    }

    private Vector2d getRandomPlantPosition(){
        Random random = new Random();
        Vector2d position = null;

        // czy pojawia się w dżungli (80% szans)
        boolean spawnInJungle = random.nextDouble() < 0.8;

        if (spawnInJungle && !freeJungleFields.isEmpty()) {
            // losuj w dżungli
            position = freeJungleFields.get(random.nextInt(freeJungleFields.size()));
            freeJungleFields.remove(position);
        } else if (!spawnInJungle && !freeSteppeFields.isEmpty()) {
            // losuj na stepie
            position = freeSteppeFields.get(random.nextInt(freeSteppeFields.size()));
            freeSteppeFields.remove(position);
        }
        // jak wylosowała sie dżungla ale już jest cała zapełniona to losujemy na stepie
        else if (spawnInJungle && !freeSteppeFields.isEmpty()) {
            position = freeSteppeFields.get(random.nextInt(freeSteppeFields.size()));
            freeSteppeFields.remove(position);
        }

        return position;
    }

    public void addRandomPlant() {
        Vector2d position = getRandomPlantPosition();
        if (position != null) {
            Plant plant = new Plant(position);
            addPlant(plant);
        }
    }


    public void removePlant(Plant plant) {
        Vector2d pos = plant.getPosition();
        plants.remove(pos);
        if (isJungle(pos)) {
            freeJungleFields.add(pos);
        } else {
            freeSteppeFields.add(pos);
        }
    }

    public List<Plant> getAllPlants() {
        return new ArrayList<>(plants.values());
    }



    //
    public void addObserver(MapChangeListener observer) {
        observers.add(observer);
    }

    protected void mapChanged(String message){
        for(MapChangeListener observer : observers){
            observer.mapChanged(this, message);
        }
    }
    public boolean isOccupiedByAnimal(Vector2d position){
        return animals.containsKey(position);
    }


    public DirectedPosition resolvePosition(Vector2d pos, MapDirection direction){
        // zawijanie na bokach
        int x = (pos.getX() + upperRight.getX()+1)%(upperRight.getX()+1);
        int y = pos.getY();

        // odbijanie góra/dół
        if (y<lowerLeft.getY()){
            y = lowerLeft.getY()+1;
            direction = direction.opposite();
        }
        else if(y>upperRight.getY()){
            y = upperRight.getY()-1;
            direction = direction.opposite();
        }

        Vector2d position =  new Vector2d(x, y);

        return new DirectedPosition(position,direction) ;
    }

    // Statystyki

    public int animalCount() {
        return getAllAnimals().size();
    }

    public int plantCount() {
        return getAllPlants().size();
    }

    public int freeSpaces(){
        int allSpaces = (upperRight.getY()+1)*(upperRight.getX()+1);
        return Math.max(0,allSpaces-animalCount()-plantCount());
    }

    public Object objectAt(Vector2d pos) {
        List<Animal> animalsAtPos = animals.get(pos);
        if (animalsAtPos != null && !animalsAtPos.isEmpty()) {
            return animalsAtPos.getFirst();
        }
        return plants.get(pos);
    }

}
