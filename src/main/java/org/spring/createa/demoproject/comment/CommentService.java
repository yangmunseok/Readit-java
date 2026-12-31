package org.spring.createa.demoproject.comment;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.spring.createa.demoproject.comment.internal.Comment;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
import org.spring.createa.demoproject.user.UserQueryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class CommentService {

  private static final String UNKNOWN_USER = "알 수 없음";

  private final CommentRepository commentRepository;
  private final UserQueryService userQueryService;

  public CommentService(CommentRepository commentRepository, UserQueryService userQueryService) {
    this.commentRepository = commentRepository;
    this.userQueryService = userQueryService;
  }

  @Transactional
  public CommentView addComment(String isbn13, String comment, int score, int userId) {
    Comment newComment = commentRepository.save(new Comment(isbn13, comment, score, userId));
    return toView(newComment, userId);
  }

  @Transactional
  public void likeOrUnlikeComment(int commentId, int userId) {
    Comment comment = getComment(commentId);
    if (comment.getLikerIds().remove(userId)) {
      comment.setLikes(comment.getLikes() - 1);
    } else {
      comment.getLikerIds().add(userId);
      comment.setLikes(comment.getLikes() + 1);
    }
    commentRepository.save(comment);
  }

  /** @param viewerId 로그인하지 않았으면 null */
  @Transactional(readOnly = true)
  public List<CommentView> findCommentsByIsbn13(String isbn13, Integer viewerId) {
    return toViews(commentRepository.findCommentsByIsbn13(isbn13), viewerId);
  }

  @Transactional
  public void deleteCommentById(int commentId, int userId) {
    Comment exComment = getComment(commentId);
    if (!exComment.isWrittenBy(userId)) {
      throw new CommentAccessDeniedException("다른 사람의 댓글을 삭제할 수 없습니다.");
    }
    commentRepository.deleteCommentById(exComment.getId());
  }

  @Transactional
  public CommentView patchComment(int commentId, String content,
      @Min(value = 1, message = "별점은 최소 1점이어야 합니다.")
      @Max(value = 5, message = "별점은 최대 5점이어야 합니다.") Integer score, int userId) {
    Comment exComment = getComment(commentId);
    if (!exComment.isWrittenBy(userId)) {
      throw new CommentAccessDeniedException("다른 사람의 댓글을 변경할 수 없습니다.");
    }

    content = (content == null) ? exComment.getContent() : content;
    score = (score == null) ? exComment.getScore() : score;

    exComment.setContent(content);
    exComment.setScore(score);

    return toView(commentRepository.save(exComment), userId);
  }

  @Transactional(readOnly = true)
  public CommentView findCommentById(int id, int viewerId) {
    Comment comment = commentRepository.findCommentById(id);
    return comment == null ? null : toView(comment, viewerId);
  }

  private Comment getComment(int id) {
    Comment comment = commentRepository.findCommentById(id);
    if (comment == null) {
      throw new CommentNotFoundException();
    }
    return comment;
  }

  private CommentView toView(Comment comment, int viewerId) {
    return toViews(List.of(comment), viewerId).getFirst();
  }

  private List<CommentView> toViews(List<Comment> comments, Integer viewerId) {
    Map<Integer, String> names = userQueryService.findNamesByIds(comments.stream()
        .map(Comment::getCommenterId).filter(Objects::nonNull).collect(Collectors.toSet()));
    return comments.stream()
        .map(comment -> new CommentView(comment.getId(), comment.getIsbn13(), comment.getContent(),
            comment.getScore(), comment.getLikes(),
            names.getOrDefault(comment.getCommenterId(), UNKNOWN_USER),
            viewerId != null && comment.getLikerIds().contains(viewerId),
            viewerId != null && comment.isWrittenBy(viewerId)))
        .toList();
  }
}
