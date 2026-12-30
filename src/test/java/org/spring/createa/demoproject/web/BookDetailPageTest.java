package org.spring.createa.demoproject.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.comment.CommentService;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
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
class BookDetailPageTest {

  private static final String ISBN = "9788936434267";
  private static final String LIKED_ICON = "fa-solid fa-thumbs-up";

  @Autowired
  MockMvcTester mvc;
  @Autowired
  CommentService commentService;
  @Autowired
  CommentRepository commentRepository;
  @Autowired
  UserRepository userRepository;
  @Autowired
  ViewedBookRepository viewedBookRepository;
  @MockitoBean
  ExternalBookService externalBookService;

  User writer;
  User reader;
  int commentId;

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    viewedBookRepository.deleteAll();
    userRepository.deleteAll();
    writer = userRepository.save(new User("writer@mail.com", "글쓴이", "USER", "local", "pass"));
    reader = userRepository.save(new User("reader@mail.com", "독자", "USER", "local", "pass"));
    commentId = commentService.addComment(ISBN, "재밌네요", 4, writer.getId()).id();

    BookDTO book = new BookDTO(1, "아몬드", "손원평", "창비", null, "2017", ISBN, null, null, null,
        null, "설명", "https://example.com/book.jpg", 1);
    when(externalBookService.findBookByIsbn(ISBN)).thenReturn(book);
    when(externalBookService.getTop100LoanedBooks(any())).thenReturn(Collections.nCopies(6, book));
  }

  @Test
  @DisplayName("작성자 이름은 모두에게, 수정 메뉴는 작성자에게만 보인다")
  void menuOnlyForWriter() throws Exception {
    String menuButton = "switchMenuState(" + commentId + ")";

    assertThat(detailPage(writer)).contains("글쓴이", "재밌네요", menuButton);
    assertThat(detailPage(reader)).contains("글쓴이", "재밌네요").doesNotContain(menuButton);
  }

  @Test
  @DisplayName("좋아요를 누르면 누른 사람에게만 눌린 표시가 보이고, 다시 누르면 취소된다")
  void likeToggle() throws Exception {
    assertThat(like(reader)).contains(LIKED_ICON, "글쓴이");
    assertThat(detailPage(reader)).contains(LIKED_ICON);
    assertThat(detailPage(writer)).doesNotContain(LIKED_ICON);

    assertThat(like(reader)).doesNotContain(LIKED_ICON);
  }

  @Test
  @DisplayName("조회한 책은 다시 로그인해도 본인의 홈 화면 추천에 쓰인다")
  void viewHistoryFeedsRecommendations() throws Exception {
    detailPage(reader);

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

  private String detailPage(User viewer) throws Exception {
    var result = mvc.get().uri("/books/" + ISBN).with(user(principal(viewer))).exchange();
    assertThat(result).hasStatusOk();
    return result.getResponse().getContentAsString();
  }

  private String like(User viewer) throws Exception {
    var result = mvc.post().uri("/comments/" + commentId + "/likeOrUnlike").with(csrf())
        .with(user(principal(viewer))).exchange();
    assertThat(result).hasStatusOk();
    return result.getResponse().getContentAsString();
  }

  private UserPrincipal principal(User user) {
    return UserPrincipal.builder().user(user).name(user.getName()).build();
  }
}
