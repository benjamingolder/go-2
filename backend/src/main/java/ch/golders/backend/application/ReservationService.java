package ch.golders.backend.application;

import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.EmployeeRepository;
import ch.golders.backend.domain.Role;
import ch.golders.backend.domain.VehicleRepository;
import ch.golders.backend.domain.VehicleStatus;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;

    public ReservationService(ReservationRepository reservationRepository,
            VehicleRepository vehicleRepository, EmployeeRepository employeeRepository) {
        this.reservationRepository = reservationRepository;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Reservation> getReservationsByVehicle(Vehicle vehicle) {
        return reservationRepository.findByVehicle(vehicle);
    }

    public List<Reservation> getReservationsFor(Employee employee) {
        if (employee.getRole() == Role.ADMIN) {
            return reservationRepository.findAll();
        }
        return reservationRepository.findByEmployee(employee);
    }

    private boolean reservationsOverlap(Reservation first, Reservation second) {
        return first.getEndDateTime().isAfter(second.getStartDateTime())
                && second.getEndDateTime().isAfter(first.getStartDateTime());
    }

    private boolean overlapsExistingReservations(Reservation newReservation) {
        List<Reservation> existingReservations = getReservationsByVehicle(newReservation.getVehicle());
        for (Reservation existingReservation : existingReservations) {
            if (reservationsOverlap(newReservation, existingReservation)
                    && existingReservation.getStatus() != ReservationStatus.CANCELLED) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public synchronized Reservation reserve(Reservation newReservation) {
        Vehicle vehicle = vehicleRepository.findByIdForUpdate(newReservation.getVehicle().getId());
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle not found.");
        }
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("This vehicle is not available.");
        }
        if (overlapsExistingReservations(newReservation)) {
            throw new IllegalStateException("The reservation overlaps an existing reservation.");
        }
        if (newReservation.getStatus() == ReservationStatus.PROVISIONAL) {
            newReservation.confirm();
        } else if (newReservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new IllegalArgumentException("New reservations must be provisional or confirmed.");
        }
        vehicleRepository.save(vehicle);
        employeeRepository.save(newReservation.getEmployee());
        reservationRepository.save(newReservation);
        return newReservation;
    }

    @Transactional
    public Reservation cancel(String id, Employee actor) {
        Reservation reservation = requireReservation(id, actor);
        reservation.cancel();
        reservationRepository.save(reservation);
        return reservation;
    }

    @Transactional
    public Reservation pickUp(String id, Employee actor) {
        Reservation reservation = requireReservation(id, actor);
        reservation.pickUp();
        reservation.getVehicle().setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(reservation.getVehicle());
        reservationRepository.save(reservation);
        return reservation;
    }

    @Transactional
    public Reservation returnVehicle(String id, Employee actor) {
        Reservation reservation = requireReservation(id, actor);
        reservation.complete();
        reservation.getVehicle().setStatus(VehicleStatus.AVAILABLE);
        vehicleRepository.save(reservation.getVehicle());
        reservationRepository.save(reservation);
        return reservation;
    }

    private Reservation requireReservation(String id, Employee actor) {
        Reservation reservation = reservationRepository.findById(id);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation not found.");
        }
        if (actor.getRole() != Role.ADMIN
                && !reservation.getEmployee().getEntraId().equals(actor.getEntraId())) {
            throw new SecurityException("You are not allowed to access this reservation.");
        }
        return reservation;
    }

}
