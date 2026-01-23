package Presenter;

import Model.Simulation.Simulation;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class ConfigurationPresenter {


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

    public void openNewSimulationWindow(boolean basicMode) {
        try {
            Simulation simulation = setConfiguration(basicMode);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/simulation.fxml"));
            BorderPane root = loader.load();

            SimulationPresenter presenter = loader.getController();

            Stage stage = new Stage();
            stage.setTitle(basicMode ? "Tryb Podstawowy" : "Tryb Pasożyty");
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.maximizedProperty().addListener((a, b, clicked) -> {
                if (clicked) {
                    stage.setMaximized(false);
                    stage.setFullScreen(true);
                }
            });
            stage.show();

            presenter.startSimulation(simulation);

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

    }

    @FXML
    public void onSimulationStartClicked(){
        try {
            openNewSimulationWindow(true);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
    @FXML
    public void onParasiteSimulationStartClicked() {
        try {
            openNewSimulationWindow(false);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }


    public Simulation setConfiguration(boolean basic_mode) {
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
        if (basic_mode) {
            return new Simulation(mapHeight, mapWidth, grassNum, grassEnergy, grassGrowth, animalNum,
                    animalEnergy, animalEnergyLoss, minEnergyToReproduce, reproduceEnergy, minMutationNum,
                    maxMutationNum, genomeLength, 0, 0, 0);
        }else{
            return new Simulation(mapHeight, mapWidth, grassNum, grassEnergy, grassGrowth, animalNum,
                    animalEnergy, animalEnergyLoss, minEnergyToReproduce, reproduceEnergy, minMutationNum,
                    maxMutationNum, genomeLength, parasiteNum, parasiteEnergyGain, parasiteEnergyLoss);
        }

    }



}
