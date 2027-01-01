package org.spring.createa.demoproject.catalog.internal;

import java.util.List;
import org.spring.createa.demoproject.catalog.Book;
import org.spring.createa.demoproject.catalog.SimilarBookService;
import org.spring.createa.demoproject.catalog.internal.client.data4library.Data4LibraryServiceApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SimilarBookServiceImpl implements SimilarBookService {

  private final Data4LibraryServiceApi data4LibraryServiceApi;
  private final String authKey;

  public SimilarBookServiceImpl(Data4LibraryServiceApi data4LibraryServiceApi,
      @Value("${api.data4library.key}") String authKey) {
    this.data4LibraryServiceApi = data4LibraryServiceApi;
    this.authKey = authKey;
  }

  @Override
  public List<Book> findSimilarBooks(List<String> isbn13s) {
    if (isbn13s.isEmpty()) {
      return List.of();
    }
    return data4LibraryServiceApi.getBookRecommendation(";" + String.join(";", isbn13s), authKey,
        "json").books();
  }
}
