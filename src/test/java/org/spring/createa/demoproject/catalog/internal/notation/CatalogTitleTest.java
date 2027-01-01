package org.spring.createa.demoproject.catalog.internal.notation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CatalogTitleTest {

  @ParameterizedTest
  @CsvSource(delimiter = '|', value = {
      "종의 기원 =정유정 장편소설 /The origin of species | 종의 기원 | 정유정 장편소설",
      "다크 심리학 =Dark psychology | 다크 심리학 |",
      "편안함의 습격 :편리와 효율에 관하여 | 편안함의 습격 | 편리와 효율에 관하여",
      "시대예보 :핵개인의 시대 =Forecast of the times : era of nuclear individuals | 시대예보 | 핵개인의 시대",
      "내면소통 =마음근력 훈련/Inner communication | 내면소통 |",
      "사파리 :멸/종/위/기 생물도감 | 사파리 | 멸/종/위/기 생물도감",
      "제목 /저자 | 제목 |"})
  @DisplayName("목록 규칙의 기호로 합쳐진 제목에서 본제목과 부제를 꺼낸다")
  void splitsCatalogTitle(String text, String title, String subtitle) {
    assertThat(CatalogTitle.parse(text)).isEqualTo(new CatalogTitle(title, subtitle));
  }

  @ParameterizedTest
  @ValueSource(strings = {"E=mc²", "1 + 1 = 2", "멸/종/위/기", "24/7 잠의 종말", "Re:제로", "아몬드",
      "제목 =", "=으로 시작하는 제목"})
  @DisplayName("제목에 원래 있는 기호는 자르지 않는다")
  void keepsSymbolsInTitle(String text) {
    assertThat(CatalogTitle.parse(text)).isEqualTo(new CatalogTitle(text, null));
  }

  @Test
  @DisplayName("제목이 없으면 null이다")
  void nullTitle() {
    assertThat(CatalogTitle.parse(null)).isEqualTo(new CatalogTitle(null, null));
  }
}
