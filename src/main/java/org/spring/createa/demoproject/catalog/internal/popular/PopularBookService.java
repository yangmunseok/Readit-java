package org.spring.createa.demoproject.catalog.internal.popular;

import java.util.List;
import org.spring.createa.demoproject.catalog.Book;

/** 분야별 인기 도서. 무엇을 기준으로 고르는지는 구현이 정한다. */
public interface PopularBookService {

  List<Book> getPopularBooks(Category category);
}
