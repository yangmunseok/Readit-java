package org.spring.createa.demoproject.history;

import java.time.Instant;
import java.util.List;
import org.spring.createa.demoproject.history.internal.ViewedBook;
import org.spring.createa.demoproject.history.internal.ViewedBookRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class ViewHistoryService {

  private final ViewedBookRepository viewedBookRepository;

  public ViewHistoryService(ViewedBookRepository viewedBookRepository) {
    this.viewedBookRepository = viewedBookRepository;
  }

  /** 조회한 책을 기록한다. 이미 본 책이면 조회 시각만 갱신한다. */
  public void record(int userId, String isbn13) {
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
