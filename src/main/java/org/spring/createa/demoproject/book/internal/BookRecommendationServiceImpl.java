package org.spring.createa.demoproject.book.internal;

import java.util.List;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.BookRecommendationService;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class BookRecommendationServiceImpl implements BookRecommendationService {

  private final Data4LibraryServiceApi data4LibraryServiceApi;
  private final String authKey;

  public BookRecommendationServiceImpl(Data4LibraryServiceApi data4LibraryServiceApi,
      @Value("${api.data4library.key}") String authKey) {
    this.data4LibraryServiceApi = data4LibraryServiceApi;
    this.authKey = authKey;
  }

  @Override
  public List<Book> recommendBooks(List<String> isbn13s) {
    if (isbn13s.isEmpty()) {
      return List.of();
    }
    return data4LibraryServiceApi.getBookRecommendation(";" + String.join(";", isbn13s), authKey,
        "json").books();
  }
}
