package org.spring.createa.demoproject.recommendation.internal;

import java.util.List;
import org.spring.createa.demoproject.catalog.Book;
import org.spring.createa.demoproject.common.LoginUserId;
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
  List<Book> recommendations(@LoginUserId int userId) {
    return recommendationService.recommendFor(userId);
  }
}
