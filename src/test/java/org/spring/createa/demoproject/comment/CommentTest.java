package org.spring.createa.demoproject.comment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintViolationException;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.comment.internal.Comment;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.spring.createa.demoproject.user.internal.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class CommentTest {

  @Autowired
  CommentService commentService;

  @Autowired
  UserRepository userRepository;
  @Autowired
  CommentRepository commentRepository;

  @Autowired
  UserService userService;

  @Autowired
  JdbcTemplate jdbcTemplate;

  User user = new User("tester@mail.com", "name", "user", "local", "pass");
  User anotherUser = new User("hacker@mail.com", "hacker", "user", "local", "pass");
  Comment comment = new Comment("9791198363510", "재밌네요", 3, null);

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  void checkCommentPropertyExceptCommenter() {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    CommentView savedComment = commentService.findCommentById(savedCommentId,
        user.getId());

    assertThat(savedComment.isbn13()).isEqualTo(comment.getIsbn13());
    assertThat(savedComment.content()).isEqualTo(comment.getContent());
    assertThat(savedComment.score()).isEqualTo(comment.getScore());
    assertThat(savedComment.likes()).isEqualTo(0);
  }

  @Test
  void checkCommenter() {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    CommentView savedComment = commentService.findCommentById(savedCommentId,
        user.getId());

    assertThat(savedComment.commenterName()).isEqualTo(user.getName());
    assertThat(savedComment.mine()).isTrue();
    assertThat(commentService.findCommentById(savedCommentId, user.getId() + 1).mine()).isFalse();
  }

  @Test
  @DisplayName("작성일이 저장되고, 수정해도 바뀌지 않는다")
  void keepsCreatedAt() {
    userService.register(user);
    int id = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();
    Date createdAt = commentRepository.findCommentById(id).getCreatedAt();
    assertThat(createdAt).isNotNull();

    commentService.patchComment(id, "수정", null, user.getId());

    assertThat(commentRepository.findCommentById(id).getCreatedAt()).isEqualTo(createdAt);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3, 5})
  void checkValidScore(int score) {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    CommentView patchedComment = commentService.patchComment(savedCommentId, null, score, user.getId());
    assertThat(patchedComment.score()).isEqualTo(score);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 6})
  void checkInvalidScore(int score) {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    assertThatThrownBy(
        () -> commentService.patchComment(savedCommentId, null, score, user.getId())).isInstanceOf(
        ConstraintViolationException.class);
  }

  @Test
  void checkPatchComment() {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    commentService.patchComment(savedCommentId, "안녕", 5, user.getId());

    CommentView savedComment = commentService.findCommentById(savedCommentId,
        user.getId());
    assertThat(savedComment.content()).isEqualTo("안녕");
  }

  @Test
  void checkDeleteComment() {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    commentService.deleteCommentById(savedCommentId, user.getId());

    CommentView savedComment = commentService.findCommentById(savedCommentId,
        user.getId());

    assertThat(savedComment).isNull();
  }

  @Test
  void CheckUnAuthorizedPatchComment() {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    assertThatThrownBy(
        () -> commentService.patchComment(savedCommentId, "haha! I hacked your comment", 5,
            anotherUser.getId())).isInstanceOf(
        CommentAccessDeniedException.class);
  }

  @Test
  void CheckUnAuthorizedDeleteComment() {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    assertThatThrownBy(
        () -> commentService.deleteCommentById(savedCommentId, anotherUser.getId())).isInstanceOf(
        CommentAccessDeniedException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  void checkLike(int repeat) {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, user.getId());
    }

    CommentView savedComment = commentService.findCommentById(savedCommentId, user.getId());

    assertThat(savedComment.likes()).isEqualTo(1);
    assertThat(savedComment.liked()).isTrue();
  }

  @Test
  @DisplayName("좋아요는 기존 테이블의 컬럼(like_id = 댓글, liker_id = 사용자)에 저장된다")
  void likeUsesExistingColumns() {
    userService.register(user);
    int commentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    commentService.likeOrUnlikeComment(commentId, user.getId());

    Integer rows = jdbcTemplate.queryForObject(
        "select count(*) from comments_liker where like_id = ? and liker_id = ?",
        Integer.class, commentId, user.getId());
    assertThat(rows).isEqualTo(1);
  }

  @ParameterizedTest
  @ValueSource(ints = {2, 4})
  void checkDoubleLike(int repeat) {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, user.getId());
    }

    CommentView savedComment = commentService.findCommentById(savedCommentId, user.getId());
    assertThat(savedComment.likes()).isZero();
    assertThat(savedComment.liked()).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  void checkComplexLike(int repeat) {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, user.getId());
      commentService.likeOrUnlikeComment(savedCommentId, anotherUser.getId());
    }

    CommentView savedComment = commentService.findCommentById(savedCommentId, user.getId());

    assertThat(savedComment.likes()).isEqualTo(2);
    assertThat(savedComment.liked()).isTrue();
    assertThat(commentService.findCommentById(savedCommentId, anotherUser.getId()).liked())
        .isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {2, 4})
  void checkComplexDoubleLike(int repeat) {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user.getId()).id();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, user.getId());
      commentService.likeOrUnlikeComment(savedCommentId, anotherUser.getId());
    }

    CommentView savedComment = commentService.findCommentById(savedCommentId, user.getId());
    assertThat(savedComment.likes()).isZero();
    assertThat(savedComment.liked()).isFalse();
  }

}
