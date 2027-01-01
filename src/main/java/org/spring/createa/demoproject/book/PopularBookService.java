package org.spring.createa.demoproject.book;

import java.util.List;

/** 분야별 인기 도서. 무엇을 기준으로 고르는지는 구현이 정한다. */
public interface PopularBookService {

  List<BookDTO> getPopularBooks(Category category);
}
