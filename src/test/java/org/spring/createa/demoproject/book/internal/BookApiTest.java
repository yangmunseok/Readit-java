package org.spring.createa.demoproject.book.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.spring.createa.demoproject.user.LoginAs.loginAs;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.ModuleTest;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.BookViewed;
import org.spring.createa.demoproject.book.internal.popular.Category;
import org.spring.createa.demoproject.book.internal.popular.PopularBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.AssertablePublishedEvents;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.client.RestClientException;

@ModuleTest
class BookApiTest {

  private static final String ISBN = "9788936434267";
  private static final int USER_ID = 7;

  @Autowired
  MockMvcTester mvc;
  @MockitoBean
  BookSearchService bookSearchService;
  @MockitoBean
  LibraryService libraryService;
  @MockitoBean
  PopularBookService popularBookService;

  Book book = new Book(ISBN, "아몬드", null, "손원평", "창비", "2017", "설명",
      "https://example.com/book.jpg", 1);

  @Test
  @DisplayName("도서 검색 결과와 전체 페이지 수를 돌려준다")
  void search() {
    when(bookSearchService.searchBooks("아몬드", 2, 10))
        .thenReturn(new BookSearchResult(List.of(book), 3));

    assertThat(get("/api/books?query=아몬드&page=2&size=10")).hasStatusOk().bodyJson()
        .isStrictlyEqualTo("""
            {"totalPages": 3, "books": [{"isbn13": "9788936434267", "title": "아몬드", "subtitle": null,
              "author": "손원평", "publisher": "창비", "publicationYear": "2017",
              "description": "설명", "imageUrl": "https://example.com/book.jpg", "ranking": 1}]}
            """);
  }

  @ParameterizedTest
  @ValueSource(strings = {"/api/books", "/api/books?query= ", "/api/books?query=a&page=0",
      "/api/books?query=a&page=51", "/api/books?query=a&size=51", "/api/books/popular?category=X"})
  @DisplayName("잘못된 요청 값은 400이다")
  void badRequest(String uri) {
    assertThat(get(uri)).hasStatus(400).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
  }

  @Test
  @DisplayName("분야 코드로 인기 도서를 조회한다")
  void popular() {
    when(popularBookService.getPopularBooks(Category.LITERATURE)).thenReturn(List.of(book));

    assertThat(get("/api/books/categories")).bodyJson()
        .extractingPath("$[?(@.code=='LITERATURE')].name").asArray().containsExactly("문학");
    assertThat(get("/api/books/popular?category=LITERATURE")).hasStatusOk().bodyJson()
        .extractingPath("$[0].title").isEqualTo("아몬드");
  }

  @Test
  @DisplayName("소장 도서관을 조회한다")
  void libraries() {
    when(libraryService.findOwnerLibraries(ISBN, "11", "11010")).thenReturn(
        List.of(new Library("도서관", "주소", "02", "https://example.com", "9-18", "월")));

    assertThat(get("/api/books/" + ISBN + "/libraries?region=11&dtlRegion=11010")).hasStatusOk()
        .bodyJson().extractingPath("$[0].libName").isEqualTo("도서관");
  }

  @Test
  @DisplayName("로그인한 사용자가 책을 조회하면 이벤트를 발행한다")
  void detail(AssertablePublishedEvents events) {
    when(bookSearchService.findBookByIsbn(ISBN)).thenReturn(Optional.of(book));

    assertThat(get("/api/books/" + ISBN)).hasStatusOk().bodyJson()
        .extractingPath("$.title").isEqualTo("아몬드");
    assertThat(events.ofType(BookViewed.class)).containsExactly(new BookViewed(USER_ID, ISBN));
  }

  @Test
  @DisplayName("없는 책은 404, 외부 API 장애는 502이고 이벤트를 발행하지 않는다")
  void detailFailures(AssertablePublishedEvents events) {
    when(bookSearchService.findBookByIsbn("9780000000000")).thenReturn(Optional.empty());
    when(bookSearchService.findBookByIsbn("9780000000001")).thenThrow(new RestClientException("down"));

    assertThat(get("/api/books/9780000000000")).hasStatus(404);
    assertThat(get("/api/books/9780000000001")).hasStatus(502);
    assertThat(events.ofType(BookViewed.class)).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"abc", "978893643426", "97889364342670", "978893643426X"})
  @DisplayName("ISBN이 숫자 13자리가 아니면 외부 API를 부르지 않고 400을 돌려준다")
  void invalidIsbn(String isbn) {
    for (String uri : List.of("/api/books/" + isbn,
        "/api/books/" + isbn + "/libraries?region=11&dtlRegion=11010")) {
      assertThat(get(uri)).hasStatus(400).bodyJson()
          .extractingPath("$.detail").isEqualTo("ISBN은 숫자 13자리여야 합니다.");
    }

    verify(bookSearchService, never()).findBookByIsbn(any());
    verify(libraryService, never()).findOwnerLibraries(any(), any(), any());
  }

  private MvcTestResult get(String uri) {
    return mvc.get().uri(uri).with(loginAs(USER_ID, "독자")).exchange();
  }
}
