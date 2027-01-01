package org.spring.createa.demoproject.web;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.BookRecommendationService;
import org.spring.createa.demoproject.history.ViewHistoryService;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RecommendationService {

  private final BookRecommendationService bookRecommendationService;
  private final ViewHistoryService viewHistoryService;

  public RecommendationService(BookRecommendationService bookRecommendationService,
      ViewHistoryService viewHistoryService) {
    this.bookRecommendationService = bookRecommendationService;
    this.viewHistoryService = viewHistoryService;
  }

  /** 최근 조회한 책으로 추천한다. 추천 API가 실패해도 화면은 열려야 하므로 빈 목록을 돌려준다. */
  public List<BookDTO> recommendFor(int userId) {
    try {
      return bookRecommendationService.recommendBooks(
          viewHistoryService.findRecentIsbns(userId));
    } catch (RuntimeException e) {
      log.warn("추천 도서를 불러오지 못했습니다: {}", e.getMessage());
      return List.of();
    }
  }
}
