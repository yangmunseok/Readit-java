package org.spring.createa.demoproject.book.internal;

import java.util.List;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookController {

  private final ExternalBookService externalBookService;

  public BookController(ExternalBookService externalBookService) {
    this.externalBookService = externalBookService;
  }

  @GetMapping("/books/popular")
  String getPopularBooks(@RequestParam(required = false) String category, Model model) {

    List<BookDTO> popularBooks = externalBookService.getTop100LoanedBooks(
        Category.from(category).orElse(Category.TOTAL));

    model.addAttribute("categories", Category.valuesList());
    model.addAttribute("currentCategory", category);
    model.addAttribute("books", popularBooks);
    return "book-popular";
  }
}
