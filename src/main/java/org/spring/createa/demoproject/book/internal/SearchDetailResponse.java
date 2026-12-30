package org.spring.createa.demoproject.book.internal;

import java.util.List;
import org.spring.createa.demoproject.book.BookDTO;

public record SearchDetailResponse(Response response) {

  public record Response(List<Detail> detail) {

  }

  public record Detail(BookDTO book) {

  }

  public List<BookDTO> books() {
    return this.response.detail.stream().map(Detail::book).toList();
  }
}
