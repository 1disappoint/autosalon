package ru.ngueu.autosalon.repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.ngueu.autosalon.domain.Car;
import ru.ngueu.autosalon.domain.CarStatus;

public interface CarRepository extends JpaRepository<Car, Long> {

    @EntityGraph(attributePaths = {"model", "model.brand", "supplier"})
    List<Car> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"model", "model.brand", "supplier"})
    List<Car> findByStatusOrderByIdDesc(CarStatus status);

    @EntityGraph(attributePaths = {"model", "model.brand", "supplier"})
    Optional<Car> findWithDetailsById(Long id);

    long countByStatus(CarStatus status);

    boolean existsByVin(String vin);

    @Query("select coalesce(sum(c.price), 0) from Car c where c.status = :status")
    BigDecimal sumPriceByStatus(@Param("status") CarStatus status);

    /** Автомобили, доступные для оформления сделки. */
    @EntityGraph(attributePaths = {"model", "model.brand"})
    @Query("select c from Car c where c.status in :statuses order by c.model.name")
    List<Car> findByStatuses(@Param("statuses") Collection<CarStatus> statuses);
}
