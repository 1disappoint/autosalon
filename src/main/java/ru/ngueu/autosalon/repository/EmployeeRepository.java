package ru.ngueu.autosalon.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ngueu.autosalon.domain.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findAllByOrderByLastNameAsc();
}
