package ru.ngueu.autosalon.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Передаёт имя пользователя приложения в сессию PostgreSQL,
 * чтобы триггеры аудита могли записать автора изменения.
 */
@Component
public class DbAuditContext {

    @PersistenceContext
    private EntityManager entityManager;

    private final boolean enabled;

    public DbAuditContext(@Value("${autosalon.db.use-stored-procedures:true}") boolean enabled) {
        this.enabled = enabled;
    }

    public void markCurrentUser(String username) {
        if (!enabled || username == null || username.isBlank()) {
            return;
        }
        entityManager.createNativeQuery("select set_config('autosalon.current_user', :username, true)")
                .setParameter("username", username)
                .getSingleResult();
    }
}
