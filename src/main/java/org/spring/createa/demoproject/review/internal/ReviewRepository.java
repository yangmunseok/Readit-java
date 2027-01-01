package org.spring.createa.demoproject.review.internal;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

  Review findReviewById(int id);

  List<Review> findReviewsByIsbn13(String isbn13);

  int deleteReviewById(int id);
}
