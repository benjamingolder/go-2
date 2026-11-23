package ch.golders.backend.api;

import ch.golders.backend.application.ReservationService;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);

    private final ReservationService reservationService;
    private final VehicleRepository vehicleRepository;
    private final CurrentEmployeeProvider currentEmployeeProvider;

    public ReservationController(ReservationService reservationService,
            VehicleRepository vehicleRepository, CurrentEmployeeProvider currentEmployeeProvider) {
        this.reservationService = reservationService;
        this.vehicleRepository = vehicleRepository;
        this.currentEmployeeProvider = currentEmployeeProvider;
    }

    @GetMapping("/mine")
    public List<ReservationResponse> listMyReservations() {
        return reservationService.getReservationsFor(currentEmployeeProvider.getCurrentEmployee())
                .stream().map(ReservationResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(@Valid @RequestBody CreateReservationRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId());
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle not found.");
        }

        String id = UUID.randomUUID().toString();
        Reservation reservation = new Reservation(
                id,
                "GO-" + id.substring(0, 8).toUpperCase(),
                request.startDateTime(),
                request.endDateTime(),
                ReservationStatus.PROVISIONAL,
                vehicle,
                currentEmployeeProvider.getCurrentEmployee());
        Reservation saved = reservationService.reserve(reservation);
        log.info("Reservierung bestätigt.");
        return ReservationResponse.from(saved);
    }

    @PatchMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable String id) {
        Reservation reservation = reservationService.cancel(id, currentEmployeeProvider.getCurrentEmployee());
        log.info("Reservierung storniert.");
        return ReservationResponse.from(reservation);
    }

    @PatchMapping("/{id}/pickup")
    public ReservationResponse pickUp(@PathVariable String id) {
        Reservation reservation = reservationService.pickUp(id, currentEmployeeProvider.getCurrentEmployee());
        log.info("Fahrzeug übernommen.");
        return ReservationResponse.from(reservation);
    }

    @PatchMapping("/{id}/return")
    public ReservationResponse returnVehicle(@PathVariable String id) {
        Reservation reservation = reservationService.returnVehicle(id, currentEmployeeProvider.getCurrentEmployee());
        log.info("Fahrzeug zurückgegeben.");
        return ReservationResponse.from(reservation);
    }

    public record CreateReservationRequest(
            @NotBlank String vehicleId,
            @NotNull LocalDateTime startDateTime,
            @NotNull LocalDateTime endDateTime) {
    }

    public record ReservationResponse(
            String id,
            String reservationNumber,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            ReservationStatus status,
            VehicleController.VehicleResponse vehicle,
            String employeeId) {
        static ReservationResponse from(Reservation reservation) {
            return new ReservationResponse(
                    reservation.getId(), reservation.getReservationNumber(),
                    reservation.getStartDateTime(), reservation.getEndDateTime(),
                    reservation.getStatus(), VehicleController.VehicleResponse.from(reservation.getVehicle()),
                    reservation.getEmployee().getEntraId());
        }
    }
}
