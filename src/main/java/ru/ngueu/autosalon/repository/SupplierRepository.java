package ru.ngueu.autosalon.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ngueu.autosalon.domain.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    List<Supplier> findAllByOrderByNameAsc();
}
