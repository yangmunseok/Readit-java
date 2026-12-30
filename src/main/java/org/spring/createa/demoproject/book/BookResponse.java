package org.spring.createa.demoproject.book;

/** JSON API로 내보내는 책 정보. {@link BookDTO}의 이름은 외부 API를 따르므로 여기서 정리한다. */
public record BookResponse(String isbn13, String title, String subtitle, String author, String publisher,
                           String publicationYear, String description, String imageUrl,
                           Integer ranking) {

  public static BookResponse from(BookDTO book) {
    return new BookResponse(book.isbn13(), book.title(), book.subtitle(), book.authors(), book.publisher(),
        book.publication_year(), book.description(), book.bookImageURL(), book.ranking());
  }
}
