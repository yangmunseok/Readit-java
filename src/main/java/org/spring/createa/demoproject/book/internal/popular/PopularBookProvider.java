package org.spring.createa.demoproject.book.internal.popular;

import java.util.List;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.Category;

/** 인기 도서를 가져오는 곳. 기준을 바꾸려면 이 인터페이스를 새로 구현한다. */
public interface PopularBookProvider {

  List<Book> getPopularBooks(Category category);
}
