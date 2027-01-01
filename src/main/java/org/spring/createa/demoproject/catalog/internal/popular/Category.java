package org.spring.createa.demoproject.catalog.internal.popular;

import lombok.Getter;

public enum Category {
  TOTAL("전체"),
  GENERAL_WORK("총류"),
  PHILOSOPHY("철학"),
  RELIGION("종교"),
  SOCIAL_SCIENCE("사회과학"),
  NATURAL_SCIENCE("자연과학"),
  TECHNOLOGY("기술과학"),
  ART("예술"),
  LANGUAGE("언어"),
  LITERATURE("문학"),
  HISTORY("역사");

  @Getter
  private final String value;

  Category(String value) {
    this.value = value;
  }
}
