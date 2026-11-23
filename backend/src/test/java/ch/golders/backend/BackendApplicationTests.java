package ch.golders.backend;

import ch.golders.backend.application.ReservationService;
import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.ReservationRepository;
import ch.golders.backend.domain.ReservationStatus;
import ch.golders.backend.domain.Role;
import ch.golders.backend.domain.Reservation;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:backend-context-tests;DB_CLOSE_DELAY=-1")
class BackendApplicationTests {

	@Autowired
	ReservationService reservationService;

	@Autowired
	ReservationRepository reservationRepository;

	@Autowired
	VehicleRepository vehicleRepository;

	@Test
	void reservationIsSaved() {
		String id = UUID.randomUUID().toString();
		LocalDateTime startDateTime = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);
		Employee employee = new Employee("1234", Role.EMPLOYEE);
		Vehicle vehicle1 = new Vehicle(id, "VW", "Golf", 4, 5, "Test",
				"TG" + id.substring(0, 6), 1234, 1234, FuelType.DIESEL);
		vehicleRepository.save(vehicle1);
		Reservation reservation1 = new Reservation(id, "GO-" + id, startDateTime, startDateTime.plusHours(1),
				ReservationStatus.PROVISIONAL, vehicle1, employee);

		reservationService.reserve(reservation1);
		Reservation retrievedReservation = reservationRepository.findById(id);
		assertEquals(reservation1.getId(), retrievedReservation.getId());
	}

	@Test
	void contextLoads() {
	}

}
