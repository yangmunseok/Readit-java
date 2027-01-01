package org.spring.createa.demoproject.book.internal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.Arrays;
import java.util.List;
import org.spring.createa.demoproject.Isbn13;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.BookViewed;
import org.spring.createa.demoproject.book.internal.popular.Category;
import org.spring.createa.demoproject.book.internal.popular.PopularBookService;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/books")
public class BookApiController {

  private final BookSearchService bookSearchService;
  private final PopularBookService popularBookService;
  private final LibraryService libraryService;
  private final ApplicationEventPublisher eventPublisher;

  public BookApiController(BookSearchService bookSearchService,
      PopularBookService popularBookService, LibraryService libraryService,
      ApplicationEventPublisher eventPublisher) {
    this.bookSearchService = bookSearchService;
    this.popularBookService = popularBookService;
    this.libraryService = libraryService;
    this.eventPublisher = eventPublisher;
  }

  @GetMapping
  BookSearchResult search(@RequestParam @NotBlank String query,
      @RequestParam(defaultValue = "1") @Min(1) @Max(50) int page,
      @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
    return bookSearchService.searchBooks(query, page, size);
  }

  @GetMapping("/popular")
  List<Book> popular(@RequestParam(defaultValue = "TOTAL") Category category) {
    return popularBookService.getPopularBooks(category);
  }

  @GetMapping("/categories")
  List<CategoryResponse> categories() {
    return Arrays.stream(Category.values())
        .map(category -> new CategoryResponse(category.name(), category.getValue())).toList();
  }

  @GetMapping("/{isbn13}")
  Book detail(@PathVariable @Isbn13 String isbn13, @CurrentUser UserSummary user) {
    Book book = bookSearchService.findBookByIsbn(isbn13).orElseThrow(() ->
        new ResponseStatusException(HttpStatus.NOT_FOUND, "책을 찾을 수 없습니다."));
    if (user != null) {
      eventPublisher.publishEvent(new BookViewed(user.id(), isbn13));
    }
    return book;
  }

  @GetMapping("/{isbn13}/libraries")
  List<Library> libraries(@PathVariable @Isbn13 String isbn13, @RequestParam String region,
      @RequestParam String dtlRegion) {
    return libraryService.findOwnerLibraries(isbn13, region, dtlRegion);
  }

  record CategoryResponse(String code, String name) {

  }
}
