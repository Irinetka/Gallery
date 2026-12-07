package com.example.gallery.controller;

import com.example.gallery.exception.AccessDeniedException;
import com.example.gallery.exception.EntityNotFoundException;
import com.example.gallery.models.Review;
import com.example.gallery.models.User;
import com.example.gallery.repository.UserRepository;
import com.example.gallery.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;  // ← ДОБАВЛЕНО

    @GetMapping
    public List<Review> getAll(
            @RequestParam(required = false) Long exhibitionId,
            @RequestParam(required = false) Long visitorId,
            @AuthenticationPrincipal UserDetails currentUser) {  // ← ДОБАВЛЕНО

        User current = resolveUser(currentUser);

        // Customer видит только свои отзывы
        if ("CUSTOMER".equals(current.getRole())) {
            return reviewService.showVisitorReviews(current.getId());
        }

        return reviewService.search(exhibitionId, visitorId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Review> getById(@PathVariable Long id) {
        return reviewService.getReview(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Review not found",
                        "Check the Review ID; it may have been deleted"));
    }

    @PostMapping
    public ResponseEntity<Review> create(@RequestBody Review review,
                                         @AuthenticationPrincipal UserDetails currentUser) {
        User current = resolveUser(currentUser);

        // Manager не может писать отзывы
        if ("MANAGER".equals(current.getRole())) {
            throw new AccessDeniedException(
                    "Managers cannot write reviews",
                    "Use a CUSTOMER or ADMIN account to leave a review");
        }

        // Принудительно подставляем текущего пользователя как автора
        review.setVisitor(current);
        return ResponseEntity.ok(reviewService.createReview(review));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Review> update(@PathVariable Long id,
                                         @RequestBody Review review,
                                         @AuthenticationPrincipal UserDetails currentUser) {  // ← ДОБАВЛЕНО
        checkOwnership(id, resolveUser(currentUser));  // ← ПРОВЕРКА ВЛАДЕНИЯ
        return ResponseEntity.ok(reviewService.update(id, review));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal UserDetails currentUser) {
        checkOwnership(id, resolveUser(currentUser));  // ← ПРОВЕРКА ВЛАДЕНИЯ
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }

    // === Приватные методы ===

    private User resolveUser(UserDetails principal) {
        return userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Current user not found",
                        "Authenticate again via /api/auth/login"));
    }

    private void checkOwnership(Long reviewId, User current) {
        // Admin может редактировать любой отзыв
        if ("ADMIN".equals(current.getRole())) return;

        Review existing = reviewService.getReview(reviewId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Review not found",
                        "Check the review ID; it may have been deleted"));

        if (!existing.getVisitor().getId().equals(current.getId())) {
            throw new AccessDeniedException(
                    "You can only modify your own reviews",
                    "Use PUT/DELETE only on reviews created by your account");
        }
    }
}