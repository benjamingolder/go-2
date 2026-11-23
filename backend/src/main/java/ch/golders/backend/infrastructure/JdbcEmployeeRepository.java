package ch.golders.backend.infrastructure;

import ch.golders.backend.domain.Employee;
import ch.golders.backend.domain.EmployeeRepository;
import ch.golders.backend.domain.Role;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcEmployeeRepository implements EmployeeRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcEmployeeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Employee findByEntraId(String entraId) {
        List<Employee> employees = jdbcTemplate.query(
                "SELECT entra_id, role FROM go_employee WHERE entra_id=?",
                (rs, rowNum) -> new Employee(rs.getString("entra_id"), Role.valueOf(rs.getString("role"))),
                entraId);
        return employees.stream().findFirst().orElse(null);
    }

    @Override
    public void save(Employee employee) {
        int updated = jdbcTemplate.update(
                "UPDATE go_employee SET role=? WHERE entra_id=?",
                employee.getRole().name(), employee.getEntraId());
        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO go_employee (entra_id, role) VALUES (?, ?)",
                    employee.getEntraId(), employee.getRole().name());
        }
    }
}
