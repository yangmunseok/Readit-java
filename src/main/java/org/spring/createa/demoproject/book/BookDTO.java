package org.spring.createa.demoproject.book;

public record BookDTO(
    Integer no,
    String bookname,
    String authors,
    String publisher,
    String publication_date,
    String publication_year,
    String isbn13,
    String addition_symbol,
    String vol,
    String class_no,
    String class_nm,
    String description,
    String bookImageURL,
    Integer ranking
) {

  /** 화면에 보여줄 저자. {@code authors}는 도서관마다 적는 방식이 다르다. */
  public String author() {
    return CatalogAuthors.format(authors);
  }

  /** 화면에 보여줄 제목. {@code bookname}에는 부제와 영어 제목까지 합쳐져 있다. */
  public String title() {
    return CatalogTitle.parse(bookname).title();
  }

  /** 부제. 없으면 null이다. */
  public String subtitle() {
    return CatalogTitle.parse(bookname).subtitle();
  }
}
