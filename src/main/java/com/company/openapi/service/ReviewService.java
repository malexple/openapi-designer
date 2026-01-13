package com.company.openapi.service;

import com.company.openapi.exception.ResourceNotFoundException;
import com.company.openapi.model.dto.ReviewCommentDto;
import com.company.openapi.model.entity.*;
import com.company.openapi.repository.ReviewRepository;
import com.company.openapi.repository.SpecificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SpecificationRepository specificationRepository;

    @Transactional(readOnly = true)
    public List<Specification> getPendingReviewsForUser(String username) {
        return specificationRepository.findPendingReviewForUser(username);
    }

    @Transactional(readOnly = true)
    public List<Review> getReviewsByUser(String reviewer) {
        return reviewRepository.findByReviewerOrderByCreatedAtDesc(reviewer);
    }

    @Transactional(readOnly = true)
    public List<Review> getReviewsForSpecification(UUID specificationId) {
        return reviewRepository.findBySpecificationIdOrderByCreatedAtDesc(specificationId);
    }

    @Transactional
    public Review startReview(UUID specificationId, String reviewer) {
        Specification spec = specificationRepository.findById(specificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Спецификация не найдена"));

        Review review = Review.builder()
                .specification(spec)
                .specificationVersion(spec.getVersionString())
                .reviewer(reviewer)
                .status(Review.ReviewStatus.PENDING)
                .build();

        return reviewRepository.save(review);
    }

    @Transactional
    public ReviewComment addComment(UUID reviewId, ReviewCommentDto dto, String author) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Ревью не найдено"));

        ReviewComment comment = ReviewComment.builder()
                .review(review)
                .path(dto.getPath())
                .type(dto.getType())
                .message(dto.getMessage())
                .author(author)
                .resolved(false)
                .build();

        review.getComments().add(comment);
        reviewRepository.save(review);

        return comment;
    }

    @Transactional
    public void completeReview(UUID specificationId, Review.ReviewStatus status,
                               String comment, String reviewer) {
        Specification spec = specificationRepository.findById(specificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Спецификация не найдена"));

        // Находим активное ревью от этого ревьюера
        Review review = reviewRepository.findBySpecificationIdAndStatus(specificationId, Review.ReviewStatus.PENDING)
                .stream()
                .filter(r -> r.getReviewer().equals(reviewer))
                .findFirst()
                .orElseGet(() -> startReview(specificationId, reviewer));

        review.setStatus(status);
        review.setGeneralComment(comment);
        review.setResolvedAt(LocalDateTime.now());
        reviewRepository.save(review);

        // Обновляем статус спецификации
        if (status == Review.ReviewStatus.APPROVED) {
            spec.setStatus(Specification.SpecificationStatus.APPROVED);
        } else if (status == Review.ReviewStatus.REJECTED) {
            spec.setStatus(Specification.SpecificationStatus.REJECTED);
        } else if (status == Review.ReviewStatus.CHANGES_REQUESTED) {
            spec.setStatus(Specification.SpecificationStatus.DRAFT);
        }
        specificationRepository.save(spec);

        log.info("Review completed for spec {} by {} with status {}", specificationId, reviewer, status);
    }
}
