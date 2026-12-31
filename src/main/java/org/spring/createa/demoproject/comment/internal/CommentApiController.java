package org.spring.createa.demoproject.comment.internal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.spring.createa.demoproject.Isbn13;
import org.spring.createa.demoproject.comment.CommentAccessDeniedException;
import org.spring.createa.demoproject.comment.CommentNotFoundException;
import org.spring.createa.demoproject.comment.CommentService;
import org.spring.createa.demoproject.comment.CommentView;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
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
public class CommentApiController {

  private final CommentService commentService;

  public CommentApiController(CommentService commentService) {
    this.commentService = commentService;
  }

  @GetMapping
  List<CommentView> list(@RequestParam @Isbn13 String isbn13, @CurrentUser UserSummary user) {
    return commentService.findCommentsByIsbn13(isbn13, user == null ? null : user.id());
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  CommentView create(@RequestBody @Valid CreateRequest body, @CurrentUser UserSummary user) {
    return commentService.addComment(body.isbn13(), body.content(), body.score(), user.id());
  }

  /** 보내지 않은 항목은 바꾸지 않는다. */
  @PatchMapping("/{id}")
  CommentView update(@PathVariable int id, @RequestBody @Valid UpdateRequest body,
      @CurrentUser UserSummary user) {
    return commentService.patchComment(id, body.content(), body.score(), user.id());
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void delete(@PathVariable int id, @CurrentUser UserSummary user) {
    commentService.deleteCommentById(id, user.id());
  }

  /** 좋아요를 누르거나, 이미 눌렀으면 취소한다. */
  @PostMapping("/{id}/like")
  CommentView toggleLike(@PathVariable int id, @CurrentUser UserSummary user) {
    commentService.likeOrUnlikeComment(id, user.id());
    return commentService.findCommentById(id, user.id());
  }

  @ExceptionHandler
  ProblemDetail handle(CommentAccessDeniedException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
  }

  @ExceptionHandler
  ProblemDetail handle(CommentNotFoundException e) {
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
