package com.graduation.Kotaby.repository;

import com.graduation.Kotaby.entity.primary.PageReview;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class PageReviewDAOImpl implements PageReviewDAO {

    @PersistenceContext(unitName = "primary")
    private final EntityManager entityManager;

    public PageReviewDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<PageReview> find(long userId, int page) {
        return entityManager.createQuery("from PageReview where userId = :userId and page = :page", PageReview.class)
                .setParameter("userId", userId)
                .setParameter("page", page)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<PageReview> findAll(long userId) {
        return entityManager.createQuery("from PageReview where userId = :userId order by dueDate, page", PageReview.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<PageReview> findDue(long userId, LocalDate date) {
        return entityManager.createQuery(
                        "from PageReview where userId = :userId and dueDate <= :date order by dueDate, page",
                        PageReview.class)
                .setParameter("userId", userId)
                .setParameter("date", date)
                .getResultList();
    }

    @Override
    public void save(PageReview review) {
        if (review.getId() == null) {
            entityManager.persist(review);
        } else {
            entityManager.merge(review);
        }
    }
}
