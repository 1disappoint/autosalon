package ru.ngueu.autosalon.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.ngueu.autosalon.domain.CarModel;

public interface CarModelRepository extends JpaRepository<CarModel, Long> {

    @EntityGraph(attributePaths = {"brand"})
    @Query("select m from CarModel m order by m.brand.name, m.name")
    List<CarModel> findAllOrdered();
}
