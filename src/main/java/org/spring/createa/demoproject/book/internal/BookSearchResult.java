package org.spring.createa.demoproject.book.internal;

import java.util.List;
import org.spring.createa.demoproject.book.Book;

record BookSearchResult(List<Book> books, int totalPages) {

}
