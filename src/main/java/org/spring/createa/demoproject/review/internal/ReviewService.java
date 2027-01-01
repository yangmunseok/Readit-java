package org.spring.createa.demoproject.review.internal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
class ReviewService {

  private static final String UNKNOWN_USER = "알 수 없음";

  private final ReviewRepository reviewRepository;

  public ReviewService(ReviewRepository reviewRepository) {
    this.reviewRepository = reviewRepository;
  }

  @Transactional
  public ReviewView addReview(String isbn13, String review, int score, int userId,
      String userName) {
    Review newReview = reviewRepository.save(
        new Review(isbn13, review, score, userId, userName));
    return toView(newReview, userId);
  }

  @Transactional
  public void likeOrUnlikeReview(int reviewId, int userId) {
    Review review = getReview(reviewId);
    if (review.getLikerIds().remove(userId)) {
      review.setLikes(review.getLikes() - 1);
    } else {
      review.getLikerIds().add(userId);
      review.setLikes(review.getLikes() + 1);
    }
    reviewRepository.save(review);
  }

  /** @param viewerId 로그인하지 않았으면 null */
  @Transactional(readOnly = true)
  public List<ReviewView> findReviewsByIsbn13(String isbn13, Integer viewerId) {
    return reviewRepository.findReviewsByIsbn13(isbn13).stream()
        .map(review -> toView(review, viewerId)).toList();
  }

  @Transactional
  public void deleteReviewById(int reviewId, int userId) {
    Review exReview = getReview(reviewId);
    if (!exReview.isWrittenBy(userId)) {
      throw new ReviewAccessDeniedException("다른 사람의 댓글을 삭제할 수 없습니다.");
    }
    reviewRepository.deleteReviewById(exReview.getId());
  }

  @Transactional
  public ReviewView patchReview(int reviewId, String content,
      @Min(value = 1, message = "별점은 최소 1점이어야 합니다.")
      @Max(value = 5, message = "별점은 최대 5점이어야 합니다.") Integer score, int userId) {
    Review exReview = getReview(reviewId);
    if (!exReview.isWrittenBy(userId)) {
      throw new ReviewAccessDeniedException("다른 사람의 댓글을 변경할 수 없습니다.");
    }

    content = (content == null) ? exReview.getContent() : content;
    score = (score == null) ? exReview.getScore() : score;

    exReview.setContent(content);
    exReview.setScore(score);

    return toView(reviewRepository.save(exReview), userId);
  }

  @Transactional(readOnly = true)
  public ReviewView findReviewById(int id, int viewerId) {
    Review review = reviewRepository.findReviewById(id);
    return review == null ? null : toView(review, viewerId);
  }

  private Review getReview(int id) {
    Review review = reviewRepository.findReviewById(id);
    if (review == null) {
      throw new ReviewNotFoundException();
    }
    return review;
  }

  private ReviewView toView(Review review, Integer viewerId) {
    return new ReviewView(review.getId(), review.getIsbn13(), review.getContent(),
        review.getScore(), review.getLikes(),
        Objects.requireNonNullElse(review.getCommenterName(), UNKNOWN_USER),
        viewerId != null && review.getLikerIds().contains(viewerId),
        viewerId != null && review.isWrittenBy(viewerId));
  }
}
