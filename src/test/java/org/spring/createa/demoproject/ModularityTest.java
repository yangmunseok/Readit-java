package org.spring.createa.demoproject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {

  @Test
  @DisplayName("모듈은 허용된 모듈의 공개 API만 사용하고 순환 참조가 없다")
  void verifiesModuleBoundaries() {
    ApplicationModules.of(Readit.class).verify();
  }
}
