package ch.golders.backend.api;

import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import ch.golders.backend.domain.VehicleStatus;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleRepository vehicleRepository;

    public VehicleController(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping
    public List<VehicleResponse> listVehicles() {
        return vehicleRepository.findAll().stream().map(VehicleResponse::from).toList();
    }

    public record VehicleResponse(
            String id,
            String make,
            String model,
            int seats,
            int doors,
            String transmission,
            String licensePlate,
            double payloadCapacity,
            double cargoVolume,
            FuelType fuelType,
            VehicleStatus status) {
        static VehicleResponse from(Vehicle vehicle) {
            return new VehicleResponse(
                    vehicle.getId(), vehicle.getMake(), vehicle.getModel(), vehicle.getSeats(),
                    vehicle.getDoors(), vehicle.getTransmission(), vehicle.getLicensePlate(),
                    vehicle.getPayloadCapacity(), vehicle.getCargoVolume(), vehicle.getFuelType(),
                    vehicle.getStatus());
        }
    }
}
