package org.spring.createa.demoproject.catalog;

/**
 * 화면에 그대로 보여줄 수 있는 책 정보. JSON API도 이 모양으로 응답한다.
 *
 * @param subtitle 부제. 없으면 null
 * @param author   저자가 여럿이면 {@code 고희정 글 / 조승연 그림} 모양
 * @param ranking  인기 도서의 순위. 순위가 없는 목록에서는 null
 */
public record Book(String isbn13, String title, String subtitle, String author, String publisher,
                   String publicationYear, String description, String imageUrl, Integer ranking) {

}
