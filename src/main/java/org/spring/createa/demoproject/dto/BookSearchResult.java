package org.spring.createa.demoproject.dto;

import java.util.List;

public record BookSearchResult(List<BookDTO> books, int totalPages) {

}
