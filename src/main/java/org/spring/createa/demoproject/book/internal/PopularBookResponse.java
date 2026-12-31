package org.spring.createa.demoproject.book.internal;

import java.util.List;
import org.spring.createa.demoproject.book.BookDTO;

public record PopularBookResponse(
    Response response
) {

  public record Response(
      List<Doc> docs
  ) {

  }


  public record Doc(
      RankedBook doc
  ) {

  }

  // Book + 확장 정보
  public record RankedBook(
      int ranking,
      String bookname,
      String authors,
      String publisher,
      String publication_year,
      String isbn13,
      String vol,
      String bookImageURL,
      String bookDtlUrl
  ) {

    public BookDTO toBook() {
      return new BookDTO(bookname, authors, publisher, publication_year, isbn13, vol, null,
          bookImageURL, ranking);
    }
  }
}

