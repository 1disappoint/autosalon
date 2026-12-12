package ru.ngueu.autosalon.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.ngueu.autosalon.domain.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findAllByOrderByLastNameAscFirstNameAsc();

    Optional<Client> findByPhone(String phone);

    @Query("""
            select c from Client c
            where lower(c.lastName) like lower(concat('%', :q, '%'))
               or lower(c.firstName) like lower(concat('%', :q, '%'))
               or c.phone like concat('%', :q, '%')
            order by c.lastName, c.firstName
            """)
    List<Client> search(@Param("q") String query);
}
