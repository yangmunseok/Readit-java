package org.spring.createa.demoproject.book.internal.popular;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryBook;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.book.internal.client.data4library.PopularBookResponse;
import org.spring.createa.demoproject.book.internal.client.data4library.PopularBookResponse.Doc;
import org.spring.createa.demoproject.book.internal.client.data4library.PopularBookResponse.Response;

class Data4LibraryPopularBookProviderTest {

  @ParameterizedTest
  @CsvSource({"TOTAL,", "GENERAL_WORK, 0", "PHILOSOPHY, 1", "RELIGION, 2", "SOCIAL_SCIENCE, 3",
      "NATURAL_SCIENCE, 4", "TECHNOLOGY, 5", "ART, 6", "LANGUAGE, 7", "LITERATURE, 8",
      "HISTORY, 9"})
  @DisplayName("분야를 KDC 코드로 바꿔 100권을 요청한다")
  void requestsByKdc(Category category, String kdc) {
    var book = new Data4LibraryBook("아몬드", null, null, null, "9788936434267", null, null, null, 1);
    Data4LibraryServiceApi api = mock(Data4LibraryServiceApi.class);
    when(api.getPopularBooks(eq(100), eq(kdc), any(), any()))
        .thenReturn(new PopularBookResponse(new Response(List.of(new Doc(book)))));

    assertThat(new Data4LibraryPopularBookProvider(api).getPopularBooks(category))
        .extracting(Book::title).containsExactly("아몬드");
  }
}
