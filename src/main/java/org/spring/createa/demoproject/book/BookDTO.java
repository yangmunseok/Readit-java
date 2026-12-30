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

}
