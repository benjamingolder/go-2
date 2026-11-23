package ch.golders.backend.domain;

import java.time.LocalDateTime;

public class Reservation {
    private final String id;
    private final String reservationNumber;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private ReservationStatus status;
    private final Vehicle vehicle;
    private final Employee employee;

    public Reservation(String id, String reservationNumber, LocalDateTime startDateTime, LocalDateTime endDateTime,
            ReservationStatus status, Vehicle vehicle, Employee employee) {

        if (startDateTime == null || endDateTime == null || !startDateTime.isBefore(endDateTime)) {
            throw new IllegalArgumentException("The start date and time must be before the end date and time.");
        }

        this.id = java.util.Objects.requireNonNull(id);
        this.reservationNumber = java.util.Objects.requireNonNull(reservationNumber);
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.status = java.util.Objects.requireNonNull(status);
        this.vehicle = java.util.Objects.requireNonNull(vehicle);
        this.employee = java.util.Objects.requireNonNull(employee);
    }

    public String getId() {
        return id;
    }

    public String getReservationNumber() {
        return reservationNumber;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void confirm() {
        if (status != ReservationStatus.PROVISIONAL) {
            throw new IllegalStateException("Only provisional reservations can be confirmed.");
        }
        status = ReservationStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == ReservationStatus.ACTIVE || status == ReservationStatus.COMPLETED
                || status == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("This reservation cannot be cancelled.");
        }
        status = ReservationStatus.CANCELLED;
    }

    public void pickUp() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed reservations can be picked up.");
        }
        status = ReservationStatus.ACTIVE;
    }

    public void complete() {
        if (status != ReservationStatus.ACTIVE) {
            throw new IllegalStateException("Only active reservations can be returned.");
        }
        status = ReservationStatus.COMPLETED;
    }
}
