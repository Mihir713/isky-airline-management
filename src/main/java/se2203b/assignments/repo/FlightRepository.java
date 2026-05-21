package se2203b.assignments.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import se2203b.assignments.domain.Flight;

import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    Optional<Flight> findByFlightNumber(String flightNumber);
    boolean existsByFlightNumber(String flightNumber);
    List<Flight> findAllByOrderByFlightNumberAsc();
}
