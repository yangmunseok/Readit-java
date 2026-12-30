package org.spring.createa.demoproject.web;

import java.util.ArrayList;
import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.book.Library;
import org.spring.createa.demoproject.comment.CommentService;
import org.spring.createa.demoproject.history.ViewHistoryService;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Controller
public class BookDetailController {

  private final ExternalBookService externalBookService;
  private final CommentService commentService;
  private final ViewHistoryService viewHistoryService;

  public BookDetailController(ExternalBookService externalBookService,
      CommentService commentService, ViewHistoryService viewHistoryService) {
    this.externalBookService = externalBookService;
    this.commentService = commentService;
    this.viewHistoryService = viewHistoryService;
  }

  @ModelAttribute("user")
  UserSummary populateUser(@CurrentUser UserSummary user) {
    return user;
  }

  @GetMapping("/books/{isbn}")
  String getBookByIsbn(@CurrentUser UserSummary user, @PathVariable String isbn,
      Model model) {
    try {
      BookDTO book = externalBookService.findBookByIsbn(isbn);

      model.addAttribute("book", book);
      model.addAttribute("libraries", new ArrayList<Library>());
      model.addAttribute("reviews", commentService.findCommentsByIsbn13(isbn, user.id()));

      viewHistoryService.record(user.id(), isbn);
    } catch (Exception e) {
      log.error(e.getMessage());
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    return "book-detail";
  }
}
