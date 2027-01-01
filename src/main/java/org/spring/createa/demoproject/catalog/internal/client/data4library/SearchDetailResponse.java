package org.spring.createa.demoproject.catalog.internal.client.data4library;

import java.util.List;
import org.spring.createa.demoproject.catalog.Book;

public record SearchDetailResponse(Response response) {

  public record Response(List<Detail> detail) {

  }

  public record Detail(Data4LibraryBook book) {

  }

  public List<Book> books() {
    if (response == null || response.detail == null) {
      return List.of();
    }
    return this.response.detail.stream().map(detail -> detail.book().toBook()).toList();
  }
}
