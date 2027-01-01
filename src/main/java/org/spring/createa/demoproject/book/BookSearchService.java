package org.spring.createa.demoproject.book;

import java.util.Optional;

/** 책을 찾고 정보를 가져온다. */
public interface BookSearchService {

  BookSearchResult searchBooks(String query, Integer pageNo, Integer pageSize);

  /** 없는 책이면 비어 있다. */
  Optional<Book> findBookByIsbn(String isbn13);
}
