package org.spring.createa.demoproject.catalog.internal.notation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CatalogAuthorsTest {

  @ParameterizedTest
  @CsvSource(delimiter = '|', value = {
      "지은이: 정유정 | 정유정",
      "이지영,장석현 지음 | 이지영, 장석현",
      "글: 김혜정 | 김혜정",
      "한로로 (HANRORO) (지은이) | 한로로 (HANRORO)",
      "루리 글·그림 | 루리 글·그림",
      "정유정 | 정유정"})
  @DisplayName("지은이만 있으면 이름만 보여준다")
  void onlyAuthor(String text, String expected) {
    assertThat(CatalogAuthors.format(text)).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource(delimiter = '|', value = {
      "글: 고희정 ;그림: 조승연 | 고희정 글 / 조승연 그림",
      "글: 포도알친구,그림: 한현동 | 포도알친구 글 / 한현동 그림",
      "이억주 글 ;뿜작가 그림 | 이억주 글 / 뿜작가 그림",
      "김강현 (지은이), 김기수 (그림), 김경익, 박상우 (감수) | 김강현 지음 / 김기수 그림 / 김경익, 박상우 감수",
      "존 버거 [지음] ;최민 옮김 | 존 버거 지음 / 최민 옮김",
      "지은이: 후지모토 시게루 ;옮긴이: 오정화 | 후지모토 시게루 지음 / 오정화 옮김",
      "글: 김민희,정보 글: 강대진 | 김민희 글 / 강대진 정보 글",
      "글: 사회평론 역사연구소,캐릭터: 이우일 | 사회평론 역사연구소 글 / 이우일 캐릭터"})
  @DisplayName("도서관마다 다르게 적은 역할을 한 가지 모양으로 통일한다")
  void severalRoles(String text, String expected) {
    assertThat(CatalogAuthors.format(text)).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource(delimiter = '|', value = {
      "원작: 비마이펫 ;박지영 | 비마이펫 원작 / 박지영",
      "페런 깁슨,박영주 옮김 | 페런 깁슨 / 박영주 옮김",
      "레이철 퍼스,옮김: 신인수 | 레이철 퍼스 / 신인수 옮김"})
  @DisplayName("역할이 빠진 사람은 짐작하지 않고 이름만 보여준다")
  void missingRole(String text, String expected) {
    assertThat(CatalogAuthors.format(text)).isEqualTo(expected);
  }

  @Test
  @DisplayName("저자가 없으면 null이다")
  void nullAuthor() {
    assertThat(CatalogAuthors.format(null)).isNull();
  }
}
