package org.spring.createa.demoproject.catalog.internal;

import java.util.List;
import org.spring.createa.demoproject.catalog.Book;

record BookSearchResult(List<Book> books, int totalPages) {

}
