package ch.golders.backend.infrastructure;

import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataConfiguration {
    @Bean
    ApplicationRunner seedVehicles(VehicleRepository vehicleRepository) {
        return args -> {
            if (!vehicleRepository.findAll().isEmpty()) {
                return;
            }

            List.of(
                    new Vehicle("car-001", "Volkswagen", "ID.3", 5, 5, "Automatik",
                            "TG 123456", 420, 385, FuelType.ELECTRIC),
                    new Vehicle("car-002", "Škoda", "Octavia", 5, 5, "Automatik",
                            "TG 234567", 550, 600, FuelType.DIESEL),
                    new Vehicle("car-003", "Toyota", "Corolla Touring Sports", 5, 5, "Automatik",
                            "TG 345678", 500, 596, FuelType.HYBRID))
                    .forEach(vehicleRepository::save);
        };
    }
}
