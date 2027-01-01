package org.spring.createa.demoproject.comment.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.spring.createa.demoproject.user.LoginAs.loginAs;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.ModuleTest;
import org.spring.createa.demoproject.comment.CommentService;
import org.spring.createa.demoproject.user.UserQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@ModuleTest
class CommentApiTest {

  private static final String ISBN = "9788936434267";
  private static final int ME = 1;
  private static final int OTHER = 2;

  @Autowired
  MockMvcTester mvc;
  @Autowired
  CommentService commentService;
  @Autowired
  CommentRepository commentRepository;
  @MockitoBean
  UserQueryService userQueryService;

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    when(userQueryService.findNamesByIds(any())).thenReturn(Map.of(ME, "나", OTHER, "남"));
  }

  @Test
  @DisplayName("리뷰를 쓰고, 고치고, 좋아요를 누르고, 지울 수 있다")
  void commentLifecycle() {
    assertThat(send(HttpMethod.POST, "/api/comments", comment("재밌네요", 4))).hasStatus(201);
    assertThat(get("/api/comments?isbn13=" + ISBN)).bodyJson()
        .extractingPath("$[0]").asMap().containsEntry("commenterName", "나")
        .containsEntry("content", "재밌네요").containsEntry("mine", true)
        .containsEntry("liked", false).doesNotContainKeys("commenter", "commenterId", "likerIds");
    int id = commentService.findCommentsByIsbn13(ISBN, ME).getFirst().id();

    assertThat(send(HttpMethod.PATCH, "/api/comments/" + id, "{\"score\": 5}")).hasStatusOk()
        .bodyJson().extractingPath("$").asMap()
        .containsEntry("score", 5).containsEntry("content", "재밌네요");
    assertThat(send(HttpMethod.POST, "/api/comments/" + id + "/like", "")).hasStatusOk()
        .bodyJson().extractingPath("$").asMap()
        .containsEntry("likes", 1).containsEntry("liked", true);
    assertThat(send(HttpMethod.DELETE, "/api/comments/" + id, "")).hasStatus(204);
    assertThat(commentService.findCommentsByIsbn13(ISBN, ME)).isEmpty();
  }

  @Test
  @DisplayName("좋아요 표시는 누른 사람에게만 보이고, 다시 누르면 취소된다")
  void likeToggle() {
    int id = commentService.addComment(ISBN, "남의 리뷰", 3, OTHER).id();
    String like = "/api/comments/" + id + "/like";

    assertThat(send(HttpMethod.POST, like, "")).bodyJson().extractingPath("$").asMap()
        .containsEntry("liked", true).containsEntry("likes", 1).containsEntry("mine", false);
    assertThat(commentService.findCommentById(id, OTHER).liked()).isFalse();
    assertThat(send(HttpMethod.POST, like, "")).bodyJson().extractingPath("$").asMap()
        .containsEntry("liked", false).containsEntry("likes", 0);
  }

  @Test
  @DisplayName("남의 리뷰는 고치거나 지울 수 없고, 없는 리뷰는 404다")
  void commentErrors() {
    int id = commentService.addComment(ISBN, "남의 리뷰", 3, OTHER).id();

    assertThat(send(HttpMethod.PATCH, "/api/comments/" + id, "{\"score\": 1}")).hasStatus(403);
    assertThat(send(HttpMethod.DELETE, "/api/comments/" + id, "")).hasStatus(403).bodyJson()
        .extractingPath("$.detail").isEqualTo("다른 사람의 댓글을 삭제할 수 없습니다.");
    assertThat(send(HttpMethod.DELETE, "/api/comments/0", "")).hasStatus(404);
    assertThat(send(HttpMethod.POST, "/api/comments/0/like", "")).hasStatus(404);
    assertThat(commentService.findCommentById(id, ME).score()).isEqualTo(3);
  }

  @ParameterizedTest
  @CsvSource({"' ', 3, 내용을 입력해 주세요.", "좋아요, 6, 별점은 최대 5점이어야 합니다.",
      "좋아요, , 별점을 선택해 주세요."})
  @DisplayName("리뷰 입력값이 잘못되면 이유를 알려준다")
  void invalidComment(String content, Integer score, String message) {
    assertThat(send(HttpMethod.POST, "/api/comments", comment(content, score))).hasStatus(400)
        .bodyJson().extractingPath("$.detail").isEqualTo(message);
  }

  @Test
  @DisplayName("DB에 담을 수 없는 긴 리뷰는 400이다")
  void tooLongComment() {
    assertThat(send(HttpMethod.POST, "/api/comments", comment("a".repeat(256), 3))).hasStatus(400);
  }

  @ParameterizedTest
  @ValueSource(strings = {"abc", "978893643426", "97889364342670", "978893643426X"})
  @DisplayName("ISBN이 숫자 13자리가 아니면 400을 돌려준다")
  void invalidIsbn(String isbn) {
    String message = "ISBN은 숫자 13자리여야 합니다.";

    assertThat(get("/api/comments?isbn13=" + isbn)).hasStatus(400)
        .bodyJson().extractingPath("$.detail").isEqualTo(message);
    assertThat(send(HttpMethod.POST, "/api/comments", comment("재밌네요", 3).replace(ISBN, isbn)))
        .hasStatus(400).bodyJson().extractingPath("$.detail").isEqualTo(message);
  }

  private MvcTestResult get(String uri) {
    return mvc.get().uri(uri).with(loginAs(ME, "나")).exchange();
  }

  private MvcTestResult send(HttpMethod method, String uri, String body) {
    return mvc.method(method).uri(uri).with(csrf()).with(loginAs(ME, "나"))
        .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
  }

  private String comment(String content, Integer score) {
    return "{\"isbn13\": \"%s\", \"content\": \"%s\", \"score\": %s}"
        .formatted(ISBN, content, score);
  }
}
