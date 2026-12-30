package org.spring.createa.demoproject.comment.internal;

import jakarta.validation.Valid;
import org.spring.createa.demoproject.comment.CommentService;
import org.spring.createa.demoproject.comment.CommentView;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class CommentController {

  public static final String COMPONENT_BOX_COMMENT_BOX = "component/box :: commentBox";
  CommentService commentService;

  @Autowired
  public CommentController(CommentService commentService) {
    this.commentService = commentService;
  }

  @ModelAttribute("user")
  UserSummary populateUser(@CurrentUser UserSummary user) {
    return user;
  }

  @PostMapping("/comments")
  String postComment(@ModelAttribute @Valid PostCommentRequestBody body,
      @CurrentUser UserSummary user) {
    commentService.addComment(body.isbn13(), body.comment(), body.score(), user.id());
    return "redirect:/books/" + body.isbn13();
  }

  @PostMapping("/comments/{id}/likeOrUnlike")
  String likeOrUnlikeComment(@PathVariable int id,
      @CurrentUser UserSummary user, Model model) {
    commentService.likeOrUnlikeComment(id, user.id());
    model.addAttribute("comment", commentService.findCommentById(id, user.id()));
    return COMPONENT_BOX_COMMENT_BOX;
  }

  @ResponseBody
  @DeleteMapping("/comments")
  void deleteComment(@RequestBody DeleteCommentRequestBody body,
      @CurrentUser UserSummary user) {
    commentService.deleteCommentById(body.id(), user.id());
  }

  @PatchMapping("/comments")
  String patchComment(PatchCommentRequestBody body,
      @CurrentUser UserSummary user) {
    CommentView comment = commentService.patchComment(body.id(), body.content(), body.score(),
        user.id());
    return "redirect:/books/" + comment.isbn13();
  }
}
