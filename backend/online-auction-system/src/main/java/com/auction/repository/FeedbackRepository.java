package com.auction.repository;

import com.auction.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByTargetId(Long targetId);
    List<Feedback> findByOrderId(Long orderId);
    List<Feedback> findByAuthorId(Long authorId);
}
