package se2203b.assignments.service;

import org.springframework.stereotype.Service;
import se2203b.assignments.domain.Flight;
import se2203b.assignments.repo.FlightRepository;

import java.util.List;
import java.util.Optional;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAllByOrderByFlightNumberAsc();
    }

    public Optional<Flight> getFlightByNumber(String flightNumber) {
        return flightRepository.findByFlightNumber(flightNumber);
    }

    public Flight addFlight(String flightNumber, String origin, String destination,
                            String departureTime, String arrivalTime, int capacity, double price) {
        if (flightRepository.existsByFlightNumber(flightNumber.trim().toUpperCase())) {
            throw new IllegalArgumentException("Flight number already exists: " + flightNumber);
        }
        Flight flight = new Flight(flightNumber.trim().toUpperCase(), origin.trim(),
                destination.trim(), departureTime.trim(), arrivalTime.trim(), capacity, price);
        return flightRepository.save(flight);
    }

    public Flight updateFlight(Flight flight) {
        return flightRepository.save(flight);
    }

    public void deleteFlight(Long id) {
        flightRepository.deleteById(id);
    }

    public int getFlightCount() {
        return (int) flightRepository.count();
    }
}
