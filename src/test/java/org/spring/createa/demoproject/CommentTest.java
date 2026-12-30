package org.spring.createa.demoproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.Repository.CommentRepository;
import org.spring.createa.demoproject.Repository.UserRepository;
import org.spring.createa.demoproject.domain.Comment;
import org.spring.createa.demoproject.domain.User;
import org.spring.createa.demoproject.exception.CommentAccessDeniedException;
import org.spring.createa.demoproject.service.CommentService;
import org.spring.createa.demoproject.service.UserService;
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
  Comment comment = new Comment("9791198363510", "재밌네요", 3, user);

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  void checkCommentPropertyExceptCommenter() {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    Comment savedComment = commentService.findCommentById(savedCommentId);

    assertThat(savedComment.getIsbn13()).isEqualTo(comment.getIsbn13());
    assertThat(savedComment.getContent()).isEqualTo(comment.getContent());
    assertThat(savedComment.getScore()).isEqualTo(comment.getScore());
    assertThat(savedComment.getLikes()).isEqualTo(0);
  }

  @Test
  void checkCommenter() {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    Comment savedComment = commentService.findCommentById(savedCommentId);

    assertThat(savedComment.getCommenter()).isEqualTo(user);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3, 5})
  void checkValidScore(int score) {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    Comment patchedComment = commentService.patchComment(savedCommentId, null, score, user);
    assertThat(patchedComment.getScore()).isEqualTo(score);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 6})
  void checkInvalidScore(int score) {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    assertThatThrownBy(
        () -> commentService.patchComment(savedCommentId, null, score, user)).isInstanceOf(
        ConstraintViolationException.class);
  }

  @Test
  void checkPatchComment() {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    commentService.patchComment(savedCommentId, "안녕", 5, user);

    Comment savedComment = commentService.findCommentById(savedCommentId);
    assertThat(savedComment.getContent()).isEqualTo("안녕");
  }

  @Test
  void checkDeleteComment() {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    commentService.deleteCommentById(savedCommentId, user);

    Comment savedComment = commentService.findCommentById(savedCommentId);

    assertThat(savedComment).isNull();
  }

  @Test
  void CheckUnAuthorizedPatchComment() {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    assertThatThrownBy(
        () -> commentService.patchComment(savedCommentId, "haha! I hacked your comment", 5,
            anotherUser)).isInstanceOf(
        CommentAccessDeniedException.class);
  }

  @Test
  void CheckUnAuthorizedDeleteComment() {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    assertThatThrownBy(
        () -> commentService.deleteCommentById(savedCommentId, anotherUser)).isInstanceOf(
        CommentAccessDeniedException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  void checkLike(int repeat) {
    userService.register(user);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, user);
    }

    Comment savedComment = commentService.findCommentByIdWithCommenterAndLiker(savedCommentId);

    assertThat(savedComment.getLiker().size()).isEqualTo(1);
    assertThat(savedComment.getLikes()).isEqualTo(1);
    assertThat(savedComment.getLiker().contains(user)).isTrue();
  }

  @Test
  @DisplayName("좋아요는 기존 테이블의 컬럼(like_id = 댓글, liker_id = 사용자)에 저장된다")
  void likeUsesExistingColumns() {
    userService.register(user);
    int commentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    commentService.likeOrUnlikeComment(commentId, user);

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
        comment.getScore(), user).getId();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, user);
    }

    Comment savedComment = commentService.findCommentByIdWithCommenterAndLiker(savedCommentId);
    assertThat(savedComment.getLiker().isEmpty()).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  void checkComplexLike(int repeat) {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, user);
      commentService.likeOrUnlikeComment(savedCommentId, anotherUser);
    }

    Comment savedComment = commentService.findCommentByIdWithCommenterAndLiker(savedCommentId);

    assertThat(savedComment.getLiker().size()).isEqualTo(2);
    assertThat(savedComment.getLikes()).isEqualTo(2);
    assertThat(savedComment.getLiker().contains(user)).isTrue();
    assertThat(savedComment.getLiker().contains(anotherUser)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {2, 4})
  void checkComplexDoubleLike(int repeat) {
    userService.register(user);
    userService.register(anotherUser);

    int savedCommentId = commentService.addComment(comment.getIsbn13(), comment.getContent(),
        comment.getScore(), user).getId();

    for (int i = 0; i < repeat; i++) {
      commentService.likeOrUnlikeComment(savedCommentId, user);
      commentService.likeOrUnlikeComment(savedCommentId, anotherUser);
    }

    Comment savedComment = commentService.findCommentByIdWithCommenterAndLiker(savedCommentId);
    assertThat(savedComment.getLiker().isEmpty()).isTrue();
  }

}
