package org.spring.createa.demoproject.catalog.internal.notation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 도서관마다 다르게 적은 저자를 {@code 고희정 글 / 조승연 그림} 모양으로 통일한다.
 *
 * <p>{@code 글: 고희정 ;그림: 조승연}, {@code 고희정 글 ;조승연 그림}, {@code 고희정 (글), 조승연 (그림)}을 모두 읽는다.
 * 역할을 알 수 없는 사람은 이름만 남긴다.
 */
public final class CatalogAuthors {

  /** 뜻이 같은 역할은 한 가지로 적는다. */
  private static final Map<String, String> SAME_ROLES = Map.ofEntries(
      Map.entry("지은이", "지음"), Map.entry("저자", "지음"), Map.entry("저", "지음"),
      Map.entry("글쓴이", "지음"), Map.entry("씀", "지음"),
      Map.entry("옮긴이", "옮김"), Map.entry("역자", "옮김"), Map.entry("번역", "옮김"),
      Map.entry("그린이", "그림"), Map.entry("글·그린이", "글·그림"), Map.entry("엮은이", "엮음"), Map.entry("편저자", "편저"));

  private static final String ROLE_WORD = "(?:지은이|지음|저자|저|글쓴이|씀|글|옮긴이|옮김|역자|번역|편역|그린이|그림|엮은이|엮음"
      + "|편저자|원작|원저|원고|감수|의학감수|기획|구성|각색|채색|해설|일러스트|도움글)";
  private static final String ROLE = ROLE_WORD + "(?:·" + ROLE_WORD + ")*";

  private static final Pattern ROLE_IN_PARENTHESES = Pattern.compile("\\((" + ROLE + ")\\)\\s*,?");
  private static final Pattern NEXT_PERSON = Pattern.compile("\\s*;\\s*|,\\s*(?=[^,;:]{1,8}:)");
  private static final Pattern ROLE_FIRST = Pattern.compile("([^:,]+?)\\s*:\\s*(.+)");
  private static final Pattern ROLE_LAST = Pattern.compile("(.+?)\\s+\\[?(" + ROLE + ")]?");

  private CatalogAuthors() {
  }

  public static String format(String text) {
    if (text == null) {
      return null;
    }
    String normalized = ROLE_IN_PARENTHESES.matcher(text.replace("글, 그림:", "글·그림:").replace('|', ','))
        .replaceAll("$1;");
    List<Credit> credits = new ArrayList<>();
    for (String part : NEXT_PERSON.split(normalized)) {
      if (!part.isBlank()) {
        addCredit(credits, part.strip());
      }
    }
    if (credits.size() == 1 && List.of("지음", "글").contains(credits.getFirst().role())) {
      return credits.getFirst().names();
    }
    return String.join(" / ", credits.stream().map(Credit::toString).toList());
  }

  private static void addCredit(List<Credit> credits, String part) {
    Matcher first = ROLE_FIRST.matcher(part);
    if (first.matches()) {
      credits.add(new Credit(first.group(2), first.group(1)));
      return;
    }
    Matcher last = ROLE_LAST.matcher(part);
    if (!last.matches()) {
      credits.add(new Credit(part, ""));
      return;
    }
    Credit credit = new Credit(last.group(1), last.group(2));
    int comma = credit.names().lastIndexOf(", ");
    // "페런 깁슨,박영주 옮김"처럼 지은이 없이 옮긴이만 있으면, 마지막 사람만 옮긴이고 앞은 지은이다.
    if (credits.isEmpty() && credit.role().equals("옮김") && comma > 0) {
      credits.add(new Credit(credit.names().substring(0, comma), ""));
      credit = new Credit(credit.names().substring(comma + 2), "옮김");
    }
    credits.add(credit);
  }

  private record Credit(String names, String role) {

    Credit {
      names = names.strip().replaceAll("\\s*,\\s*", ", ");
      role = SAME_ROLES.getOrDefault(role.strip(), role.strip());
    }

    @Override
    public String toString() {
      return role.isEmpty() ? names : names + " " + role;
    }
  }
}
