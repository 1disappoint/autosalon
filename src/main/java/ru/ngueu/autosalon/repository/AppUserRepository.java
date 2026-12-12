package ru.ngueu.autosalon.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ngueu.autosalon.domain.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @EntityGraph(attributePaths = {"employee"})
    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
