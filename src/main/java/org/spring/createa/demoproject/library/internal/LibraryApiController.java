package org.spring.createa.demoproject.library.internal;

import java.util.List;
import org.spring.createa.demoproject.common.Isbn13;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LibraryApiController {

  private final LibraryService libraryService;

  LibraryApiController(LibraryService libraryService) {
    this.libraryService = libraryService;
  }

  @GetMapping("/api/books/{isbn13}/libraries")
  List<Library> libraries(@PathVariable @Isbn13 String isbn13, @RequestParam String region,
      @RequestParam String dtlRegion) {
    return libraryService.findOwnerLibraries(isbn13, region, dtlRegion);
  }
}
