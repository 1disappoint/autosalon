package ru.ngueu.autosalon.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ngueu.autosalon.domain.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop20ByOrderByChangedAtDesc();
}
