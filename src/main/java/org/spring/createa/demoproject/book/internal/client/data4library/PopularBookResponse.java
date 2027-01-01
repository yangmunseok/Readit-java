package org.spring.createa.demoproject.book.internal.client.data4library;

import java.util.List;
import org.spring.createa.demoproject.book.Book;

public record PopularBookResponse(Response response) {

  public record Response(List<Doc> docs) {

  }

  public record Doc(Data4LibraryBook doc) {

  }

  public List<Book> books() {
    return response.docs.stream().map(doc -> doc.doc().toBook()).toList();
  }
}
