package org.spring.createa.demoproject.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.ExternalBookService;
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
class HomePageTest {

  private static final String ISBN = "9788936434267";

  @Autowired
  MockMvcTester mvc;
  @Autowired
  UserRepository userRepository;
  @Autowired
  ViewedBookRepository viewedBookRepository;
  @MockitoBean
  ExternalBookService externalBookService;

  User writer;
  User reader;

  @BeforeEach
  void init() {
    viewedBookRepository.deleteAll();
    userRepository.deleteAll();
    writer = userRepository.save(new User("writer@mail.com", "글쓴이", "USER", "local", "pass"));
    reader = userRepository.save(new User("reader@mail.com", "독자", "USER", "local", "pass"));

    BookDTO book = new BookDTO(1, "아몬드", "손원평", "창비", null, "2017", ISBN, null, null, null,
        null, "설명", "https://example.com/book.jpg", 1);
    when(externalBookService.findBookByIsbn(ISBN)).thenReturn(book);
    when(externalBookService.getTop100LoanedBooks(any())).thenReturn(Collections.nCopies(6, book));
  }

  @Test
  @DisplayName("조회한 책은 다시 로그인해도 본인의 홈 화면 추천에 쓰인다")
  void viewHistoryFeedsRecommendations() {
    assertThat(mvc.get().uri("/api/books/" + ISBN).with(user(principal(reader)))).hasStatusOk();

    assertThat(home(reader, new MockHttpSession())).hasStatusOk();
    verify(externalBookService).getRecommendations(ISBN);

    assertThat(home(writer, new MockHttpSession())).hasStatusOk();
    verify(externalBookService).getRecommendations("");
  }

  @Test
  @DisplayName("추천 API가 실패해도 홈 화면은 열린다")
  void homeSurvivesRecommendationFailure() {
    when(externalBookService.getRecommendations(any())).thenThrow(new RestClientException("down"));

    assertThat(home(reader, new MockHttpSession())).hasStatusOk();
  }

  private MvcTestResult home(User viewer, MockHttpSession session) {
    return mvc.get().uri("/").session(session).with(user(principal(viewer))).exchange();
  }

  private UserPrincipal principal(User user) {
    return UserPrincipal.builder().user(user).name(user.getName()).build();
  }
}
