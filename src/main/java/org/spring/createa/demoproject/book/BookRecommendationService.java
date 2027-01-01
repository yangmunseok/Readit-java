package org.spring.createa.demoproject.book;

import java.util.List;

/** 주어진 책들을 바탕으로 다른 책을 추천한다. */
public interface BookRecommendationService {

  /** 바탕이 될 책이 없으면 빈 목록을 돌려준다. */
  List<BookDTO> recommendBooks(List<String> isbn13s);
}
