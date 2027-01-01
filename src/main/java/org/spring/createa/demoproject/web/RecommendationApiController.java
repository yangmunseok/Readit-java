package org.spring.createa.demoproject.web;

import java.util.List;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 조회 기록으로 책을 추천하는 API. */
@RestController
public class RecommendationApiController {

  private final RecommendationService recommendationService;

  public RecommendationApiController(RecommendationService recommendationService) {
    this.recommendationService = recommendationService;
  }

  @GetMapping("/api/recommendations")
  List<Book> recommendations(@CurrentUser UserSummary user) {
    return recommendationService.recommendFor(user.id());
  }
}
