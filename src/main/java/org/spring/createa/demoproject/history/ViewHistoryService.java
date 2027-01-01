package org.spring.createa.demoproject.history;

import java.time.Instant;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.book.BookViewed;
import org.spring.createa.demoproject.history.internal.ViewedBook;
import org.spring.createa.demoproject.history.internal.ViewedBookRepository;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ViewHistoryService {

  private final ViewedBookRepository viewedBookRepository;

  public ViewHistoryService(ViewedBookRepository viewedBookRepository) {
    this.viewedBookRepository = viewedBookRepository;
  }

  /** 기록하지 못해도 책은 볼 수 있어야 하므로 오류를 넘기지 않는다. */
  @EventListener
  void on(BookViewed event) {
    try {
      record(event.userId(), event.isbn13());
    } catch (RuntimeException e) {
      log.warn("조회 기록을 저장하지 못했습니다", e);
    }
  }

  /** 조회한 책을 기록한다. 이미 본 책이면 조회 시각만 갱신한다. */
  void record(int userId, String isbn13) {
    ViewedBook viewedBook = viewedBookRepository.findByUserIdAndIsbn13(userId, isbn13)
        .orElseGet(() -> new ViewedBook(userId, isbn13));
    viewedBook.setViewedAt(Instant.now());
    try {
      viewedBookRepository.saveAndFlush(viewedBook);
    } catch (DataIntegrityViolationException e) {
      // 같은 책을 동시에 처음 조회한 경우다. 먼저 저장된 기록이 있으므로 무시한다.
    }
  }

  /** 최근에 본 책의 ISBN을 최신순으로 최대 10개 돌려준다. */
  public List<String> findRecentIsbns(int userId) {
    return viewedBookRepository.findTop10ByUserIdOrderByViewedAtDescIdDesc(userId).stream()
        .map(ViewedBook::getIsbn13).toList();
  }
}
