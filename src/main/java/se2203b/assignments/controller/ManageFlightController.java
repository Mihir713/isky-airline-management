package se2203b.assignments.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import se2203b.assignments.SceneNavigator;
import se2203b.assignments.domain.Flight;
import se2203b.assignments.service.FlightService;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
@Scope("prototype")
public class ManageFlightController implements Initializable {

    @FXML private TableView<Flight> flightTable;
    @FXML private TableColumn<Flight, String> colFlightNumber;
    @FXML private TableColumn<Flight, String> colOrigin;
    @FXML private TableColumn<Flight, String> colDestination;
    @FXML private TableColumn<Flight, String> colDeparture;
    @FXML private TableColumn<Flight, String> colArrival;
    @FXML private TableColumn<Flight, Integer> colCapacity;
    @FXML private TableColumn<Flight, Double> colPrice;

    @FXML private TextField txtEditOrigin;
    @FXML private TextField txtEditDestination;
    @FXML private TextField txtEditDeparture;
    @FXML private TextField txtEditArrival;
    @FXML private TextField txtEditCapacity;
    @FXML private TextField txtEditPrice;
    @FXML private Label lblStatus;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnBack;

    private final FlightService flightService;
    private Flight selectedFlight;

    @Autowired
    public ManageFlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colFlightNumber.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFlightNumber()));
        colOrigin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrigin()));
        colDestination.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestination()));
        colDeparture.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepartureTime()));
        colArrival.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getArrivalTime()));
        colCapacity.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapacity()).asObject());
        colPrice.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPrice()).asObject());

        loadFlights();

        flightTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            selectedFlight = selected;
            if (selected != null) {
                txtEditOrigin.setText(selected.getOrigin());
                txtEditDestination.setText(selected.getDestination());
                txtEditDeparture.setText(selected.getDepartureTime());
                txtEditArrival.setText(selected.getArrivalTime());
                txtEditCapacity.setText(String.valueOf(selected.getCapacity()));
                txtEditPrice.setText(String.valueOf(selected.getPrice()));
                btnUpdate.setDisable(false);
                btnDelete.setDisable(false);
                lblStatus.setText("");
            }
        });

        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);
    }

    private void loadFlights() {
        List<Flight> flights = flightService.getAllFlights();
        flightTable.setItems(FXCollections.observableArrayList(flights));
    }

    @FXML
    private void handleUpdate() {
        if (selectedFlight == null) return;
        lblStatus.setText("");
        try {
            selectedFlight.setOrigin(txtEditOrigin.getText().trim());
            selectedFlight.setDestination(txtEditDestination.getText().trim());
            selectedFlight.setDepartureTime(txtEditDeparture.getText().trim());
            selectedFlight.setArrivalTime(txtEditArrival.getText().trim());
            selectedFlight.setCapacity(Integer.parseInt(txtEditCapacity.getText().trim()));
            selectedFlight.setPrice(Double.parseDouble(txtEditPrice.getText().trim()));
            flightService.updateFlight(selectedFlight);
            loadFlights();
            lblStatus.setStyle("-fx-text-fill: green;");
            lblStatus.setText("Flight updated successfully.");
        } catch (NumberFormatException e) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText("Invalid capacity or price value.");
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedFlight == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete flight " + selectedFlight.getFlightNumber() + "?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            flightService.deleteFlight(selectedFlight.getId());
            selectedFlight = null;
            btnUpdate.setDisable(true);
            btnDelete.setDisable(true);
            clearEditFields();
            loadFlights();
            lblStatus.setStyle("-fx-text-fill: green;");
            lblStatus.setText("Flight deleted.");
        }
    }

    @FXML
    private void handleBack() {
        SceneNavigator.setRoot(btnBack.getScene(),
                "/se2203b/assignments/views/Main.fxml",
                "iSky Portal", 1000.0, 740.0);
    }

    private void clearEditFields() {
        txtEditOrigin.clear();
        txtEditDestination.clear();
        txtEditDeparture.clear();
        txtEditArrival.clear();
        txtEditCapacity.clear();
        txtEditPrice.clear();
    }
}
