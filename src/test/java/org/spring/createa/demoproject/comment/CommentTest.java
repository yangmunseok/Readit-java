package org.spring.createa.demoproject.comment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import jakarta.validation.ConstraintViolationException;
import java.util.Date;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.ModuleTest;
import org.spring.createa.demoproject.comment.internal.Comment;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
import org.spring.createa.demoproject.user.UserQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@ModuleTest
public class CommentTest {

  @Autowired
  CommentService commentService;

  @Autowired
  CommentRepository commentRepository;

  @MockitoBean
  UserQueryService userQueryService;

  @Autowired
  JdbcTemplate jdbcTemplate;

  private static final int USER_ID = 1;
  private static final int ANOTHER_USER_ID = 2;

  Comment comment = new Comment("9791198363510", "재밌네요", 3, null);

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    when(userQueryService.findNamesByIds(any())).thenReturn(Map.of(USER_ID, "name"));
  }

  @Test
  void checkCommentPropertyExceptCommenter() {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    CommentView savedComment = commentService.findCommentById(savedCommentId,
        USER_ID);

    assertThat(savedComment.isbn13()).isEqualTo(comment.getIsbn13());
    assertThat(savedComment.content()).isEqualTo(comment.getContent());
    assertThat(savedComment.score()).isEqualTo(comment.getScore());
    assertThat(savedComment.likes()).isEqualTo(0);
  }

  @Test
  void checkCommenter() {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    CommentView savedComment = commentService.findCommentById(savedCommentId,
        USER_ID);

    assertThat(savedComment.commenterName()).isEqualTo("name");
    assertThat(savedComment.mine()).isTrue();
    assertThat(commentService.findCommentById(savedCommentId, USER_ID + 1).mine()).isFalse();
  }

  @Test
  @DisplayName("이름이 없는 회원이 쓴 리뷰도 보여준다")
  void showsReviewsOfNamelessUser() {
    commentService.addComment(comment.getIsbn13(), comment.getContent(), comment.getScore(),
        ANOTHER_USER_ID);

    assertThat(commentService.findCommentsByIsbn13(comment.getIsbn13(), USER_ID))
        .extracting(CommentView::commenterName).containsExactly("알 수 없음");
  }

  @Test
  @DisplayName("작성일이 저장되고, 수정해도 바뀌지 않는다")
  void keepsCreatedAt() {
    int id = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();
    Date createdAt = commentRepository.findCommentById(id).getCreatedAt();
    assertThat(createdAt).isNotNull();

    commentService.patchComment(id, "수정", null, USER_ID);

    assertThat(commentRepository.findCommentById(id).getCreatedAt()).isEqualTo(createdAt);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3, 5})
  void checkValidScore(int score) {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    CommentView patchedComment = commentService.patchComment(savedCommentId, null, score, USER_ID);
    assertThat(patchedComment.score()).isEqualTo(score);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 6})
  void checkInvalidScore(int score) {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    assertThatThrownBy(
        () -> commentService.patchComment(savedCommentId, null, score, USER_ID)).isInstanceOf(
        ConstraintViolationException.class);
  }

  @Test
  void checkPatchComment() {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    commentService.patchComment(savedCommentId, "안녕", 5, USER_ID);

    CommentView savedComment = commentService.findCommentById(savedCommentId,
        USER_ID);
    assertThat(savedComment.content()).isEqualTo("안녕");
  }

  @Test
  void checkDeleteComment() {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    commentService.deleteCommentById(savedCommentId, USER_ID);

    CommentView savedComment = commentService.findCommentById(savedCommentId,
        USER_ID);

    assertThat(savedComment).isNull();
  }

  @Test
  void CheckUnAuthorizedPatchComment() {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    assertThatThrownBy(
        () -> commentService.patchComment(savedCommentId, "haha! I hacked your comment", 5,
            ANOTHER_USER_ID)).isInstanceOf(
        CommentAccessDeniedException.class);
  }

  @Test
  void CheckUnAuthorizedDeleteComment() {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    assertThatThrownBy(
        () -> commentService.deleteCommentById(savedCommentId, ANOTHER_USER_ID)).isInstanceOf(
        CommentAccessDeniedException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  void checkLike(int repeat) {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, USER_ID);
    }

    CommentView savedComment = commentService.findCommentById(savedCommentId, USER_ID);

    assertThat(savedComment.likes()).isEqualTo(1);
    assertThat(savedComment.liked()).isTrue();
  }

  @Test
  @DisplayName("좋아요는 기존 테이블의 컬럼(like_id = 댓글, liker_id = 사용자)에 저장된다")
  void likeUsesExistingColumns() {
    int commentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    commentService.likeOrUnlikeComment(commentId, USER_ID);

    Integer rows = jdbcTemplate.queryForObject(
        "select count(*) from comments_liker where like_id = ? and liker_id = ?",
        Integer.class, commentId, USER_ID);
    assertThat(rows).isEqualTo(1);
  }

  @ParameterizedTest
  @ValueSource(ints = {2, 4})
  void checkDoubleLike(int repeat) {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, USER_ID);
    }

    CommentView savedComment = commentService.findCommentById(savedCommentId, USER_ID);
    assertThat(savedComment.likes()).isZero();
    assertThat(savedComment.liked()).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  void checkComplexLike(int repeat) {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, USER_ID);
      commentService.likeOrUnlikeComment(savedCommentId, ANOTHER_USER_ID);
    }

    CommentView savedComment = commentService.findCommentById(savedCommentId, USER_ID);

    assertThat(savedComment.likes()).isEqualTo(2);
    assertThat(savedComment.liked()).isTrue();
    assertThat(commentService.findCommentById(savedCommentId, ANOTHER_USER_ID).liked())
        .isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {2, 4})
  void checkComplexDoubleLike(int repeat) {
    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), USER_ID).id();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, USER_ID);
      commentService.likeOrUnlikeComment(savedCommentId, ANOTHER_USER_ID);
    }

    CommentView savedComment = commentService.findCommentById(savedCommentId, USER_ID);
    assertThat(savedComment.likes()).isZero();
    assertThat(savedComment.liked()).isFalse();
  }

}
