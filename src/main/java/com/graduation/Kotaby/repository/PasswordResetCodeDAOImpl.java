package com.graduation.Kotaby.repository;

import com.graduation.Kotaby.entity.primary.PasswordResetCode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PasswordResetCodeDAOImpl implements PasswordResetCodeDAO {

    @PersistenceContext(unitName = "primary")
    private final EntityManager entityManager;

    public PasswordResetCodeDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<PasswordResetCode> findByUserId(long userId) {
        return entityManager.createQuery("from PasswordResetCode where userId = :userId", PasswordResetCode.class)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst();
    }

    @Override
    public void save(PasswordResetCode code) {
        if (code.getId() == null) {
            entityManager.persist(code);
        } else {
            entityManager.merge(code);
        }
    }

    @Override
    public void delete(PasswordResetCode code) {
        entityManager.remove(entityManager.contains(code) ? code : entityManager.merge(code));
    }
}
