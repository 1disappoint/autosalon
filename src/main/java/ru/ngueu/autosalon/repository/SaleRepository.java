package ru.ngueu.autosalon.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.ngueu.autosalon.domain.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @EntityGraph(attributePaths = {"car", "car.model", "car.model.brand", "client", "employee"})
    @Query("select s from Sale s order by s.saleDate desc, s.id desc")
    List<Sale> findAllDetailed();

    @EntityGraph(attributePaths = {"car", "car.model", "car.model.brand", "client", "employee"})
    @Query("select s from Sale s where s.saleDate between :from and :to order by s.saleDate desc")
    List<Sale> findBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
