package com.graduation.Kotaby.repository;

import com.graduation.Kotaby.entity.primary.PageReview;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PageReviewDAO {

    Optional<PageReview> find(long userId, int page);

    List<PageReview> findAll(long userId);

    List<PageReview> findDue(long userId, LocalDate date);

    void save(PageReview review);
}
