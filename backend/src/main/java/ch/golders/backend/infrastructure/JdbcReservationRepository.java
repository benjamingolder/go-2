package ch.golders.backend.infrastructure;

import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.Role;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcReservationRepository implements ReservationRepository {
    private static final String SELECT_RESERVATION = """
            SELECT r.id AS reservation_id, r.reservation_number, r.start_date_time,
                r.end_date_time, r.status AS reservation_status,
                v.id AS vehicle_id, v.make, v.model, v.seats, v.doors, v.transmission,
                v.license_plate, v.payload_capacity, v.cargo_volume, v.fuel_type,
                v.status AS vehicle_status,
                e.entra_id, e.role
            FROM go_reservation r
            JOIN go_vehicle v ON v.id = r.vehicle_id
            JOIN go_employee e ON e.entra_id = r.employee_entra_id
            """;

    private static final RowMapper<Reservation> RESERVATION_MAPPER =
            JdbcReservationRepository::mapReservation;

    private final JdbcTemplate jdbcTemplate;

    public JdbcReservationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(Reservation reservation) {
        int updated = jdbcTemplate.update("""
                UPDATE go_reservation
                SET reservation_number=?, start_date_time=?, end_date_time=?, status=?,
                    vehicle_id=?, employee_entra_id=?
                WHERE id=?
                """,
                reservation.getReservationNumber(), reservation.getStartDateTime(),
                reservation.getEndDateTime(), reservation.getStatus().name(),
                reservation.getVehicle().getId(), reservation.getEmployee().getEntraId(),
                reservation.getId());
        if (updated == 0) {
            jdbcTemplate.update("""
                    INSERT INTO go_reservation
                        (id, reservation_number, start_date_time, end_date_time, status,
                            vehicle_id, employee_entra_id)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """,
                    reservation.getId(), reservation.getReservationNumber(),
                    reservation.getStartDateTime(), reservation.getEndDateTime(),
                    reservation.getStatus().name(), reservation.getVehicle().getId(),
                    reservation.getEmployee().getEntraId());
        }
    }

    @Override
    public Reservation findById(String id) {
        return query(SELECT_RESERVATION + " WHERE r.id=?", id).stream().findFirst().orElse(null);
    }

    @Override
    public List<Reservation> findAll() {
        return jdbcTemplate.query(SELECT_RESERVATION + " ORDER BY r.start_date_time", RESERVATION_MAPPER);
    }

    @Override
    public List<Reservation> findByEmployee(Employee employee) {
        return jdbcTemplate.query(
                SELECT_RESERVATION + " WHERE e.entra_id=? ORDER BY r.start_date_time",
                RESERVATION_MAPPER, employee.getEntraId());
    }

    @Override
    public List<Reservation> findByVehicle(Vehicle vehicle) {
        return jdbcTemplate.query(
                SELECT_RESERVATION + " WHERE v.id=? ORDER BY r.start_date_time",
                RESERVATION_MAPPER, vehicle.getId());
    }

    private List<Reservation> query(String sql, String id) {
        return jdbcTemplate.query(sql, RESERVATION_MAPPER, id);
    }

    private static Reservation mapReservation(ResultSet rs, int rowNum) throws SQLException {
        Vehicle vehicle = new Vehicle(
                rs.getString("vehicle_id"), rs.getString("make"), rs.getString("model"),
                rs.getInt("seats"), rs.getInt("doors"), rs.getString("transmission"),
                rs.getString("license_plate"), rs.getDouble("payload_capacity"),
                rs.getDouble("cargo_volume"), FuelType.valueOf(rs.getString("fuel_type")));
        vehicle.setStatus(VehicleStatus.valueOf(rs.getString("vehicle_status")));

        Employee employee = new Employee(
                rs.getString("entra_id"), Role.valueOf(rs.getString("role")));
        return new Reservation(
                rs.getString("reservation_id"), rs.getString("reservation_number"),
                rs.getTimestamp("start_date_time").toLocalDateTime(),
                rs.getTimestamp("end_date_time").toLocalDateTime(),
                ReservationStatus.valueOf(rs.getString("reservation_status")), vehicle, employee);
    }
}
