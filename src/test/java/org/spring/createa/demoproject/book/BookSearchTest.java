package org.spring.createa.demoproject.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.book.internal.client.data4library.SearchDetailResponse;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoBookSearchApi;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoSearchBookResponse;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoSearchBookResponse.Doc;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoSearchBookResponse.Meta;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class BookSearchTest {

  @Autowired
  MockMvcTester mvc;

  @Autowired
  BookSearchService bookSearchService;

  @Autowired
  JsonMapper jsonMapper;

  @MockitoBean
  KakaoBookSearchApi kakaoBookSearchApi;

  @MockitoBean
  Data4LibraryServiceApi data4LibraryServiceApi;

  UserPrincipal principal = UserPrincipal.builder()
      .user(new User("tester@mail.com", "tester", "USER", "local", "pass")).name("tester").build();

  @Test
  @DisplayName("요청한 페이지를 카카오에서 찾아 13자리 ISBN과 페이지 수를 돌려준다")
  void searchApi() {
    kakaoReturns(45);

    var result = assertThat(mvc.get().uri("/api/books").param("query", "아몬드").param("page", "3")
        .with(user(principal))).hasStatusOk().bodyJson();
    result.extractingPath("$.books[0].isbn13").isEqualTo("9788936434267");
    result.extractingPath("$.totalPages").isEqualTo(3);
    verify(kakaoBookSearchApi).searchBook(eq("아몬드"), eq(3), eq(20), any());
  }

  @ParameterizedTest
  @CsvSource({"0,0", "1,1", "20,1", "21,2", "45,3", "5000,50"})
  @DisplayName("전체 결과 수로 페이지 수를 계산하고 카카오 API의 한도를 넘지 않는다")
  void totalPages(int pageableCount, int expected) {
    kakaoReturns(pageableCount);

    assertThat(bookSearchService.searchBooks("아몬드", null, null).totalPages())
        .isEqualTo(expected);
  }

  @Test
  @DisplayName("카카오 응답 JSON에서 전체 결과 수를 읽는다")
  void readsPageableCount() {
    var response = jsonMapper.readValue("""
        {"meta": {"is_end": false, "pageable_count": 45, "total_count": 60}, "documents": []}
        """, KakaoSearchBookResponse.class);

    assertThat(response.meta().pageableCount()).isEqualTo(45);
  }

  @ParameterizedTest
  @ValueSource(strings = {"{\"response\": {\"detail\": []}}", "{\"response\": {}}", "{}"})
  @DisplayName("정보나루에 없는 책이면 비어 있다")
  void unknownBook(String json) {
    when(data4LibraryServiceApi.getBookByIsbn(any(), any(), any()))
        .thenReturn(jsonMapper.readValue(json, SearchDetailResponse.class));

    assertThat(bookSearchService.findBookByIsbn("9780000000000")).isEmpty();
  }

  private void kakaoReturns(int pageableCount) {
    Doc doc = new Doc(List.of("손원평"), "설명", "8936434268 9788936434267", "창비",
        "https://example.com/book.jpg", "아몬드", OffsetDateTime.parse("2017-03-31T00:00:00+09:00"));
    when(kakaoBookSearchApi.searchBook(any(), any(), any(), any()))
        .thenReturn(new KakaoSearchBookResponse(new Meta(pageableCount), List.of(doc)));
  }
}
