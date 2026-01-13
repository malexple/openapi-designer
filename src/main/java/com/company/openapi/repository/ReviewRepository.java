package com.company.openapi.repository;

import com.company.openapi.model.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    List<Review> findBySpecificationIdOrderByCreatedAtDesc(UUID specificationId);

    List<Review> findByReviewerOrderByCreatedAtDesc(String reviewer);

    List<Review> findBySpecificationIdAndStatus(UUID specificationId, Review.ReviewStatus status);
}
