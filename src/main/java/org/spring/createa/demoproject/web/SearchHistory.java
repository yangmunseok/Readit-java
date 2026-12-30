package org.spring.createa.demoproject.web;

import java.io.Serializable;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/** 추천에 쓰는 최근 조회 기록. 세션이 끝나면 사라진다. */
@Component
@SessionScope
public class SearchHistory implements Serializable {

  private String isbns;

  public void add(String isbn) {
    if (isbns == null) {
      isbns = isbn;
    } else if (!isbns.contains(isbn)) {
      isbns += "," + isbn;
    }
  }

  public String getIsbns() {
    return isbns;
  }
}
