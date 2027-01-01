package org.spring.createa.demoproject.book.internal.client.data4library;

import java.util.List;
import org.spring.createa.demoproject.book.Book;

public record GetBookRecommendationResponse(Response response) {

  public record Response(List<Doc> docs) {

  }

  public record Doc(Data4LibraryBook book) {

  }

  public List<Book> books() {
    return this.response.docs.stream().map(doc -> doc.book().toBook()).toList();
  }

}
