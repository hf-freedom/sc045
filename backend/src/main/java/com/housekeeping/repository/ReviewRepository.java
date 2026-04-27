package com.housekeeping.repository;

import com.housekeeping.entity.Review;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ReviewRepository {

    private final Map<Long, Review> reviews = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Review save(Review review) {
        if (review.getId() == null) {
            review.setId(idGenerator.getAndIncrement());
        }
        reviews.put(review.getId(), review);
        return review;
    }

    public Optional<Review> findById(Long id) {
        return Optional.ofNullable(reviews.get(id));
    }

    public Optional<Review> findByOrderId(Long orderId) {
        return reviews.values().stream()
                .filter(r -> orderId.equals(r.getOrderId()))
                .findFirst();
    }

    public List<Review> findAll() {
        return new ArrayList<>(reviews.values());
    }

    public List<Review> findByServiceWorkerId(Long serviceWorkerId) {
        return reviews.values().stream()
                .filter(r -> serviceWorkerId.equals(r.getServiceWorkerId()))
                .collect(Collectors.toList());
    }

    public List<Review> findByIsBadReview(Boolean isBadReview) {
        return reviews.values().stream()
                .filter(r -> isBadReview.equals(r.getIsBadReview()))
                .collect(Collectors.toList());
    }

    public void deleteById(Long id) {
        reviews.remove(id);
    }

    public boolean existsById(Long id) {
        return reviews.containsKey(id);
    }
}
