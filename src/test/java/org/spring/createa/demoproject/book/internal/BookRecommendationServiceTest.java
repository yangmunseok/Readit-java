package org.spring.createa.demoproject.book.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.book.internal.client.data4library.GetBookRecommendationResponse;

class BookRecommendationServiceTest {

  Data4LibraryServiceApi api = mock(Data4LibraryServiceApi.class);
  BookRecommendationServiceImpl service = new BookRecommendationServiceImpl(api, "key");

  @Test
  @DisplayName("여러 책의 ISBN을 정보나루의 형식으로 이어서 보낸다")
  void joinsIsbns() {
    Book book = new Book("111", "아몬드", null, null, null, null, null, null, null);
    GetBookRecommendationResponse response = mock(GetBookRecommendationResponse.class);
    when(response.books()).thenReturn(List.of(book));
    when(api.getBookRecommendation(";111;222", "key", "json")).thenReturn(response);

    assertThat(service.recommendBooks(List.of("111", "222"))).containsExactly(book);
  }

  @Test
  @DisplayName("바탕이 될 책이 없으면 API를 호출하지 않는다")
  void noBooks() {
    assertThat(service.recommendBooks(List.of())).isEmpty();
    verifyNoInteractions(api);
  }
}
