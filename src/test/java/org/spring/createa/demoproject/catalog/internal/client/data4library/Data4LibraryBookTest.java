package org.spring.createa.demoproject.catalog.internal.client.data4library;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.spring.createa.demoproject.catalog.Book;
import tools.jackson.databind.json.JsonMapper;

class Data4LibraryBookTest {

  @ParameterizedTest
  @CsvSource({
      "마법천자문 :손오공의 한자 대탐험, 67, 마법천자문 67",
      "긴긴밤, , 긴긴밤",
      "긴긴밤, ' ', 긴긴밤",
      "트렌드 코리아 2026 :2026 대한민국 소비트렌드 전망, 2026, 트렌드 코리아 2026",
      "1984, 1, 1984 1",
      ", 1, "})
  @DisplayName("시리즈의 권수를 제목에 붙이고, 이미 있으면 붙이지 않는다")
  void titleWithVolume(String bookname, String vol, String expected) {
    Data4LibraryBook book = new Data4LibraryBook(bookname, null, null, null, null, vol, null, null, null);

    assertThat(book.toBook().title()).isEqualTo(expected);
  }

  @Test
  @DisplayName("정보나루의 JSON을 화면에 보여줄 이름과 모양으로 바꾼다")
  void convertsJson() {
    String json = """
        {"bookname": "의사 어벤저스 :어린이 의학 동화", "authors": "글: 고희정 ;그림: 조승연",
         "publisher": "가나문화콘텐츠", "publication_year": "2021", "isbn13": "9791168091535",
         "vol": "22", "bookImageURL": "https://example.com/book.jpg", "ranking": 3,
         "bookDtlUrl": "https://example.com"}""";

    assertThat(JsonMapper.shared().readValue(json, Data4LibraryBook.class).toBook())
        .isEqualTo(new Book("9791168091535", "의사 어벤저스 22", "어린이 의학 동화",
            "고희정 글 / 조승연 그림", "가나문화콘텐츠", "2021", null,
            "https://example.com/book.jpg", 3));
  }
}
