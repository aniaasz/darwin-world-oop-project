package Presenter;

import Model.Elements.Animal;
import Model.Elements.GoodAnimal;
import Model.Elements.Parasite;
import Model.Elements.Plant;
import Model.Map.MapChangeListener;
import Model.Map.WorldMap;
import Model.Simulation.Simulation;
import Model.Util.Boundary;
import Model.Util.Vector2d;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class SimulationPresenter implements MapChangeListener {

    private WorldMap worldMap;

    private static int CELL_WIDTH;
    private static int CELL_HEIGHT;

    private Simulation simulation;
    private Thread simulationThread;

    @FXML
    public Canvas mapGrid;

    @FXML
    private TextArea consoleArea;

    @FXML
    public Label dayLabel;

    @FXML
    public Label animalCountLabel;

    @FXML
    public Label plantCountLabel;

    @FXML
    public Label freeSpacesLabel;

    @FXML
    public TextField animalNumField;

    @FXML
    public TextField mapWidthField;
    @FXML
    public TextField mapHeightField;
    @FXML
    public TextField animalEnergyLossField;
    @FXML
    public TextField animalStartEnergyField;

    @FXML
    public TextField animalMinEnergyToReproduceField;

    @FXML
    public TextField animalEnergyToReproduce;
    @FXML
    public TextField grassNumField;
    @FXML
    public TextField grassEnergyField;

    @FXML
    public TextField grassGrowthField;

    @FXML
    public TextField genomeLengthField;

    @FXML
    public TextField minMutationNumField;

    @FXML
    public TextField maxMutationNumField;

    @FXML
    public TextField parasiteNumberField;

    @FXML
    public TextField parasiteEnergyLossField;

    @FXML
    public TextField parasiteEnergyGainField;

    @FXML
    public Label avgEnergyLabel;
    @FXML
    public Label avgLifespanLabel;
    @FXML
    public Label avgChildrenLabel;
    @FXML
    private Button pauseButton;
    @FXML
    public TextArea genotypesArea;
    @FXML
    private Slider speedSlider;
    @FXML
    private ComboBox<String> statsChart;
    @FXML
    private LineChart<Number, Number> chart;

    private XYChart.Series<Number, Number> currentChart = new XYChart.Series<>();

    @FXML
    public void initialize(){
        String [] items = {"liczba zwierzaków","liczba roślin","wolne pola","średnia energia zwierzaków","średnia długość życia","średnia ilość dzieci"};
        statsChart.getItems().addAll(items);
        chart.getData().add(currentChart);
        statsChart.setOnAction(event -> currentChart.getData().clear());
    }

    @FXML
    public void onPauseClicked() {
        if (simulation != null) {
            simulation.togglePause();

            if (simulation.isPaused()) {
                pauseButton.setText("Wznów");
            } else {
                pauseButton.setText("Zastopuj");
            }
        }
    }

    @FXML
    public void changeSpeed(){
        if (simulation != null) {
            int newSleepTime = (int) (10000 / speedSlider.getValue());
            simulation.setSleepTime(newSleepTime);
        }
    }

    @FXML
    public void onStopClicked() {
        if (simulation != null) {
            simulation.stop();
            simulation = null;
            pauseButton.setText("Zastopuj");

            Platform.runLater(() -> {
                clearGrid();
                dayLabel.setText("Dzień: 0");
                animalCountLabel.setText("Zwierzęta: 0");
                plantCountLabel.setText("Rośliny: 0");
                freeSpacesLabel.setText("Wolne pola: 0");
                avgEnergyLabel.setText("Średnia energia: 0");
                avgLifespanLabel.setText("Średnia długość życia: 0");
                avgChildrenLabel.setText("Średnia liczba dzieci: 0");
                genotypesArea.setText("");
            });
        }
    }


    public void setWorldMap(WorldMap worldMap) {
        this.worldMap = worldMap;
        worldMap.addObserver(this);
        drawMap();

    }
    public void log(String message) {
        Platform.runLater(() -> {
            consoleArea.appendText(message + "\n");
        });
    }


    private void clearGrid() {
        GraphicsContext graphics = mapGrid.getGraphicsContext2D();
        graphics.setFill(Color.WHITE);
        graphics.fillRect(0, 0, mapGrid.getWidth(), mapGrid.getHeight());
    }

    private void configureFont(GraphicsContext graphics, int size, Color black) {
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setTextBaseline(VPos.CENTER);
        graphics.setFont(new Font("Arial", size));
        graphics.setFill(black);
    }


    public void drawMap() {
        if (worldMap == null) {
            System.out.println("Brak mapy do narysowania");
            return;
        }
        Boundary bounds = worldMap.getCurrentBounds();
        int mapHeight = bounds.upperRight().getY() - bounds.lowerLeft().getY() + 1;
        int mapWidth = bounds.upperRight().getX() - bounds.lowerLeft().getX() + 1;

        mapGrid.setWidth((mapWidth+1) * CELL_WIDTH);
        mapGrid.setHeight((mapHeight+1) * CELL_HEIGHT);

        GraphicsContext graphics = mapGrid.getGraphicsContext2D();

        clearGrid();

        graphics.setStroke(Color.GRAY);
        graphics.setLineWidth(1);

        // Pionowe linie
        for (int x = 0; x < mapGrid.getWidth()+1; x += CELL_WIDTH) {
            graphics.strokeLine(x, 0, x, mapGrid.getHeight());
        }
        // Poziome linie
        for (int y = 0; y <= mapGrid.getHeight()+1; y += CELL_HEIGHT) {
            graphics.strokeLine(0, y, mapGrid.getWidth(), y);
        }

        configureFont(graphics, CELL_HEIGHT/2, Color.BLACK);
        graphics.setFont(Font.font("Segoe UI Emoji", CELL_HEIGHT * 0.7));

        for(int x = 0; x<mapWidth+1;x++){
            for(int y = 0; y<mapHeight+1;y++){

                if (x ==0 && y==0){
                    graphics.fillText("y/x",CELL_WIDTH/2,CELL_HEIGHT/2);
                }
                else if(x==0){
                    graphics.fillText(String.valueOf(bounds.lowerLeft().getY()+(mapHeight-y)),CELL_WIDTH/2,CELL_HEIGHT/2+y*CELL_HEIGHT);
                }
                else if(y==0){
                    graphics.fillText(String.valueOf(bounds.lowerLeft().getX()+x-1),CELL_WIDTH/2+x*CELL_WIDTH,CELL_HEIGHT/2);
                }
                else{

                    Vector2d pos = new Vector2d(bounds.lowerLeft().getX()+(x-1), bounds.lowerLeft().getY()+(mapHeight-y));
                    Object object = worldMap.objectAt(pos);

                    if (object instanceof Plant){
                        graphics.fillText("\uD83E\uDEB7",CELL_WIDTH/2+x*CELL_WIDTH,CELL_HEIGHT/2+y*CELL_HEIGHT);
                    }
                    else if (object instanceof GoodAnimal){
                        if(((GoodAnimal) object).getAge()<=5){
                            graphics.fillText("\uD83D\uDC22", CELL_WIDTH / 2 + x * CELL_WIDTH, CELL_HEIGHT / 2 + y * CELL_HEIGHT);

                        }else {
                            graphics.fillText("\uD83D\uDC38", CELL_WIDTH / 2 + x * CELL_WIDTH, CELL_HEIGHT / 2 + y * CELL_HEIGHT);
                        }
                        configureFont(graphics, 5, Color.GREENYELLOW);
                        double energyRatio = (double) ((GoodAnimal) object).getEnergy() / 100; // todo:: ustalenie skalowania energii
                        double barWidth = Math.min(1, energyRatio) * (CELL_WIDTH - 4); // aby nie wyszło poza komórkę

                        graphics.fillRect(x * CELL_WIDTH + 2, (y + 1) * CELL_HEIGHT - 5, barWidth,5);

                        configureFont(graphics, CELL_HEIGHT/2, Color.BLACK);
                        graphics.setFont(Font.font("Segoe UI Emoji", CELL_HEIGHT * 0.7));

                    } else if (object instanceof Parasite) {
                        graphics.fillText("\uD83D\uDC1B",CELL_WIDTH/2+x*CELL_WIDTH,CELL_HEIGHT/2+y*CELL_HEIGHT);

                        configureFont(graphics, 5, Color.ORANGERED);
                        double energyRatio = (double) ((Parasite) object).getEnergy() / 100; // todo:: ustalenie skalowania energii
                        double barWidth = Math.min(1, energyRatio) * (CELL_WIDTH - 4); // aby nie wyszło poza komórkę

                        graphics.fillRect(x * CELL_WIDTH + 2, (y + 1) * CELL_HEIGHT - 5, barWidth,5);

                        configureFont(graphics, CELL_HEIGHT/2, Color.BLACK);
                        graphics.setFont(Font.font("Segoe UI Emoji", CELL_HEIGHT * 0.7));
                    }
                }
            }
        }


    }

    public void onSimulationStartClicked(){
        startSimulation(true);

    }
    public void onParasiteSimulationStartClicked(ActionEvent actionEvent) {
        startSimulation(false);
    }

    public void startSimulation(boolean basic_mode){
        if (simulation != null) {
            simulation.stop();
        }
        currentChart.getData().clear();
        System.out.println("START SYMULACJI");
        simulation=getConfiguration(basic_mode);
        simulation.setPresenter(this);
        int sleepTime = (int) (10000 / speedSlider.getValue());
        simulation.setSleepTime(sleepTime);
        setWorldMap(simulation.getMap());

        Platform.runLater(this::drawMap);

        simulationThread = new Thread(simulation);
        simulationThread.setDaemon(true);
        simulationThread.start();

    }

    public void mapChanged(WorldMap worldMap, String message) {
        Platform.runLater(this::drawMap);

    }

    public void updateStatistics(Simulation simulation) {
        Platform.runLater(() -> {
            dayLabel.setText("Dzień: " + simulation.getDay());
            animalCountLabel.setText("Zwierzęta: " + simulation.getAnimalCount());
            plantCountLabel.setText("Rośliny: " + simulation.getPlantCount());
            freeSpacesLabel.setText("Wolne pola: " + simulation.getFreeSpaces());
            avgEnergyLabel.setText("Średnia energia: " + simulation.averageEnergy());
            avgLifespanLabel.setText("Średnia długość życia: " + simulation.averageLifespan());
            avgChildrenLabel.setText("Średnia liczba dzieci: " + simulation.averageChildCount());
            genotypesArea.setText( simulation.mostPopularGenome());
            updateChart();
        });
    }

    private void updateChart(){
        int axisX = simulation.getDay();
        double axisY = 0;

        // {"liczba zwierzaków","liczba roślin","wolne pola","średnia energia zwierzaków","średnia długość życia", "średnia ilość dzieci"};
        switch (statsChart.getValue()){
            case "liczba zwierzaków" -> axisY = simulation.getAnimalCount();
            case "liczba roślin" -> axisY = simulation.getPlantCount();
            case "wolne pola" -> axisY = simulation.getFreeSpaces();
            case "średnia energia zwierzaków" -> axisY = simulation.averageEnergy();
            case "średnia długość życia" -> axisY = simulation.averageLifespan();
            case "średnia ilość dzieci" -> axisY = simulation.averageChildCount();
        }

        currentChart.getData().add(new XYChart.Data<>(axisX, axisY));

    }


    public Simulation getConfiguration(boolean basic_mode) {
        int animalNum = Integer.parseInt(animalNumField.getText());
        int mapWidth = Integer.parseInt(mapWidthField.getText());
        int mapHeight = Integer.parseInt(mapHeightField.getText());
        int animalEnergy=Integer.parseInt(animalStartEnergyField.getText());
        int animalEnergyLoss=Integer.parseInt(animalEnergyLossField.getText());
        int minEnergyToReproduce=Integer.parseInt(animalMinEnergyToReproduceField.getText());
        int reproduceEnergy=Integer.parseInt(animalEnergyToReproduce.getText());
        int grassNum = Integer.parseInt(grassNumField.getText());
        int grassEnergy=Integer.parseInt(grassEnergyField.getText());
        int grassGrowth=Integer.parseInt(grassGrowthField.getText());
        int genomeLength=Integer.parseInt(genomeLengthField.getText());
        int minMutationNum=Integer.parseInt(minMutationNumField.getText());
        int maxMutationNum=Integer.parseInt(maxMutationNumField.getText());
        int parasiteNum=Integer.parseInt(parasiteNumberField.getText());
        int parasiteEnergyLoss=Integer.parseInt(parasiteEnergyLossField.getText());
        int parasiteEnergyGain=Integer.parseInt(parasiteEnergyGainField.getText());
        Simulation simulation;
        if (basic_mode) {
            simulation = new Simulation(
                    mapHeight,
                    mapWidth,
                    grassNum,
                    grassEnergy,
                    grassGrowth,
                    animalNum,
                    animalEnergy,
                    animalEnergyLoss,
                    minEnergyToReproduce,
                    reproduceEnergy,
                    minMutationNum,
                    maxMutationNum,
                    genomeLength,
                    0,
                    0,
                    0);
        }else{
            simulation = new Simulation(
                    mapHeight,
                    mapWidth,
                    grassNum,
                    grassEnergy,
                    grassGrowth,
                    animalNum,
                    animalEnergy,
                    animalEnergyLoss,
                    minEnergyToReproduce,
                    reproduceEnergy,
                    minMutationNum,
                    maxMutationNum,
                    genomeLength,
                    parasiteNum,
                    parasiteEnergyGain,
                    parasiteEnergyLoss);
        }

        //todo:: sprawdzenie dla innych liczb
        int mapSize = Math.max(mapHeight, mapWidth);
        if (mapSize > 50){
            CELL_HEIGHT = Math.max(800 / mapSize, 8);;
        } else if (mapSize>10) {
            CELL_HEIGHT = 600/mapSize;
        }
        else
        {
            CELL_HEIGHT = 40;
        }


        CELL_WIDTH=CELL_HEIGHT;
            return simulation;
    }


}
