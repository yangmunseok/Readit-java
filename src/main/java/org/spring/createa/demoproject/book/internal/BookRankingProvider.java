package org.spring.createa.demoproject.book.internal;

import java.util.List;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.Category;

public interface BookRankingProvider {

  List<BookDTO> getTop100LoanedBooks(Category category);
}
