package org.spring.createa.demoproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.domain.Category;
import org.spring.createa.demoproject.domain.Comment;
import org.spring.createa.demoproject.domain.User;
import org.spring.createa.demoproject.dto.BookDTO;
import org.spring.createa.demoproject.dto.UserPrincipal;
import org.spring.createa.demoproject.service.CommentService;
import org.spring.createa.demoproject.service.ExternalBookService;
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
  ExternalBookService externalBookService;

  User loginUser;
  UserPrincipal principal;

  @BeforeEach
  void init() {
    loginUser = new User("tester@mail.com", "tester", "USER", "local", "pass");
    loginUser.setId(USER_ID);
    loginUser.setBookOfInterest(ISBN);
    principal = UserPrincipal.builder().user(loginUser).name("tester").build();

    Comment comment = new Comment(ISBN, "재밌네요", 3, loginUser);
    comment.setId(OTHER_ID);
    comment.setLiker(Set.of());
    when(commentService.findCommentById(anyInt())).thenReturn(comment);
    when(commentService.patchComment(anyInt(), any(), any(), any())).thenReturn(comment);

    BookDTO book = new BookDTO(1, "아몬드", "손원평", "창비", null, "2017", ISBN, null, null, null,
        null, "설명", "https://example.com/book.jpg", 1);
    when(externalBookService.findBookByIsbn(ISBN)).thenReturn(book);
    when(externalBookService.getTop100LoanedBooks(Category.TOTAL))
        .thenReturn(Collections.nCopies(6, book));
    when(externalBookService.getRecommendations(any())).thenReturn(List.of());
  }

  @Test
  void likeOrUnlikeComment() {
    mvc.post().uri("/comments/{id}/likeOrUnlike", OTHER_ID).param("role", "ADMIN")
        .with(csrf()).with(user(principal)).exchange();

    verify(commentService).likeOrUnlikeComment(eq(OTHER_ID), same(loginUser));
    assertUserUnchanged();
  }

  @Test
  void postComment() {
    mvc.post().uri("/comments").param("isbn13", ISBN).param("comment", "재밌네요")
        .param("score", "3").param("id", "777").param("role", "ADMIN")
        .with(csrf()).with(user(principal)).exchange();

    verify(commentService).addComment(eq(ISBN), eq("재밌네요"), eq(3), same(loginUser));
    assertUserUnchanged();
  }

  @Test
  void patchComment() {
    mvc.patch().uri("/comments").param("id", "777").param("content", "수정")
        .param("score", "5").param("role", "ADMIN")
        .with(csrf()).with(user(principal)).exchange();

    verify(commentService).patchComment(eq(OTHER_ID), eq("수정"), eq(5), same(loginUser));
    assertUserUnchanged();
  }

  @Test
  void deleteComment() {
    mvc.delete().uri("/comments").param("id", "777").param("role", "ADMIN")
        .contentType(MediaType.APPLICATION_JSON).content("{\"id\": 777}")
        .with(csrf()).with(user(principal)).exchange();

    verify(commentService).deleteCommentById(eq(OTHER_ID), same(loginUser));
    assertUserUnchanged();
  }

  @Test
  void home() {
    mvc.get().uri("/").param("id", "777").param("role", "ADMIN")
        .param("bookOfInterest", "other").with(user(principal)).exchange();

    verify(externalBookService).getRecommendations(ISBN);
    assertUserUnchanged();
  }

  @Test
  void bookDetail() {
    mvc.get().uri("/books/{isbn}", ISBN).param("id", "777").param("role", "ADMIN")
        .with(user(principal)).exchange();

    verify(externalBookService).findBookByIsbn(ISBN);
    assertUserUnchanged();
  }

  private void assertUserUnchanged() {
    assertThat(loginUser.getId()).isEqualTo(USER_ID);
    assertThat(loginUser.getRole()).isEqualTo("USER");
    assertThat(loginUser.getBookOfInterest()).isEqualTo(ISBN);
  }
}
