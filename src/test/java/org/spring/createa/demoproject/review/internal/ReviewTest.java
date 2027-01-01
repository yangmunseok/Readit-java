package org.spring.createa.demoproject.review.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.validation.ConstraintViolationException;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.ModuleTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@ModuleTest
public class ReviewTest {

  @Autowired
  ReviewService reviewService;

  @Autowired
  ReviewRepository reviewRepository;

  @Autowired
  JdbcTemplate jdbcTemplate;

  private static final int USER_ID = 1;
  private static final int ANOTHER_USER_ID = 2;

  Review review = new Review("9791198363510", "재밌네요", 3, null, null);

  @BeforeEach
  void init() {
    reviewRepository.deleteAll();
  }

  @Test
  void checkReviewPropertyExceptCommenter() {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    ReviewView savedReview = reviewService.findReviewById(savedReviewId,
        USER_ID);

    assertThat(savedReview.isbn13()).isEqualTo(review.getIsbn13());
    assertThat(savedReview.content()).isEqualTo(review.getContent());
    assertThat(savedReview.score()).isEqualTo(review.getScore());
    assertThat(savedReview.likes()).isEqualTo(0);
  }

  @Test
  void checkCommenter() {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    ReviewView savedReview = reviewService.findReviewById(savedReviewId,
        USER_ID);

    assertThat(savedReview.commenterName()).isEqualTo("name");
    assertThat(savedReview.mine()).isTrue();
    assertThat(reviewService.findReviewById(savedReviewId, USER_ID + 1).mine()).isFalse();
  }

  @Test
  @DisplayName("작성자 이름이 저장되지 않은 예전 리뷰도 보여준다")
  void showsReviewsWithoutName() {
    reviewRepository.save(review);

    assertThat(reviewService.findReviewsByIsbn13(review.getIsbn13(), USER_ID))
        .extracting(ReviewView::commenterName).containsExactly("알 수 없음");
  }

  @Test
  @DisplayName("작성일이 저장되고, 수정해도 바뀌지 않는다")
  void keepsCreatedAt() {
    int id = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();
    Date createdAt = reviewRepository.findReviewById(id).getCreatedAt();
    assertThat(createdAt).isNotNull();

    reviewService.patchReview(id, "수정", null, USER_ID);

    assertThat(reviewRepository.findReviewById(id).getCreatedAt()).isEqualTo(createdAt);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3, 5})
  void checkValidScore(int score) {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    ReviewView patchedReview = reviewService.patchReview(savedReviewId, null, score, USER_ID);
    assertThat(patchedReview.score()).isEqualTo(score);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 6})
  void checkInvalidScore(int score) {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    assertThatThrownBy(
        () -> reviewService.patchReview(savedReviewId, null, score, USER_ID)).isInstanceOf(
        ConstraintViolationException.class);
  }

  @Test
  void checkPatchReview() {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    reviewService.patchReview(savedReviewId, "안녕", 5, USER_ID);

    ReviewView savedReview = reviewService.findReviewById(savedReviewId,
        USER_ID);
    assertThat(savedReview.content()).isEqualTo("안녕");
  }

  @Test
  void checkDeleteReview() {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    reviewService.deleteReviewById(savedReviewId, USER_ID);

    ReviewView savedReview = reviewService.findReviewById(savedReviewId,
        USER_ID);

    assertThat(savedReview).isNull();
  }

  @Test
  void CheckUnAuthorizedPatchReview() {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    assertThatThrownBy(
        () -> reviewService.patchReview(savedReviewId, "haha! I hacked your comment", 5,
            ANOTHER_USER_ID)).isInstanceOf(
        ReviewAccessDeniedException.class);
  }

  @Test
  void CheckUnAuthorizedDeleteReview() {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    assertThatThrownBy(
        () -> reviewService.deleteReviewById(savedReviewId, ANOTHER_USER_ID)).isInstanceOf(
        ReviewAccessDeniedException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  void checkLike(int repeat) {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    for (int i = 0; i < repeat; i++) {
      reviewService.likeOrUnlikeReview(savedReviewId, USER_ID);
    }

    ReviewView savedReview = reviewService.findReviewById(savedReviewId, USER_ID);

    assertThat(savedReview.likes()).isEqualTo(1);
    assertThat(savedReview.liked()).isTrue();
  }

  @Test
  @DisplayName("좋아요는 기존 테이블의 컬럼(like_id = 댓글, liker_id = 사용자)에 저장된다")
  void likeUsesExistingColumns() {
    int reviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    reviewService.likeOrUnlikeReview(reviewId, USER_ID);

    Integer rows = jdbcTemplate.queryForObject(
        "select count(*) from comments_liker where like_id = ? and liker_id = ?",
        Integer.class, reviewId, USER_ID);
    assertThat(rows).isEqualTo(1);
  }

  @ParameterizedTest
  @ValueSource(ints = {2, 4})
  void checkDoubleLike(int repeat) {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    for (int i = 0; i < repeat; i++) {
      reviewService.likeOrUnlikeReview(savedReviewId, USER_ID);
    }

    ReviewView savedReview = reviewService.findReviewById(savedReviewId, USER_ID);
    assertThat(savedReview.likes()).isZero();
    assertThat(savedReview.liked()).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  void checkComplexLike(int repeat) {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    for (int i = 0; i < repeat; i++) {
      reviewService.likeOrUnlikeReview(savedReviewId, USER_ID);
      reviewService.likeOrUnlikeReview(savedReviewId, ANOTHER_USER_ID);
    }

    ReviewView savedReview = reviewService.findReviewById(savedReviewId, USER_ID);

    assertThat(savedReview.likes()).isEqualTo(2);
    assertThat(savedReview.liked()).isTrue();
    assertThat(reviewService.findReviewById(savedReviewId, ANOTHER_USER_ID).liked())
        .isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {2, 4})
  void checkComplexDoubleLike(int repeat) {
    int savedReviewId = reviewService.addReview(review.getIsbn13(), review.getContent(),
        review.getScore(), USER_ID, "name").id();

    for (int i = 0; i < repeat; i++) {
      reviewService.likeOrUnlikeReview(savedReviewId, USER_ID);
      reviewService.likeOrUnlikeReview(savedReviewId, ANOTHER_USER_ID);
    }

    ReviewView savedReview = reviewService.findReviewById(savedReviewId, USER_ID);
    assertThat(savedReview.likes()).isZero();
    assertThat(savedReview.liked()).isFalse();
  }

}
