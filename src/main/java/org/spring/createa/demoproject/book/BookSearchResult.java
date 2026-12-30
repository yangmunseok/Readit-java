package org.spring.createa.demoproject.book;

import java.util.List;

public record BookSearchResult(List<BookDTO> books, int totalPages) {

}
