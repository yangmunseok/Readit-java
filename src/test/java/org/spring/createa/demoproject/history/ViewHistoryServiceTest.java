package org.spring.createa.demoproject.history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.history.internal.ViewedBookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ViewHistoryServiceTest {

  @Autowired
  ViewHistoryService viewHistoryService;
  @Autowired
  ViewedBookRepository viewedBookRepository;

  @BeforeEach
  void init() {
    viewedBookRepository.deleteAll();
  }

  @Test
  @DisplayName("최신순으로 돌려주고, 다시 본 책은 중복 없이 맨 앞으로 온다")
  void newestFirstWithoutDuplicates() {
    viewHistoryService.record(1, "A");
    viewHistoryService.record(1, "B");
    viewHistoryService.record(1, "A");

    assertThat(viewHistoryService.findRecentIsbns(1)).containsExactly("A", "B");
    assertThat(viewedBookRepository.count()).isEqualTo(2);
  }

  @Test
  @DisplayName("최근 10권까지만 돌려준다")
  void atMostTen() {
    IntStream.rangeClosed(1, 12).forEach(i -> viewHistoryService.record(1, "book" + i));

    assertThat(viewHistoryService.findRecentIsbns(1)).hasSize(10)
        .startsWith("book12").doesNotContain("book1", "book2");
  }

  @Test
  @DisplayName("다른 사용자의 기록은 섞이지 않는다")
  void separatedByUser() {
    viewHistoryService.record(1, "A");
    viewHistoryService.record(2, "A");
    viewHistoryService.record(2, "B");

    assertThat(viewHistoryService.findRecentIsbns(1)).containsExactly("A");
  }

  @Test
  @DisplayName("같은 책을 동시에 처음 조회해 저장이 겹쳐도 오류를 내지 않는다")
  void ignoresConcurrentInsert() {
    ViewedBookRepository repository = mock(ViewedBookRepository.class);
    when(repository.findByUserIdAndIsbn13(anyInt(), any())).thenReturn(Optional.empty());
    when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

    assertThatCode(() -> new ViewHistoryService(repository).record(1, "A"))
        .doesNotThrowAnyException();
  }
}
