package org.spring.createa.demoproject.book.internal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.Arrays;
import java.util.List;
import org.spring.createa.demoproject.Isbn13;
import org.spring.createa.demoproject.book.BookResponse;
import org.spring.createa.demoproject.book.BookSearchResult;
import org.spring.createa.demoproject.book.BookSearchService;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.Library;
import org.spring.createa.demoproject.book.LibraryService;
import org.spring.createa.demoproject.book.PopularBookService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookApiController {

  private final BookSearchService bookSearchService;
  private final PopularBookService popularBookService;
  private final LibraryService libraryService;

  public BookApiController(BookSearchService bookSearchService,
      PopularBookService popularBookService, LibraryService libraryService) {
    this.bookSearchService = bookSearchService;
    this.popularBookService = popularBookService;
    this.libraryService = libraryService;
  }

  @GetMapping
  SearchResponse search(@RequestParam @NotBlank String query,
      @RequestParam(defaultValue = "1") @Min(1) @Max(50) int page,
      @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
    BookSearchResult result = bookSearchService.searchBooks(query, page, size);
    return new SearchResponse(result.books().stream().map(BookResponse::from).toList(),
        result.totalPages());
  }

  @GetMapping("/popular")
  List<BookResponse> popular(@RequestParam(defaultValue = "TOTAL") Category category) {
    return popularBookService.getPopularBooks(category).stream()
        .map(BookResponse::from).toList();
  }

  @GetMapping("/categories")
  List<CategoryResponse> categories() {
    return Arrays.stream(Category.values())
        .map(category -> new CategoryResponse(category.name(), category.getValue())).toList();
  }

  @GetMapping("/{isbn13}/libraries")
  List<Library> libraries(@PathVariable @Isbn13 String isbn13, @RequestParam String region,
      @RequestParam String dtlRegion) {
    return libraryService.findOwnerLibraries(isbn13, region, dtlRegion);
  }

  record SearchResponse(List<BookResponse> books, int totalPages) {

  }

  record CategoryResponse(String code, String name) {

  }
}
