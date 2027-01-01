package org.spring.createa.demoproject.book.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.BookSearchService;
import org.spring.createa.demoproject.book.Library;
import org.spring.createa.demoproject.book.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("외부 API가 HTML로 바꿔 보낸 글자를 원래 문자로 되돌린다")
class BookTextTest {

  private static String responseBody;

  @Autowired
  BookSearchService bookSearchService;
  @Autowired
  LibraryService libraryService;

  @Test
  void library() {
    responseBody = """
        {"response": {"libs": [{"lib": {"libName": "문학&middot;예술 도서관", "address": "A&amp;B 빌딩",
          "tel": "02", "homepage": "https://example.com/?a=1&amp;b=2",
          "operationTime": "평일&nbsp;09:00", "closed": "&lt;월요일&gt; &middot; 공휴일"}}]}}""";

    assertThat(libraryService.findOwnerLibraries("9788936434267", "11", "11010"))
        .containsExactly(new Library("문학·예술 도서관", "A&B 빌딩", "02",
            "https://example.com/?a=1&b=2", "평일\u00a009:00", "<월요일> · 공휴일"));
  }

  @Test
  void bookDetail() {
    responseBody = """
        {"response": {"detail": [{"book": {"bookname": "&lt;아몬드&gt; 깊이 읽기", "authors": "A &amp; B",
          "description": "&quot;괴물&quot;이라 불린 소년&#39;s &hellip; it&apos;s"}}]}}""";

    BookDTO book = bookSearchService.findBookByIsbn("9788936434267");

    assertThat(book.bookname()).isEqualTo("<아몬드> 깊이 읽기");
    assertThat(book.authors()).isEqualTo("A & B");
    assertThat(book.description()).isEqualTo("\"괴물\"이라 불린 소년's … it's");
    assertThat(book.publisher()).isNull();
  }

  @Test
  void search() {
    responseBody = """
        {"meta": {"pageable_count": 1}, "documents": [{"title": "시&middot;소설", "contents": "",
          "authors": ["A&amp;B", "C"], "isbn": "8936434267 9788936434267", "publisher": "창비",
          "thumbnail": "", "datetime": "2017-03-31T00:00:00.000+09:00"}]}""";

    BookDTO book = bookSearchService.searchBooks("시", 1, 10).books().getFirst();

    assertThat(book.bookname()).isEqualTo("시·소설");
    assertThat(book.authors()).isEqualTo("A&B,C");
  }

  /** 실제 설정으로 만든 클라이언트에서 네트워크 호출만 준비한 응답으로 바꾼다. */
  @TestConfiguration
  static class FakeApi {

    @Bean
    RestClientHttpServiceGroupConfigurer fakeResponses() {
      return groups -> groups.forEachClient((group, builder) ->
          builder.requestInterceptor((request, body, execution) -> {
            var response = new MockClientHttpResponse(
                responseBody.getBytes(StandardCharsets.UTF_8), HttpStatus.OK);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return response;
          }));
    }
  }
}
