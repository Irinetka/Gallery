package com.example.gallery.service;

import com.example.gallery.exception.BusinessRuleException;
import com.example.gallery.exception.DuplicateEntityException;
import com.example.gallery.exception.EntityNotFoundException;
import com.example.gallery.exception.ValidationException;
import com.example.gallery.models.Exhibition;
import com.example.gallery.models.Review;
import com.example.gallery.models.User;
import com.example.gallery.repository.ExhibitionRepository;
import com.example.gallery.repository.ReviewRepository;
import com.example.gallery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ExhibitionRepository exhibitionRepository;

    @Transactional
    public Review createReview(Review review) {
        log.info("Creating review for exhibition id: {}",
                review != null && review.getExhibition() != null
                        ? review.getExhibition().getId() : null);
        validateReview(review);
        if (reviewRepository.findById(review.getId()).isPresent()) {
            log.warn("Duplicate review id: {}", review.getId());
            throw new DuplicateEntityException("Review with id " + review.getId() + " already exists",
                    "Choose a free review ID");
        }
        User visitor = userRepository.findById(review.getVisitor().getId())
                .orElseThrow(() -> {
                    log.error("Visitor not found, id: {}", review.getVisitor().getId());
                    return new EntityNotFoundException("Visitor not found",
                            "The user with this ID does not exist; register first");
                });

        Exhibition exhibition = exhibitionRepository.findById(review.getExhibition().getId())
                .orElseThrow(() -> {
                    log.error("Exhibition not found, id: {}", review.getExhibition().getId());
                    return new EntityNotFoundException("Exhibition not found",
                            "Review can be left only for an existing exhibition");
                });
        review.setVisitor(visitor);
        review.setExhibition(exhibition);
        Review saved = reviewRepository.save(review);
        log.info("Review created successfully with id: {}", saved.getId());
        return saved;
    }

    public Optional<Review> getReview(Long id) {
        log.debug("Getting review by id: {}", id);
        validateId(id);
        return reviewRepository.findById(id);
    }

    public List<Review> showExhibitionReviews(Long exhibitionId) {
        log.info("Loading reviews for exhibition id: {}", exhibitionId);
        validateId(exhibitionId);
        if (exhibitionRepository.findById(exhibitionId).isEmpty()) {
            log.error("Exhibition not found for reviews, id: {}", exhibitionId);
            throw new EntityNotFoundException("Exhibition not found", "Check the exhibition ID");
        }
        List<Review> reviews = reviewRepository.findByExhibitionId(exhibitionId);
        log.info("Found {} reviews for exhibition {}", reviews.size(), exhibitionId);
        return reviews;
    }

    public List<Review> showVisitorReviews(Long visitorId) {
        log.info("Loading reviews for visitor id: {}", visitorId);
        validateId(visitorId);
        if (userRepository.findById(visitorId).isEmpty()) {
            log.error("Visitor not found for reviews, id: {}", visitorId);
            throw new EntityNotFoundException("Visitor not found", "Check the user ID");
        }
        List<Review> reviews = reviewRepository.findByVisitorId(visitorId);
        log.info("Found {} reviews for visitor {}", reviews.size(), visitorId);
        return reviews;
    }

    public List<Review> search(Long exhibitionId, Long visitorId) {
        log.info("Search reviews: exhibitionId={}, visitorId={}", exhibitionId, visitorId);
        if (exhibitionId != null && visitorId != null)
            return reviewRepository.findAll().stream()
                    .filter(r -> r.getExhibition().getId().equals(exhibitionId))
                    .filter(r -> r.getVisitor().getId().equals(visitorId))
                    .toList();
        if (exhibitionId != null) return reviewRepository.findByExhibitionId(exhibitionId);
        if (visitorId != null) return reviewRepository.findByVisitorId(visitorId);
        return reviewRepository.findAll();
    }

    @Transactional
    public Review update(Long id, Review review) {
        log.info("Updating review with id: {}", id);
        validateId(id);
        Review existing = reviewRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Review not found for update, id: {}", id);
                    return new EntityNotFoundException("Review not found",
                            "Check the review ID; it may have been deleted");
                });
        if (review.getContent() != null) existing.setContent(review.getContent());
        if (review.getRating() != null) existing.setRating(review.getRating());
        Review saved = reviewRepository.save(existing);
        log.info("Review updated successfully, id: {}", id);
        return saved;
    }

    @Transactional
    public void deleteReview(Long id) {
        log.info("Deleting review with id: {}", id);
        validateId(id);

        if (reviewRepository.findById(id).isEmpty()) {
            log.error("Review not found for deletion, id: {}", id);
            throw new EntityNotFoundException("Review not found",
                    "Nothing to delete: review with ID " + id + " does not exist");
        }
        reviewRepository.deleteById(id);
        log.info("Review deleted successfully, id: {}", id);
    }

    private void validateReview(Review review) {
        if (review == null) {
            log.warn("Validation failed: review is null");
            throw new ValidationException("Review cannot be null", "Provide a complete review object");
        }
        validateId(review.getId());
        if (review.getContent() == null || review.getContent().isBlank()) {
            log.warn("Validation failed: empty review content");
            throw new ValidationException("Review content cannot be empty", "Fill the 'content' field");
        }
        if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
            log.warn("Business rule violated: rating out of range: {}", review.getRating());
            throw new BusinessRuleException("Rating must be between 1 and 5",
                    "Set 'rating' as an integer from 1 (worst) to 5 (best)");
        }
        if (review.getVisitor() == null || review.getVisitor().getId() == null) {
            log.warn("Validation failed: review visitor is null");
            throw new ValidationException("Review visitor cannot be null",
                    "Set 'visitor.id' to an existing user");
        }
        if (review.getExhibition() == null || review.getExhibition().getId() == null) {
            log.warn("Validation failed: review exhibition is null");
            throw new ValidationException("Review exhibition cannot be null",
                    "Set 'exhibition.id' to an existing exhibition");
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            log.warn("Validation failed: invalid id: {}", id);
            throw new ValidationException("Id must be positive", "ID must be a positive number");
        }
    }
}