package org.spring.createa.demoproject.book.internal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.springframework.web.client.ResourceAccessException;

class CacheConfigTest {

  @Test
  @DisplayName("랭킹 API가 응답하지 않아도 앱은 켜지고, 나머지 분류도 계속 불러온다")
  void startsWithoutRankingApi() {
    ExternalBookService service = mock(ExternalBookService.class);
    when(service.getTop100LoanedBooks(any())).thenThrow(new ResourceAccessException("timeout"));

    assertThatCode(() -> new CacheConfig().init(service).run()).doesNotThrowAnyException();

    for (Category category : Category.values()) {
      verify(service).getTop100LoanedBooks(category);
    }
  }
}
