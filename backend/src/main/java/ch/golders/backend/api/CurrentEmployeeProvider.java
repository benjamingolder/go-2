package ch.golders.backend.api;

import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.Role;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class CurrentEmployeeProvider {
    private final HttpServletRequest request;

    public CurrentEmployeeProvider(HttpServletRequest request) {
        this.request = request;
    }

    public Employee getCurrentEmployee() {
        String id = request.getHeader("X-Employee-Id");
        if (id == null || id.isBlank()) {
            id = "local-demo-user";
        }
        return new Employee(id, Role.EMPLOYEE);
    }
}
