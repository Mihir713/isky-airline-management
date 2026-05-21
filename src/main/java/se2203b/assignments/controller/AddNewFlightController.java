package se2203b.assignments.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import se2203b.assignments.SceneNavigator;
import se2203b.assignments.service.FlightService;

import java.net.URL;
import java.util.ResourceBundle;

@Component
@Scope("prototype")
public class AddNewFlightController implements Initializable {

    @FXML private TextField txtFlightNumber;
    @FXML private TextField txtOrigin;
    @FXML private TextField txtDestination;
    @FXML private TextField txtDepartureTime;
    @FXML private TextField txtArrivalTime;
    @FXML private TextField txtCapacity;
    @FXML private TextField txtPrice;
    @FXML private Label lblStatus;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private final FlightService flightService;

    @Autowired
    public AddNewFlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        lblStatus.setText("");
    }

    @FXML
    private void handleSave() {
        lblStatus.setText("");
        String flightNumber = txtFlightNumber.getText().trim();
        String origin = txtOrigin.getText().trim();
        String destination = txtDestination.getText().trim();
        String departureTime = txtDepartureTime.getText().trim();
        String arrivalTime = txtArrivalTime.getText().trim();
        String capacityStr = txtCapacity.getText().trim();
        String priceStr = txtPrice.getText().trim();

        if (flightNumber.isEmpty() || origin.isEmpty() || destination.isEmpty()
                || departureTime.isEmpty() || arrivalTime.isEmpty()
                || capacityStr.isEmpty() || priceStr.isEmpty()) {
            lblStatus.setText("All fields are required.");
            return;
        }

        int capacity;
        double price;
        try {
            capacity = Integer.parseInt(capacityStr);
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            lblStatus.setText("Capacity must be an integer and Price must be a number.");
            return;
        }

        try {
            flightService.addFlight(flightNumber, origin, destination, departureTime, arrivalTime, capacity, price);
            lblStatus.setStyle("-fx-text-fill: green;");
            lblStatus.setText("Flight " + flightNumber.toUpperCase() + " added successfully!");
            clearFields();
        } catch (IllegalArgumentException ex) {
            lblStatus.setStyle("-fx-text-fill: red;");
            lblStatus.setText(ex.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        SceneNavigator.setRoot(btnCancel.getScene(),
                "/se2203b/assignments/views/Main.fxml",
                "iSky Portal", 1000.0, 740.0);
    }

    private void clearFields() {
        txtFlightNumber.clear();
        txtOrigin.clear();
        txtDestination.clear();
        txtDepartureTime.clear();
        txtArrivalTime.clear();
        txtCapacity.clear();
        txtPrice.clear();
    }
}
