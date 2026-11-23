package ch.golders.backend;

import ch.golders.backend.domain.FuelType;
import ch.golders.backend.domain.Vehicle;
import ch.golders.backend.domain.VehicleRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:reservation-api-tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ReservationApiTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Test
    void reservationCanBeCreatedListedPickedUpAndReturned(CapturedOutput output) throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String vehicleId = "test-" + suffix;
        vehicleRepository.save(new Vehicle(
                vehicleId, "Test", "GO", 5, 5, "Automatik",
                "T-" + suffix, 400, 400, FuelType.ELECTRIC));

        LocalDateTime start = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(2);
        String requestBody = "{\"vehicleId\":\"" + vehicleId
                + "\",\"startDateTime\":\"" + start
                + "\",\"endDateTime\":\"" + end + "\"}";

        String response = mockMvc.perform(post("/api/reservations")
                        .header("X-Employee-Id", "test-employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andReturn().getResponse().getContentAsString();
        Matcher idMatcher = Pattern.compile("\"id\":\"([^\"]+)\"").matcher(response);
        org.junit.jupiter.api.Assertions.assertTrue(idMatcher.find(), "API response should include reservation ID");
        String reservationId = idMatcher.group(1);

        mockMvc.perform(post("/api/reservations")
                        .header("X-Employee-Id", "test-employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/reservations/mine").header("X-Employee-Id", "test-employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(reservationId));

        mockMvc.perform(get("/api/reservations/mine").header("X-Employee-Id", "another-employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(patch("/api/reservations/{id}/pickup", reservationId)
                        .header("X-Employee-Id", "another-employee"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/reservations/{id}/pickup", reservationId)
                        .header("X-Employee-Id", "test-employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(patch("/api/reservations/{id}/return", reservationId)
                        .header("X-Employee-Id", "test-employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        assertTrue(output.getOut().contains("Reservierung bestätigt."));
        assertTrue(output.getOut().contains("Anfrage wegen eines Konflikts abgelehnt."));
        assertTrue(output.getOut().contains("Anfrage wegen fehlender Berechtigung abgelehnt."));
        assertTrue(output.getOut().contains("Fahrzeug übernommen."));
        assertTrue(output.getOut().contains("Fahrzeug zurückgegeben."));
        assertFalse(output.getOut().contains("test-employee"));
    }

    @Test
    void requestsWithoutIdentityUseTheLocalDemoUser(CapturedOutput output) throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String vehicleId = "demo-" + suffix;
        vehicleRepository.save(new Vehicle(
                vehicleId, "Test", "Demo", 5, 5, "Automatik",
                "D-" + suffix, 400, 400, FuelType.ELECTRIC));

        String body = "{\"vehicleId\":\"" + vehicleId
                + "\",\"startDateTime\":\"2030-01-01T10:00:00\""
                + ",\"endDateTime\":\"2030-01-01T11:00:00\"}";
        String response = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value("local-demo-user"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andReturn().getResponse().getContentAsString();

        mockMvc.perform(get("/api/reservations/mine"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicle.id").value(vehicleId));

        Matcher idMatcher = Pattern.compile("\"id\":\"([^\"]+)\"").matcher(response);
        assertTrue(idMatcher.find());
        mockMvc.perform(patch("/api/reservations/{id}/cancel", idMatcher.group(1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        assertTrue(output.getOut().contains("Reservierung storniert."));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        assertTrue(output.getOut().contains("Anfrage wegen ungültiger Eingaben abgelehnt."));
    }
}
