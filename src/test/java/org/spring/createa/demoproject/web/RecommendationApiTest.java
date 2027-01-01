package org.spring.createa.demoproject.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.spring.createa.demoproject.user.LoginAs.loginAs;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.ModuleTest;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.BookRecommendationService;
import org.spring.createa.demoproject.history.ViewHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.client.RestClientException;

@ModuleTest
class RecommendationApiTest {

  private static final String ISBN = "9788936434267";
  private static final int USER_ID = 7;

  @Autowired
  MockMvcTester mvc;
  @MockitoBean
  BookRecommendationService bookRecommendationService;
  @MockitoBean
  ViewHistoryService viewHistoryService;

  Book book = new Book(ISBN, "아몬드", null, "손원평", "창비", "2017", "설명",
      "https://example.com/book.jpg", 1);

  @Test
  @DisplayName("로그인한 사용자가 최근에 본 책으로 추천한다")
  void recommendsFromOwnHistory() {
    when(viewHistoryService.findRecentIsbns(USER_ID)).thenReturn(List.of("A", "B"));
    when(bookRecommendationService.recommendBooks(List.of("A", "B"))).thenReturn(List.of(book));

    assertThat(get("/api/recommendations")).hasStatusOk().bodyJson()
        .extractingPath("$[0].isbn13").isEqualTo(ISBN);
  }

  @Test
  @DisplayName("추천 API가 실패하면 빈 목록을 돌려준다")
  void emptyWhenRecommendationFails() {
    when(bookRecommendationService.recommendBooks(any())).thenThrow(new RestClientException("down"));

    assertThat(get("/api/recommendations")).hasStatusOk().bodyJson().isStrictlyEqualTo("[]");
  }

  private MvcTestResult get(String uri) {
    return mvc.get().uri(uri).with(loginAs(USER_ID, "독자")).exchange();
  }
}
