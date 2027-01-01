package org.spring.createa.demoproject.recommendation.internal;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.catalog.Book;
import org.spring.createa.demoproject.catalog.SimilarBookService;
import org.springframework.stereotype.Service;

@Slf4j
@Service
class RecommendationService {

  private final SimilarBookService similarBookService;
  private final ViewHistoryService viewHistoryService;

  public RecommendationService(SimilarBookService similarBookService,
      ViewHistoryService viewHistoryService) {
    this.similarBookService = similarBookService;
    this.viewHistoryService = viewHistoryService;
  }

  /** 최근 조회한 책으로 추천한다. 추천 API가 실패해도 화면은 열려야 하므로 빈 목록을 돌려준다. */
  public List<Book> recommendFor(int userId) {
    try {
      return similarBookService.findSimilarBooks(
          viewHistoryService.findRecentIsbns(userId));
    } catch (RuntimeException e) {
      log.warn("추천 도서를 불러오지 못했습니다: {}", e.getMessage());
      return List.of();
    }
  }
}
