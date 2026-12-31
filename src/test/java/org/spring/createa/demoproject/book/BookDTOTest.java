package org.spring.createa.demoproject.book;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BookDTOTest {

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
    BookDTO book = new BookDTO(bookname, null, null, null, null, vol, null, null, null);

    assertThat(book.title()).isEqualTo(expected);
  }
}
