package ru.ngueu.autosalon.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ngueu.autosalon.domain.Brand;

public interface BrandRepository extends JpaRepository<Brand, Long> {

    Optional<Brand> findByName(String name);
}
