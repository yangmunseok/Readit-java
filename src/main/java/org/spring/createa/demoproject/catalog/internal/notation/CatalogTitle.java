package org.spring.createa.demoproject.catalog.internal.notation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 도서관 목록 규칙(KORMARC 245)대로 한 줄에 합쳐진 제목을 나눈다.
 *
 * <pre>
 * 본제목 :부제 =영어 제목
 * 본제목 =부제 /영어 제목
 * 본제목 =영어 제목
 * </pre>
 *
 * 구분 기호는 앞에만 공백이 있고 뒤는 붙어 있다. {@code E=mc²}, {@code 1 + 1 = 2}, {@code 멸/종/위/기}처럼 그렇지 않은
 * 기호는 제목의 일부로 본다.
 *
 * @param subtitle 부제. 없으면 null
 */
public record CatalogTitle(String title, String subtitle) {

  private static final String MARK = "[\\s\\u00a0]+%s(?=[^\\s\\u00a0])";
  private static final Pattern FIRST_MARK = Pattern.compile(MARK.formatted("([:=/])"));
  private static final Pattern NEXT_MARK = Pattern.compile(MARK.formatted("[=/]"));
  private static final Pattern SLASH = Pattern.compile(MARK.formatted("/"));

  public static CatalogTitle parse(String text) {
    if (text == null) {
      return new CatalogTitle(null, null);
    }
    String title = text.strip();
    Matcher first = FIRST_MARK.matcher(title);
    if (!first.find()) {
      return new CatalogTitle(title, null);
    }
    String rest = title.substring(first.end());
    String subtitle = switch (first.group(1)) {
      case ":" -> NEXT_MARK.split(rest, 2)[0].strip();
      // 뒤에 /영어 제목이 따로 있을 때만 = 다음이 부제다. 없으면 = 다음이 영어 제목이다.
      case "=" -> SLASH.matcher(rest).find() ? SLASH.split(rest, 2)[0].strip() : null;
      default -> null;
    };
    return new CatalogTitle(title.substring(0, first.start()), subtitle);
  }
}
