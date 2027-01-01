package org.spring.createa.demoproject.book;

/** 책을 찾고 정보를 가져온다. */
public interface BookSearchService {

  BookSearchResult searchBooks(String query, Integer pageNo, Integer pageSize);

  /** @throws java.util.NoSuchElementException 책이 없으면 */
  BookDTO findBookByIsbn(String isbn13);
}
