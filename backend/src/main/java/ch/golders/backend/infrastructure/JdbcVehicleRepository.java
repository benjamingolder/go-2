package ch.golders.backend.infrastructure;

import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import ch.golders.backend.domain.VehicleStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcVehicleRepository implements VehicleRepository {
    private static final RowMapper<Vehicle> VEHICLE_MAPPER = JdbcVehicleRepository::mapVehicle;

    private final JdbcTemplate jdbcTemplate;

    public JdbcVehicleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(Vehicle vehicle) {
        int updated = jdbcTemplate.update("""
                UPDATE go_vehicle SET make=?, model=?, seats=?, doors=?, transmission=?,
                    license_plate=?, payload_capacity=?, cargo_volume=?, fuel_type=?, status=?
                WHERE id=?
                """,
                vehicle.getMake(), vehicle.getModel(), vehicle.getSeats(), vehicle.getDoors(),
                vehicle.getTransmission(), vehicle.getLicensePlate(), vehicle.getPayloadCapacity(),
                vehicle.getCargoVolume(), vehicle.getFuelType().name(), vehicle.getStatus().name(),
                vehicle.getId());

        if (updated == 0) {
            jdbcTemplate.update("""
                    INSERT INTO go_vehicle (id, make, model, seats, doors, transmission,
                        license_plate, payload_capacity, cargo_volume, fuel_type, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    vehicle.getId(), vehicle.getMake(), vehicle.getModel(), vehicle.getSeats(),
                    vehicle.getDoors(), vehicle.getTransmission(), vehicle.getLicensePlate(),
                    vehicle.getPayloadCapacity(), vehicle.getCargoVolume(), vehicle.getFuelType().name(),
                    vehicle.getStatus().name());
        }
    }

    @Override
    public Vehicle findById(String id) {
        return jdbcTemplate.query("SELECT * FROM go_vehicle WHERE id=?", VEHICLE_MAPPER, id)
                .stream().findFirst().orElse(null);
    }

    @Override
    public Vehicle findByIdForUpdate(String id) {
        return jdbcTemplate.query("SELECT * FROM go_vehicle WHERE id=? FOR UPDATE", VEHICLE_MAPPER, id)
                .stream().findFirst().orElse(null);
    }

    @Override
    public List<Vehicle> findAll() {
        return jdbcTemplate.query("SELECT * FROM go_vehicle ORDER BY make, model", VEHICLE_MAPPER);
    }

    @Override
    public void delete(Vehicle vehicle) {
        jdbcTemplate.update("DELETE FROM go_vehicle WHERE id=?", vehicle.getId());
    }

    private static Vehicle mapVehicle(ResultSet rs, int rowNum) throws SQLException {
        Vehicle vehicle = new Vehicle(
                rs.getString("id"),
                rs.getString("make"),
                rs.getString("model"),
                rs.getInt("seats"),
                rs.getInt("doors"),
                rs.getString("transmission"),
                rs.getString("license_plate"),
                rs.getDouble("payload_capacity"),
                rs.getDouble("cargo_volume"),
                FuelType.valueOf(rs.getString("fuel_type")));
        vehicle.setStatus(VehicleStatus.valueOf(rs.getString("status")));
        return vehicle;
    }
}
