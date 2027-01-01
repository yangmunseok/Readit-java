package org.spring.createa.demoproject.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.BookRecommendationService;
import org.spring.createa.demoproject.book.BookSearchService;
import org.spring.createa.demoproject.history.internal.ViewedBookRepository;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.client.RestClientException;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RecommendationTest {

  private static final String ISBN = "9788936434267";

  @Autowired
  MockMvcTester mvc;
  @Autowired
  UserRepository userRepository;
  @Autowired
  ViewedBookRepository viewedBookRepository;
  @MockitoBean
  BookRecommendationService bookRecommendationService;
  @MockitoBean
  BookSearchService bookSearchService;

  User writer;
  User reader;

  @BeforeEach
  void init() {
    viewedBookRepository.deleteAll();
    userRepository.deleteAll();
    writer = userRepository.save(new User("writer@mail.com", "글쓴이", "USER", "local", "pass"));
    reader = userRepository.save(new User("reader@mail.com", "독자", "USER", "local", "pass"));

    Book book = new Book(ISBN, "아몬드", null, "손원평", "창비", "2017", "설명",
        "https://example.com/book.jpg", 1);
    when(bookSearchService.findBookByIsbn(ISBN)).thenReturn(Optional.of(book));
  }

  @Test
  @DisplayName("조회한 책은 다시 로그인해도 본인의 추천에만 쓰인다")
  void viewHistoryFeedsRecommendations() {
    assertThat(mvc.get().uri("/api/books/" + ISBN).with(user(principal(reader)))).hasStatusOk();

    assertThat(recommendations(reader, new MockHttpSession())).hasStatusOk();
    verify(bookRecommendationService).recommendBooks(List.of(ISBN));

    assertThat(recommendations(writer, new MockHttpSession())).hasStatusOk();
    verify(bookRecommendationService).recommendBooks(List.of());
  }

  @Test
  @DisplayName("추천 API가 실패하면 빈 목록을 돌려준다")
  void emptyWhenRecommendationFails() {
    when(bookRecommendationService.recommendBooks(any())).thenThrow(new RestClientException("down"));

    assertThat(recommendations(reader, new MockHttpSession())).hasStatusOk()
        .bodyJson().isStrictlyEqualTo("[]");
  }

  private MvcTestResult recommendations(User viewer, MockHttpSession session) {
    return mvc.get().uri("/api/recommendations").session(session).with(user(principal(viewer))).exchange();
  }

  private UserPrincipal principal(User user) {
    return UserPrincipal.builder().user(user).name(user.getName()).build();
  }
}
