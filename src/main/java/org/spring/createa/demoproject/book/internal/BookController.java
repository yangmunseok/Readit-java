package org.spring.createa.demoproject.book.internal;

import java.util.List;
import java.util.stream.IntStream;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.BookSearchResult;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.book.Library;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookController {

  private final ExternalBookService externalBookService;

  private final String LIBRARY_COMPONENT = "book-detail :: #available-libraries";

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

  @GetMapping("/books")
  String searchBook(@RequestParam String query,
      @RequestParam(required = false) Integer pageNo,
      @RequestParam(required = false) Integer pageSize,
      Model model) {
    pageNo = pageNo == null ? 1 : pageNo;
    pageSize = pageSize == null ? 20 : pageSize;

    BookSearchResult result = externalBookService.searchBooks(query, pageNo, pageSize);

    model.addAttribute("books", result.books());
    model.addAttribute("numbers", IntStream.rangeClosed(1, result.totalPages()).toArray());
    model.addAttribute("currentPage", pageNo);
    model.addAttribute("pageSize", pageSize);
    model.addAttribute("query", query);

    return "book-search";
  }

  @GetMapping("/libraries")
  String searchLibraries(@RequestParam String isbn, @RequestParam String region,
      @RequestParam String dtlRegion, Model model) {
    List<Library> libraries = externalBookService.findOwnerLibraries(isbn, region, dtlRegion);
    model.addAttribute("libraries", libraries);
    return LIBRARY_COMPONENT;
  }
}
