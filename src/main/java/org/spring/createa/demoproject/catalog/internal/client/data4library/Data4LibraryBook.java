package org.spring.createa.demoproject.catalog.internal.client.data4library;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Arrays;
import org.spring.createa.demoproject.catalog.Book;
import org.spring.createa.demoproject.catalog.internal.notation.CatalogAuthors;
import org.spring.createa.demoproject.catalog.internal.notation.CatalogTitle;

/** 도서관 정보나루가 보내는 책. API마다 일부 항목이 빠져 있고, 빠진 항목은 null이다. */
public record Data4LibraryBook(
    String bookname,
    String authors,
    String publisher,
    @JsonProperty("publication_year") String publicationYear,
    String isbn13,
    String vol,
    String description,
    String bookImageURL,
    Integer ranking
) {

  public Book toBook() {
    CatalogTitle catalogTitle = CatalogTitle.parse(bookname);
    return new Book(isbn13, withVolume(catalogTitle.title()), catalogTitle.subtitle(),
        CatalogAuthors.format(authors), publisher, publicationYear, description, bookImageURL,
        ranking);
  }

  /** 시리즈는 제목이 모두 같으므로 권수를 붙이되, "트렌드 코리아 2026"처럼 제목에 이미 있으면 붙이지 않는다. */
  private String withVolume(String title) {
    if (title == null || vol == null || vol.isBlank()
        || Arrays.asList(title.split("\\s+")).contains(vol.strip())) {
      return title;
    }
    return title + " " + vol.strip();
  }
}
