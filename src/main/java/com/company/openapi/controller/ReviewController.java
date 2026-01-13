package com.company.openapi.controller;

import com.company.openapi.model.dto.*;
import com.company.openapi.model.entity.*;
import com.company.openapi.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final SpecificationService specificationService;

    @GetMapping
    public String pendingReviews(Principal principal, Model model) {
        String username = principal.getName();
        List<Specification> pendingSpecs = reviewService.getPendingReviewsForUser(username);
        List<Review> myReviews = reviewService.getReviewsByUser(username);

        model.addAttribute("pendingSpecs", pendingSpecs);
        model.addAttribute("myReviews", myReviews);

        return "reviews/list";
    }

    @GetMapping("/specification/{specId}")
    public String reviewSpecification(@PathVariable UUID specId,
                                      Principal principal,
                                      Model model) {
        Specification spec = specificationService.getById(specId);
        List<Review> existingReviews = reviewService.getReviewsForSpecification(specId);

        model.addAttribute("specification", spec);
        model.addAttribute("existingReviews", existingReviews);
        model.addAttribute("newReview", new ReviewDto());

        return "reviews/review";
    }

    @PostMapping("/{reviewId}/comments")
    @ResponseBody
    public ReviewComment addComment(@PathVariable UUID reviewId,
                                    @RequestBody ReviewCommentDto commentDto,
                                    Principal principal) {
        return reviewService.addComment(reviewId, commentDto, principal.getName());
    }

    @PostMapping("/specification/{specId}/complete")
    public String completeReview(@PathVariable UUID specId,
                                 @RequestBody CompleteReviewRequest request,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        reviewService.completeReview(specId, request.getStatus(),
                request.getComment(), principal.getName());

        redirectAttributes.addFlashAttribute("success", "Ревью завершено");
        return "redirect:/reviews";
    }
}
