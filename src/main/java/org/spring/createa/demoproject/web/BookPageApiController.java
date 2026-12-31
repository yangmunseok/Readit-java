package org.spring.createa.demoproject.web;

import java.util.List;
import java.util.NoSuchElementException;
import org.spring.createa.demoproject.Isbn13;
import org.spring.createa.demoproject.book.BookResponse;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.history.ViewHistoryService;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** 조회 기록과 함께 동작하는 책 API. */
@RestController
public class BookPageApiController {

  private final ExternalBookService externalBookService;
  private final ViewHistoryService viewHistoryService;
  private final RecommendationService recommendationService;

  public BookPageApiController(ExternalBookService externalBookService,
      ViewHistoryService viewHistoryService, RecommendationService recommendationService) {
    this.externalBookService = externalBookService;
    this.viewHistoryService = viewHistoryService;
    this.recommendationService = recommendationService;
  }

  @GetMapping("/api/books/{isbn13}")
  BookResponse book(@PathVariable @Isbn13 String isbn13, @CurrentUser UserSummary user) {
    BookResponse book;
    try {
      book = BookResponse.from(externalBookService.findBookByIsbn(isbn13));
    } catch (NoSuchElementException e) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "책을 찾을 수 없습니다.");
    }
    if (user != null) {
      viewHistoryService.record(user.id(), isbn13);
    }
    return book;
  }

  @GetMapping("/api/recommendations")
  List<BookResponse> recommendations(@CurrentUser UserSummary user) {
    return recommendationService.recommendFor(user.id()).stream().map(BookResponse::from).toList();
  }
}
