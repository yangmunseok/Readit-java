package org.spring.createa.demoproject.review.internal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.spring.createa.demoproject.common.Isbn13;
import org.spring.createa.demoproject.common.LoginUserId;
import org.spring.createa.demoproject.common.LoginUserName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
public class ReviewApiController {

  private final ReviewService reviewService;

  public ReviewApiController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  @GetMapping
  List<ReviewView> list(@RequestParam @Isbn13 String isbn13, @LoginUserId Integer userId) {
    return reviewService.findReviewsByIsbn13(isbn13, userId);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  ReviewView create(@RequestBody @Valid CreateRequest body, @LoginUserId int userId,
      @LoginUserName String userName) {
    return reviewService.addReview(body.isbn13(), body.content(), body.score(), userId,
        userName);
  }

  /** 보내지 않은 항목은 바꾸지 않는다. */
  @PatchMapping("/{id}")
  ReviewView update(@PathVariable int id, @RequestBody @Valid UpdateRequest body,
      @LoginUserId int userId) {
    return reviewService.patchReview(id, body.content(), body.score(), userId);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void delete(@PathVariable int id, @LoginUserId int userId) {
    reviewService.deleteReviewById(id, userId);
  }

  /** 좋아요를 누르거나, 이미 눌렀으면 취소한다. */
  @PostMapping("/{id}/like")
  ReviewView toggleLike(@PathVariable int id, @LoginUserId int userId) {
    reviewService.likeOrUnlikeReview(id, userId);
    return reviewService.findReviewById(id, userId);
  }

  @ExceptionHandler
  ProblemDetail handle(ReviewAccessDeniedException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
  }

  @ExceptionHandler
  ProblemDetail handle(ReviewNotFoundException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
  }

  record CreateRequest(
      @Isbn13 String isbn13,
      @NotBlank(message = "내용을 입력해 주세요.")
      @Size(max = 255, message = "내용은 255자까지 쓸 수 있습니다.") String content,
      @NotNull(message = "별점을 선택해 주세요.")
      @Min(value = 1, message = "별점은 최소 1점이어야 합니다.")
      @Max(value = 5, message = "별점은 최대 5점이어야 합니다.") Integer score) {

  }

  record UpdateRequest(
      @Pattern(regexp = "(?s).*\\S.*", message = "내용을 입력해 주세요.")
      @Size(max = 255, message = "내용은 255자까지 쓸 수 있습니다.") String content,
      @Min(value = 1, message = "별점은 최소 1점이어야 합니다.")
      @Max(value = 5, message = "별점은 최대 5점이어야 합니다.") Integer score) {

  }
}
