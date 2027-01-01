package org.spring.createa.demoproject.recommendation.internal;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViewedBookRepository extends JpaRepository<ViewedBook, Integer> {

  Optional<ViewedBook> findByUserIdAndIsbn13(int userId, String isbn13);

  List<ViewedBook> findTop10ByUserIdOrderByViewedAtDescIdDesc(int userId);
}
