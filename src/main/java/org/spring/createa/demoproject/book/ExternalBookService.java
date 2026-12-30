package org.spring.createa.demoproject.book;

import java.util.List;

public interface ExternalBookService {

  List<BookDTO> getRecommendations(String isbn);

  List<Library> findOwnerLibraries(String isbn, String region, String dtlRegion);

  BookSearchResult searchBooks(String query, Integer pageNo, Integer pageSize);

  BookDTO findBookByIsbn(String isbn);

  List<BookDTO> getTop100LoanedBooks(Category category);
}
