package org.spring.createa.demoproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.BookRecommendationService;
import org.spring.createa.demoproject.book.BookSearchService;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.PopularBookService;
import org.spring.createa.demoproject.comment.CommentService;
import org.spring.createa.demoproject.comment.CommentView;
import org.spring.createa.demoproject.history.ViewHistoryService;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("요청 데이터로 로그인한 사용자의 정보를 덮어쓸 수 없다")
public class UserBindingTest {

  private static final int USER_ID = 1;
  private static final int OTHER_ID = 777;
  private static final String ISBN = "9791198363510";

  @Autowired
  MockMvcTester mvc;

  @MockitoBean
  CommentService commentService;

  @MockitoBean
  BookRecommendationService bookRecommendationService;
  @MockitoBean
  BookSearchService bookSearchService;
  @MockitoBean
  PopularBookService popularBookService;

  @MockitoBean
  ViewHistoryService viewHistoryService;

  User loginUser;
  UserPrincipal principal;

  @BeforeEach
  void init() {
    loginUser = new User("tester@mail.com", "tester", "USER", "local", "pass");
    loginUser.setId(USER_ID);
    principal = UserPrincipal.builder().user(loginUser).name("tester").build();

    CommentView comment = new CommentView(OTHER_ID, ISBN, "재밌네요", 3, 0, "tester", false, true);
    when(commentService.findCommentById(anyInt(), anyInt())).thenReturn(comment);
    when(commentService.patchComment(anyInt(), any(), any(), anyInt())).thenReturn(comment);

    Book book = new Book(ISBN, "아몬드", null, "손원평", "창비", "2017", "설명",
        "https://example.com/book.jpg", 1);
    when(bookSearchService.findBookByIsbn(ISBN)).thenReturn(Optional.of(book));
    when(popularBookService.getPopularBooks(Category.TOTAL))
        .thenReturn(Collections.nCopies(6, book));
    when(bookRecommendationService.recommendBooks(any())).thenReturn(List.of());
  }

  @Test
  void likeOrUnlikeComment() {
    mvc.post().uri("/api/comments/{id}/like", OTHER_ID).param("role", "ADMIN")
        .with(csrf()).with(user(principal)).exchange();

    verify(commentService).likeOrUnlikeComment(eq(OTHER_ID), eq(USER_ID));
    assertUserUnchanged();
  }

  @Test
  void postComment() {
    mvc.post().uri("/api/comments").param("id", "777").param("role", "ADMIN")
        .contentType(MediaType.APPLICATION_JSON).content("""
            {"isbn13": "%s", "content": "재밌네요", "score": 3, "id": 777, "role": "ADMIN",
             "userId": 777, "commenterId": 777}""".formatted(ISBN))
        .with(csrf()).with(user(principal)).exchange();

    verify(commentService).addComment(eq(ISBN), eq("재밌네요"), eq(3), eq(USER_ID));
    assertUserUnchanged();
  }

  @Test
  void patchComment() {
    mvc.patch().uri("/api/comments/{id}", OTHER_ID).param("role", "ADMIN")
        .contentType(MediaType.APPLICATION_JSON).content("""
            {"content": "수정", "score": 5, "role": "ADMIN", "userId": 777, "commenterId": 777}""")
        .with(csrf()).with(user(principal)).exchange();

    verify(commentService).patchComment(eq(OTHER_ID), eq("수정"), eq(5), eq(USER_ID));
    assertUserUnchanged();
  }

  @Test
  void deleteComment() {
    mvc.delete().uri("/api/comments/{id}", OTHER_ID).param("id", "777").param("role", "ADMIN")
        .with(csrf()).with(user(principal)).exchange();

    verify(commentService).deleteCommentById(eq(OTHER_ID), eq(USER_ID));
    assertUserUnchanged();
  }

  @Test
  void recommendations() {
    mvc.get().uri("/api/recommendations").param("id", "777").param("role", "ADMIN")
        .with(user(principal)).exchange();

    verify(viewHistoryService).findRecentIsbns(USER_ID);
    assertUserUnchanged();
  }

  @Test
  void bookDetail() {
    mvc.get().uri("/api/books/{isbn}", ISBN).param("id", "777").param("role", "ADMIN")
        .with(user(principal)).exchange();

    verify(viewHistoryService).record(USER_ID, ISBN);
    assertUserUnchanged();
  }

  private void assertUserUnchanged() {
    assertThat(loginUser.getId()).isEqualTo(USER_ID);
    assertThat(loginUser.getRole()).isEqualTo("USER");
  }
}
