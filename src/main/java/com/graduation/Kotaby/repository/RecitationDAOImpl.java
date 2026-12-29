package com.graduation.Kotaby.repository;

import com.graduation.Kotaby.DTO.FrequentMistake;
import com.graduation.Kotaby.DTO.RecitationTotals;
import com.graduation.Kotaby.entity.primary.RecitationAttempt;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RecitationDAOImpl implements RecitationDAO {

    @PersistenceContext(unitName = "primary")
    private final EntityManager entityManager;

    public RecitationDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void save(RecitationAttempt attempt) {
        entityManager.persist(attempt);
    }

    @Override
    public List<RecitationAttempt> findAttempts(long userId, int offset, int limit) {
        return entityManager.createQuery(
                        "from RecitationAttempt where userId = :userId order by createdAt desc, id desc",
                        RecitationAttempt.class)
                .setParameter("userId", userId)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    public RecitationTotals getTotals(long userId) {
        return entityManager.createQuery(
                        "select new com.graduation.Kotaby.DTO.RecitationTotals(count(a), coalesce(sum(a.correct), 0), " +
                                "coalesce(sum(a.correct + a.wrong + a.missing + a.extra), 0)) " +
                                "from RecitationAttempt a where a.userId = :userId",
                        RecitationTotals.class)
                .setParameter("userId", userId)
                .getSingleResult();
    }

    @Override
    public List<FrequentMistake> findFrequentMistakes(long userId, int limit) {
        return entityManager.createQuery(
                        "select new com.graduation.Kotaby.DTO.FrequentMistake(a.page, m.position, m.expected, count(m)) " +
                                "from RecitationMistake m join m.attempt a where a.userId = :userId " +
                                "group by a.page, m.position, m.expected " +
                                "order by count(m) desc, a.page, m.position",
                        FrequentMistake.class)
                .setParameter("userId", userId)
                .setMaxResults(limit)
                .getResultList();
    }
}
