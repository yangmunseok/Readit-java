package org.spring.createa.demoproject.book;

import java.util.Arrays;

public record BookDTO(
    String bookname,
    String authors,
    String publisher,
    String publication_year,
    String isbn13,
    String vol,
    String description,
    String bookImageURL,
    Integer ranking
) {

  /** 화면에 보여줄 저자. {@code authors}는 도서관마다 적는 방식이 다르다. */
  public String author() {
    return CatalogAuthors.format(authors);
  }

  /**
   * 화면에 보여줄 제목. {@code bookname}에는 부제와 영어 제목까지 합쳐져 있다. 시리즈는 제목이 모두 같으므로 권수를 붙이되, "트렌드
   * 코리아 2026"처럼 제목에 이미 있으면 붙이지 않는다.
   */
  public String title() {
    String title = CatalogTitle.parse(bookname).title();
    if (title == null || vol == null || vol.isBlank()
        || Arrays.asList(title.split("\\s+")).contains(vol.strip())) {
      return title;
    }
    return title + " " + vol.strip();
  }

  /** 부제. 없으면 null이다. */
  public String subtitle() {
    return CatalogTitle.parse(bookname).subtitle();
  }
}
